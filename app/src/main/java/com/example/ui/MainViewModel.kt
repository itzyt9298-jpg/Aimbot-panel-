package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.DeviceTelemetry
import com.example.data.model.ErrorTarget
import com.example.data.model.ExecutionLogEntry
import com.example.data.model.MacroProfile
import com.example.data.model.MacroSessionState
import com.example.data.model.SessionErrorKey
import com.example.data.model.ShizukuStatus
import com.example.data.preferences.AnimationSpeed
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.GlowIntensity
import com.example.data.preferences.LanguageMode
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.RgbMode
import com.example.data.repository.MacroRepository
import com.example.system.DeviceTelemetryReader
import com.example.system.ShizukuBridgeController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class UiNotice {
  data class Message(val kind: NoticeKind, val textArg: String = "") : UiNotice()

  data class UndoDelete(val profile: MacroProfile) : UiNotice()
}

enum class NoticeKind {
  PROFILE_SAVED,
  PROFILE_DUPLICATED,
  TEMPLATES_RESTORED,
  RESET_DONE,
  SHIZUKU_GRANTED,
  SHIZUKU_DENIED,
  SHIZUKU_ERROR,
  SHIZUKU_NOT_FOUND,
  SESSION_ERROR_NO_PROFILE,
  SESSION_ERROR_SHIZUKU,
}

