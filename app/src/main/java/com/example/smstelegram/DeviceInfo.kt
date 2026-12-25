package com.example.smstelegram

import android.content.Context
import android.os.Build
import android.provider.Settings

object DeviceInfo {
    fun summary(ctx: Context): String {
        val manufacturer = Build.MANUFACTURER
        val model = Build.MODEL
        val androidVer = Build.VERSION.RELEASE
        val sdk = Build.VERSION.SDK_INT
        val deviceId = Settings.Secure.getString(
            ctx.contentResolver, Settings.Secure.ANDROID_ID
        ) ?: "unknown"
        return "$manufacturer $model (Android $androidVer, SDK $sdk, ID: $deviceId)"
    }
}
