package com.smartcapture.pro

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class CaptureAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg != packageName) {
            ForegroundAppTracker.updatePackage(pkg)
        }
    }

    override fun onInterrupt() = Unit
}

object ForegroundAppTracker {
    @Volatile
    var currentPackage: String = "System"
        private set

    fun updatePackage(pkg: String) {
        currentPackage = pkg
    }

    fun folderNameForCurrentApp(): String {
        val raw = currentPackage.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        return when {
            currentPackage.contains("facebook", ignoreCase = true) -> "Facebook"
            currentPackage.contains("openai", ignoreCase = true) || currentPackage.contains("chatgpt", ignoreCase = true) -> "ChatGPT"
            currentPackage.contains("youtube", ignoreCase = true) -> "YouTube"
            currentPackage.contains("whatsapp", ignoreCase = true) -> "WhatsApp"
            raw.isBlank() || raw == "Pro" -> "General"
            else -> raw
        }
    }
}
