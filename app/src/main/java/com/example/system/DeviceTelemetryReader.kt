package com.example.system

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.example.data.model.DeviceTelemetry

object DeviceTelemetryReader {
  fun read(context: Context): DeviceTelemetry {
    val pkgInfo =
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.PackageInfoFlags.of(0),
          )
        } else {
          @Suppress("DEPRECATION")
          context.packageManager.getPackageInfo(context.packageName, 0)
        }
      } catch (_: Throwable) {
        null
      }

    val versionCode =
      if (pkgInfo != null) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
          pkgInfo.longVersionCode
        } else {
          @Suppress("DEPRECATION")
          pkgInfo.versionCode.toLong()
        }
      } else {
        1L
      }

    val manufacturer =
      Build.MANUFACTURER.orEmpty().replaceFirstChar {
        if (it.isLowerCase()) it.titlecase() else it.toString()
      }

    return DeviceTelemetry(
      manufacturer = manufacturer.ifBlank { "Android" },
      model = Build.MODEL.orEmpty().ifBlank { "Device" },
      androidRelease = Build.VERSION.RELEASE.orEmpty().ifBlank { "Unknown" },
      sdkInt = Build.VERSION.SDK_INT,
      abi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty().ifBlank { "arm64-v8a" },
      appVersionName = pkgInfo?.versionName ?: "1.0",
      appVersionCode = versionCode,
    )
  }
}
