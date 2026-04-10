package com.example.projetosegurancainfo2

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File

fun  isRooted(context: Context): Boolean {
    return checkBuildTags() ||
            checkSuPaths() ||
            checkDangerousProps() ||
            hasRootApps(context)
}

fun checkBuildTags(): Boolean {
    val buildTags = Build.TAGS
    return buildTags != null && buildTags.contains("test-keys")
}

fun checkSuPaths(): Boolean {
    val paths = listOf(
        "/system/app/Superuser.apk",
        "/sbin/su",
        "/system/bin/su",
        "/system/xbin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/su",
        "/su/bin/su"
    )
    return paths.any { File(it).exists() }
}

fun checkDangerousProps(): Boolean {
    val props = mapOf(
        "ro.debuggable" to "1",
        "ro.secure" to "0"
    )
    return props.any { (key, value) ->
        val prop = System.getProperty(key)
        prop == value
    }
}

fun hasRootApps(context: Context): Boolean {
    val packages = listOf(
        "com.topjohnwu.magisk",
        "eu.chainfire.supersu",
        "com.koushikdutta.superuser",
        "com.zachspong.temprootremovejb",
        "com.ramdroid.appquarantine"
    )
    val packageManager = context.packageManager
    return packages.any {
        try {
            packageManager.getPackageInfo(it, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }
}