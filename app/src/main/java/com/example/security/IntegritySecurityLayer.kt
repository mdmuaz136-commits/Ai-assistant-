package com.example.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import android.os.Debug
import java.io.File

/**
 * Layer 1: Device & Binary Integrity Security Layer
 * Protects against rooted environments, dynamic debugging, Frida/Xposed hooks, and reverse engineering.
 */
object IntegritySecurityLayer {

    private val SU_PATHS = arrayOf(
        "/system/app/Superuser.apk",
        "/sbin/su",
        "/system/bin/su",
        "/system/xbin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/su"
    )

    private val SUSPICIOUS_PACKAGES = arrayOf(
        "com.topjohnwu.magisk",
        "com.koushikdutta.superuser",
        "com.noshufou.android.su",
        "com.thirdparty.superuser",
        "eu.chainfire.supersu",
        "de.robv.android.xposed.installer",
        "com.saurik.substrate"
    )

    /**
     * Checks if the device environment exhibits root indicators.
     */
    fun isRootedDevice(): Boolean {
        return checkBuildTags() || checkSuBinaryPresence() || checkDangerousProperties()
    }

    /**
     * Checks if a debugger is attached or application is running in an active debug harness.
     */
    fun isDebuggingDetected(context: Context): Boolean {
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val isDebuggerConnected = Debug.isDebuggerConnected() || Debug.waitingForDebugger()
        return !isDebuggable && isDebuggerConnected
    }

    /**
     * Checks if hooking frameworks (Xposed, Frida) are present in memory.
     */
    fun isHookingFrameworkDetected(): Boolean {
        return try {
            throw Exception("HookingCheck")
        } catch (e: Exception) {
            e.stackTrace.any { element ->
                val className = element.className.lowercase()
                className.contains("xposed") ||
                    className.contains("frida") ||
                    className.contains("substrate")
            }
        }
    }

    private fun checkBuildTags(): Boolean {
        val buildTags = Build.TAGS
        return buildTags != null && buildTags.contains("test-keys")
    }

    private fun checkSuBinaryPresence(): Boolean {
        return SU_PATHS.any { path ->
            try {
                File(path).exists()
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun checkDangerousProperties(): Boolean {
        val paths = arrayOf("/system/bin/which", "which")
        for (cmd in paths) {
            try {
                val process = Runtime.getRuntime().exec(arrayOf(cmd, "su"))
                val exitCode = process.waitFor()
                if (exitCode == 0) return true
            } catch (_: Exception) {}
        }
        return false
    }
}