class MainViewModel(
  application: Application,
  private val macroRepository: MacroRepository,
  private val preferencesRepository: PreferencesRepository,
  val shizukuController: ShizukuBridgeController,
) : AndroidViewModel(application) {

  val deviceTelemetry: DeviceTelemetry = DeviceTelemetryReader.read(application)

  val preferences: StateFlow<AppPreferences> =
    preferencesRepository.preferences.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = AppPreferences(),
    )

  val profiles: StateFlow<List<MacroProfile>> =
    macroRepository.profiles.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val recentLogs: StateFlow<List<ExecutionLogEntry>> =
    macroRepository.recentLogs.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val shizukuStatus: StateFlow<ShizukuStatus> = shizukuController.status
  val shizukuLastChecked: StateFlow<Long> = shizukuController.lastCheckedMillis

  private val _sessionState = MutableStateFlow<MacroSessionState>(MacroSessionState.Inactive)
  val sessionState: StateFlow<MacroSessionState> = _sessionState.asStateFlow()

  private val _notices = MutableSharedFlow<UiNotice>(extraBufferCapacity = 8)
  val notices: SharedFlow<UiNotice> = _notices.asSharedFlow()

  private var sessionTimerJob: Job? = null

  init {
    viewModelScope.launch {
      val currentPrefs = preferencesRepository.preferences.first()
      macroRepository.ensureStarterTemplatesSeeded(
        alreadySeeded = currentPrefs.starterSeeded,
        markSeeded = { preferencesRepository.markStarterSeeded() },
      )
    }
    viewModelScope.launch {
      shizukuController.lastPermissionMessage.collect { result ->
        if (result != null) {
          when (result) {
            "GRANTED" -> _notices.tryEmit(UiNotice.Message(NoticeKind.SHIZUKU_GRANTED))
            "DENIED" -> _notices.tryEmit(UiNotice.Message(NoticeKind.SHIZUKU_DENIED))
            else -> _notices.tryEmit(UiNotice.Message(NoticeKind.SHIZUKU_ERROR))
          }
          shizukuController.clearPermissionBanner()
        }
      }
    }
    viewModelScope.launch {
      shizukuStatus.collect { status ->
        val active = _sessionState.value
        if (
          active is MacroSessionState.Active &&
            active.profile.requiresShizuku &&
            !status.isConnectedAndAuthorized
        ) {
          stopMacroInternal(reason = "Shizuku bridge disconnected")
          _sessionState.value =
            MacroSessionState.Error(
              errorKey = mapShizukuError(status),
              navigateTarget = ErrorTarget.SHIZUKU,
            )
          _notices.tryEmit(UiNotice.Message(NoticeKind.SESSION_ERROR_SHIZUKU))
        }
      }
    }
  }

  fun onStartMacroClicked() {
    val activeProfile = profiles.value.firstOrNull { it.isEnabled }
    if (activeProfile == null) {
      _sessionState.value =
        MacroSessionState.Error(
          errorKey = SessionErrorKey.NO_ENABLED_PROFILE,
          navigateTarget = ErrorTarget.MACROS,
        )
      _notices.tryEmit(UiNotice.Message(NoticeKind.SESSION_ERROR_NO_PROFILE))
      return
    }

    if (activeProfile.requiresShizuku) {
      val liveStatus = shizukuController.refreshStatus()
      if (!liveStatus.isConnectedAndAuthorized) {
        val errorKey = mapShizukuError(liveStatus)
        _sessionState.value =
          MacroSessionState.Error(errorKey = errorKey, navigateTarget = ErrorTarget.SHIZUKU)
        viewModelScope.launch {
          macroRepository.logEvent(
            activeProfile.id,
            activeProfile.name,
            "BLOCKED",
            "Shizuku check failed: $errorKey",
          )
        }
        _notices.tryEmit(UiNotice.Message(NoticeKind.SESSION_ERROR_SHIZUKU))
        return
      }
    }

    if (preferences.value.confirmBeforeStart) {
      _sessionState.value = MacroSessionState.Confirming(activeProfile)
    } else {
      armSession(activeProfile)
    }
  }

  fun confirmAndStartMacro() {
    val confirming = _sessionState.value as? MacroSessionState.Confirming ?: return
    if (confirming.profile.requiresShizuku) {
      val liveStatus = shizukuController.refreshStatus()
      if (!liveStatus.isConnectedAndAuthorized) {
        _sessionState.value =
          MacroSessionState.Error(
            errorKey = mapShizukuError(liveStatus),
            navigateTarget = ErrorTarget.SHIZUKU,
          )
        return
      }
    }
    armSession(confirming.profile)
  }

  fun cancelConfirmation() {
    if (_sessionState.value is MacroSessionState.Confirming) {
      _sessionState.value = MacroSessionState.Inactive
    }
  }

  fun dismissSessionError() {
    if (_sessionState.value is MacroSessionState.Error) {
      _sessionState.value = MacroSessionState.Inactive
    }
  }

  fun stopMacro() {
    stopMacroInternal(reason = "Stopped by user")
    _sessionState.value = MacroSessionState.Inactive
  }

  private fun armSession(profile: MacroProfile) {
    sessionTimerJob?.cancel()
    val startedAt = System.currentTimeMillis()
    val modeLabel =
      if (profile.requiresShizuku) {
        when (val s = shizukuStatus.value) {
          is ShizukuStatus.ConnectedAuthorized -> "SHIZUKU (${s.apiMode})"
          else -> "SHIZUKU"
        }
      } else {
        "LOCAL"
      }

    _sessionState.value =
      MacroSessionState.Active(
        profile = profile,
        startedAtMillis = startedAt,
        elapsedSeconds = 0L,
        authorizedMode = modeLabel,
      )

    viewModelScope.launch {
      macroRepository.logEvent(
        profile.id,
        profile.name,
        "ARMED",
        "Authorized mode: $modeLabel · timeout ${profile.safetyTimeoutSec}s",
      )
    }

    sessionTimerJob =
      viewModelScope.launch {
        while (true) {
          delay(1_000L)
          val current = _sessionState.value as? MacroSessionState.Active ?: break
          val elapsed = ((System.currentTimeMillis() - current.startedAtMillis) / 1_000L)
          if (elapsed >= current.profile.safetyTimeoutSec) {
            macroRepository.logEvent(
              current.profile.id,
              current.profile.name,
              "STOPPED",
              "Safety timeout reached (${current.profile.safetyTimeoutSec}s)",
            )
            _sessionState.value = MacroSessionState.Inactive
            break
          } else {
            _sessionState.value = current.copy(elapsedSeconds = elapsed)
          }
        }
      }
  }

  private fun stopMacroInternal(reason: String) {
    sessionTimerJob?.cancel()
    sessionTimerJob = null
    val active = _sessionState.value as? MacroSessionState.Active
    if (active != null) {
      viewModelScope.launch {
        macroRepository.logEvent(active.profile.id, active.profile.name, "STOPPED", reason)
      }
    }
  }

  private fun mapShizukuError(status: ShizukuStatus): SessionErrorKey =
    when (status) {
      ShizukuStatus.NotInstalled -> SessionErrorKey.SHIZUKU_NOT_INSTALLED
      ShizukuStatus.ServiceStopped -> SessionErrorKey.SHIZUKU_STOPPED
      ShizukuStatus.PreV11Unsupported -> SessionErrorKey.SHIZUKU_UNSUPPORTED
      is ShizukuStatus.PermissionRequired -> SessionErrorKey.SHIZUKU_PERMISSION_REQUIRED
      is ShizukuStatus.ConnectedAuthorized -> SessionErrorKey.VALIDATION_FAILED
    }

  // Macro CRUD
  fun saveProfile(profile: MacroProfile) {
    viewModelScope.launch {
      macroRepository.saveProfile(profile)
      _notices.tryEmit(UiNotice.Message(NoticeKind.PROFILE_SAVED))
    }
  }

  fun toggleProfileEnabled(profile: MacroProfile, enabled: Boolean) {
    viewModelScope.launch {
      macroRepository.toggleProfileEnabled(profile, enabled)
      val active = _sessionState.value
      if (!enabled && active is MacroSessionState.Active && active.profile.id == profile.id) {
        stopMacro()
      }
    }
  }

  fun duplicateProfile(profile: MacroProfile) {
    viewModelScope.launch {
      macroRepository.duplicateProfile(profile)
      _notices.tryEmit(UiNotice.Message(NoticeKind.PROFILE_DUPLICATED))
    }
  }

  fun deleteProfile(profile: MacroProfile) {
    viewModelScope.launch {
      val active = _sessionState.value
      if (active is MacroSessionState.Active && active.profile.id == profile.id) {
        stopMacro()
      }
      macroRepository.deleteProfile(profile)
      _notices.tryEmit(UiNotice.UndoDelete(profile))
    }
  }

  fun undoDelete(profile: MacroProfile) {
    viewModelScope.launch { macroRepository.restoreDeletedProfile(profile) }
  }

  fun restoreStarterTemplates() {
    viewModelScope.launch {
      macroRepository.restoreStarterTemplates()
      _notices.tryEmit(UiNotice.Message(NoticeKind.TEMPLATES_RESTORED))
    }
  }

  // Shizuku actions
  fun refreshShizuku() {
    shizukuController.refreshStatus()
  }

  fun requestShizukuPermission() {
    val launched = shizukuController.requestPermission()
    if (!launched) {
      _notices.tryEmit(UiNotice.Message(NoticeKind.SHIZUKU_ERROR))
    }
  }

  fun openShizukuApp() {
    val opened = shizukuController.openShizukuApp()
    if (!opened) {
      _notices.tryEmit(UiNotice.Message(NoticeKind.SHIZUKU_NOT_FOUND))
    }
  }

  // Settings actions
  fun setRgbMode(mode: RgbMode) {
    viewModelScope.launch { preferencesRepository.setRgbMode(mode) }
  }

  fun setGlowIntensity(intensity: GlowIntensity) {
    viewModelScope.launch { preferencesRepository.setGlowIntensity(intensity) }
  }

  fun setAnimationSpeed(speed: AnimationSpeed) {
    viewModelScope.launch { preferencesRepository.setAnimationSpeed(speed) }
  }

  fun setLanguageMode(language: LanguageMode) {
    viewModelScope.launch { preferencesRepository.setLanguageMode(language) }
  }

  fun setHapticFeedback(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setHapticFeedback(enabled) }
  }

  fun setConfirmBeforeStart(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setConfirmBeforeStart(enabled) }
  }

  fun setKeepScreenOn(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setKeepScreenOn(enabled) }
  }

  fun setDefaultDelayMs(delayMs: Int) {
    viewModelScope.launch { preferencesRepository.setDefaultDelayMs(delayMs) }
  }

  fun setDefaultTimeoutSec(timeoutSec: Int) {
    viewModelScope.launch { preferencesRepository.setDefaultTimeoutSec(timeoutSec) }
  }

  fun resetConfiguration(resetProfiles: Boolean) {
    viewModelScope.launch {
      stopMacro()
      preferencesRepository.resetPreferences()
      if (resetProfiles) {
        macroRepository.resetAllProfiles(restoreTemplates = true)
      }
      _notices.tryEmit(UiNotice.Message(NoticeKind.RESET_DONE))
    }
  }

  override fun onCleared() {
    sessionTimerJob?.cancel()
    shizukuController.unregisterListeners()
    super.onCleared()
  }
}

class MainViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    val db = AppDatabase.getInstance(application)
    val macroRepo = MacroRepository(db.macroDao())
    val prefsRepo = PreferencesRepository(application)
    val shizuku = ShizukuBridgeController(application)
    return MainViewModel(application, macroRepo, prefsRepo, shizuku) as T
  }
}
