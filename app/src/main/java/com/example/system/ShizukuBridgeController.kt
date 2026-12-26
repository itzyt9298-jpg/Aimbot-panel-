package com.example.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.example.data.model.ShizukuStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import rikka.shizuku.Shizuku

/**
 * Performs strictly truthful runtime checks against the real Shizuku manager package,
 * Binder service, and permission state. Never simulates a connected state.
 */
class ShizukuBridgeController(private val context: Context) {
  companion object {
    const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    const val REQUEST_CODE_SHIZUKU = 4107
  }

  private val _status = MutableStateFlow<ShizukuStatus>(ShizukuStatus.NotInstalled)
  val status: StateFlow<ShizukuStatus> = _status.asStateFlow()

  private val _lastCheckedMillis = MutableStateFlow(System.currentTimeMillis())
  val lastCheckedMillis: StateFlow<Long> = _lastCheckedMillis.asStateFlow()

  private val _lastPermissionMessage = MutableStateFlow<String?>(null)
  val lastPermissionMessage: StateFlow<String?> = _lastPermissionMessage.asStateFlow()

  private var listenersRegistered = false

  private val binderReceivedListener =
    Shizuku.OnBinderReceivedListener { refreshStatus() }

  private val binderDeadListener =
    Shizuku.OnBinderDeadListener { refreshStatus() }

  private val permissionResultListener =
    Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
      if (requestCode == REQUEST_CODE_SHIZUKU) {
        _lastPermissionMessage.value =
          if (grantResult == PackageManager.PERMISSION_GRANTED) {
            "GRANTED"
          } else {
            "DENIED"
          }
        refreshStatus()
      }
    }

  fun registerListeners() {
    if (listenersRegistered) return
    try {
      Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
      Shizuku.addBinderDeadListener(binderDeadListener)
      Shizuku.addRequestPermissionResultListener(permissionResultListener)
      listenersRegistered = true
    } catch (_: Throwable) {
      // Binder API unavailable in test/unsupported environments; status check remains accurate.
    }
    refreshStatus()
  }

  fun unregisterListeners() {
    if (!listenersRegistered) return
    try {
      Shizuku.removeBinderReceivedListener(binderReceivedListener)
      Shizuku.removeBinderDeadListener(binderDeadListener)
      Shizuku.removeRequestPermissionResultListener(permissionResultListener)
    } catch (_: Throwable) {
      // Safe cleanup guard.
    }
    listenersRegistered = false
  }

  fun refreshStatus(): ShizukuStatus {
    val computed = queryRealStatus()
    _status.value = computed
    _lastCheckedMillis.value = System.currentTimeMillis()
    return computed
  }

  fun requestPermission(): Boolean {
    val current = refreshStatus()
    if (current !is ShizukuStatus.PermissionRequired) return false
    return try {
      Shizuku.requestPermission(REQUEST_CODE_SHIZUKU)
      true
    } catch (_: Throwable) {
      _lastPermissionMessage.value = "ERROR"
      false
    }
  }

  fun clearPermissionBanner() {
    _lastPermissionMessage.value = null
  }

  fun openShizukuApp(): Boolean {
    return try {
      val launchIntent: Intent? = context.packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE)
      if (launchIntent != null) {
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        true
      } else {
        false
      }
    } catch (_: Throwable) {
      false
    }
  }

  fun isShizukuPackageInstalled(): Boolean {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.getPackageInfo(
          SHIZUKU_PACKAGE,
          PackageManager.PackageInfoFlags.of(0),
        )
      } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
      }
      true
    } catch (_: PackageManager.NameNotFoundException) {
      false
    } catch (_: Throwable) {
      false
    }
  }

  private fun queryRealStatus(): ShizukuStatus {
    val installed = isShizukuPackageInstalled()
    val binderAlive =
      try {
        Shizuku.pingBinder()
      } catch (_: Throwable) {
        false
      }

    if (!binderAlive) {
      return if (installed) ShizukuStatus.ServiceStopped else ShizukuStatus.NotInstalled
    }

    val isPreV11 =
      try {
        Shizuku.isPreV11()
      } catch (_: Throwable) {
        false
      }

    if (isPreV11) {
      return ShizukuStatus.PreV11Unsupported
    }

    val version =
      try {
        Shizuku.getVersion()
      } catch (_: Throwable) {
        -1
      }

    val permissionGranted =
      try {
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
      } catch (_: Throwable) {
        false
      }

    if (!permissionGranted) {
      val rationale =
        try {
          Shizuku.shouldShowRequestPermissionRationale()
        } catch (_: Throwable) {
          false
        }
      return ShizukuStatus.PermissionRequired(version = version, shouldShowRationale = rationale)
    }

    val uid =
      try {
        Shizuku.getUid()
      } catch (_: Throwable) {
        -1
      }

    val apiMode =
      when (uid) {
        0 -> "ROOT"
        2000 -> "ADB"
        else -> "UID $uid"
      }

    return ShizukuStatus.ConnectedAuthorized(uid = uid, version = version, apiMode = apiMode)
  }
}
