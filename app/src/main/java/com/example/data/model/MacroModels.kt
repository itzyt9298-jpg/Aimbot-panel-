package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TriggerType(val storageKey: String) {
  MANUAL("MANUAL"),
  VOLUME_HOLD("VOLUME_HOLD"),
  SESSION_TIMER("SESSION_TIMER");

  companion object {
    fun fromKey(key: String): TriggerType = entries.find { it.storageKey == key } ?: MANUAL
  }
}

enum class MacroCategory(val storageKey: String) {
  PRECISION("PRECISION"),
  TIMING("TIMING"),
  MOVEMENT("MOVEMENT"),
  CUSTOM("CUSTOM");

  companion object {
    fun fromKey(key: String): MacroCategory = entries.find { it.storageKey == key } ?: CUSTOM
  }
}

@Entity(tableName = "macro_profiles")
data class MacroProfile(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val description: String,
  val category: String = MacroCategory.CUSTOM.storageKey,
  val triggerType: String = TriggerType.MANUAL.storageKey,
  val actionDelayMs: Int = 80,
  val repeatIntervalMs: Int = 120,
  val repeatCount: Int = 3,
  val safetyTimeoutSec: Int = 60,
  val requiresShizuku: Boolean = true,
  val isEnabled: Boolean = false,
  val isStarterTemplate: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "execution_logs")
data class ExecutionLogEntry(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val profileId: Long?,
  val profileName: String,
  val eventType: String, // ARMED, STOPPED, BLOCKED, UPDATED, CREATED, DELETED, RESET
  val detail: String,
  val timestamp: Long = System.currentTimeMillis(),
)

sealed class ShizukuStatus {
  data object NotInstalled : ShizukuStatus()

  data object ServiceStopped : ShizukuStatus()

  data object PreV11Unsupported : ShizukuStatus()

  data class PermissionRequired(val version: Int, val shouldShowRationale: Boolean) :
    ShizukuStatus()

  data class ConnectedAuthorized(val uid: Int, val version: Int, val apiMode: String) :
    ShizukuStatus()

  val isConnectedAndAuthorized: Boolean
    get() = this is ConnectedAuthorized

  val isBinderAlive: Boolean
    get() = this is PermissionRequired || this is ConnectedAuthorized
}

sealed class MacroSessionState {
  data object Inactive : MacroSessionState()

  data class Confirming(val profile: MacroProfile) : MacroSessionState()

  data class Active(
    val profile: MacroProfile,
    val startedAtMillis: Long,
    val elapsedSeconds: Long,
    val authorizedMode: String,
  ) : MacroSessionState()

  data class Error(
    val errorKey: SessionErrorKey,
    val messageDetail: String = "",
    val navigateTarget: ErrorTarget = ErrorTarget.NONE,
  ) : MacroSessionState()
}

enum class SessionErrorKey {
  NO_ENABLED_PROFILE,
  SHIZUKU_NOT_INSTALLED,
  SHIZUKU_STOPPED,
  SHIZUKU_PERMISSION_REQUIRED,
  SHIZUKU_UNSUPPORTED,
  VALIDATION_FAILED,
}

enum class ErrorTarget {
  NONE,
  MACROS,
  SHIZUKU,
}

data class DeviceTelemetry(
  val manufacturer: String,
  val model: String,
  val androidRelease: String,
  val sdkInt: Int,
  val abi: String,
  val appVersionName: String,
  val appVersionCode: Long,
)

object StarterTemplates {
  fun buildDefaults(now: Long = System.currentTimeMillis()): List<MacroProfile> =
    listOf(
      MacroProfile(
        name = "Precision Tap Burst",
        description = "Short 3-step rhythmic timing cadence with conservative delay safety limits.",
        category = MacroCategory.PRECISION.storageKey,
        triggerType = TriggerType.MANUAL.storageKey,
        actionDelayMs = 65,
        repeatIntervalMs = 110,
        repeatCount = 3,
        safetyTimeoutSec = 45,
        requiresShizuku = true,
        isEnabled = true,
        isStarterTemplate = true,
        createdAt = now - 4_000,
        updatedAt = now - 4_000,
      ),
      MacroProfile(
        name = "Quick Scope Timing",
        description = "Balanced dual-stage timing sequence configured for manual session arming.",
        category = MacroCategory.TIMING.storageKey,
        triggerType = TriggerType.MANUAL.storageKey,
        actionDelayMs = 95,
        repeatIntervalMs = 160,
        repeatCount = 2,
        safetyTimeoutSec = 60,
        requiresShizuku = true,
        isEnabled = false,
        isStarterTemplate = true,
        createdAt = now - 3_000,
        updatedAt = now - 3_000,
      ),
      MacroProfile(
        name = "Tactical Reload Cadence",
        description = "Single-cycle timing helper preset with automatic timeout cutoff.",
        category = MacroCategory.MOVEMENT.storageKey,
        triggerType = TriggerType.SESSION_TIMER.storageKey,
        actionDelayMs = 180,
        repeatIntervalMs = 240,
        repeatCount = 1,
        safetyTimeoutSec = 90,
        requiresShizuku = true,
        isEnabled = false,
        isStarterTemplate = true,
        createdAt = now - 2_000,
        updatedAt = now - 2_000,
      ),
      MacroProfile(
        name = "Local Practice Timer",
        description = "Device-only session cadence profile that runs without elevated Shizuku bridge.",
        category = MacroCategory.CUSTOM.storageKey,
        triggerType = TriggerType.SESSION_TIMER.storageKey,
        actionDelayMs = 120,
        repeatIntervalMs = 500,
        repeatCount = 4,
        safetyTimeoutSec = 120,
        requiresShizuku = false,
        isEnabled = false,
        isStarterTemplate = true,
        createdAt = now - 1_000,
        updatedAt = now - 1_000,
      ),
    )
}
