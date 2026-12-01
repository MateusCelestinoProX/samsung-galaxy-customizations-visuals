package com.mateus.glasswallsync.iconpack

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

object IconPackAutomationState {
    @Volatile
    var pendingEntry: IconPackEntry? = null

    @Volatile
    var armedAtMs: Long = 0L

    @Volatile
    var stage: Int = 0

    fun arm(entry: IconPackEntry) {
        pendingEntry = entry
        armedAtMs = System.currentTimeMillis()
        stage = 0
    }

    fun clear() {
        pendingEntry = null
        armedAtMs = 0L
        stage = 0
    }

    fun isArmed(): Boolean {
        val entry = pendingEntry ?: return false
        if (System.currentTimeMillis() - armedAtMs > 45_000L) {
            clear()
            return false
        }
        return entry.name.isNotBlank()
    }
}

class IconPackAccessibilityService : AccessibilityService() {

    private var lastActionAtMs = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!IconPackAutomationState.isArmed()) return
        val pkg = event?.packageName?.toString() ?: return
        if (pkg != "com.samsung.android.themedesigner" &&
            pkg != "com.samsung.android.themestore"
        ) return

        val now = System.currentTimeMillis()
        if (now - lastActionAtMs < 900L) return

        val root = rootInActiveWindow ?: return
        val target = IconPackAutomationState.pendingEntry ?: return

        if (pkg == "com.samsung.android.themedesigner") {
            handleThemePark(root, target, now)
        } else {
            handleSamsungThemes(root, target, now)
        }
    }

    private fun handleThemePark(root: AccessibilityNodeInfo, target: IconPackEntry, now: Long) {
        // Stage 0: Switch to "Icon" / "Ícones" tab in Theme Park bottom bar
        if (IconPackAutomationState.stage == 0) {
            val iconTab = findClickableByText(root, listOf("Icon", "Ícone", "Ícones"))
            if (iconTab != null) {
                clickNode(iconTab)
                IconPackAutomationState.stage = 1
                lastActionAtMs = now
                return
            }
        }

        // Stage 1: Tap matching icon pack card by name (e.g., "VantaIcons")
        if (IconPackAutomationState.stage <= 1) {
            val packNode = findClickableByText(root, listOf(target.name))
            if (packNode != null) {
                clickNode(packNode)
                IconPackAutomationState.stage = 2
                lastActionAtMs = now
                return
            }
        }

        // Stage 2: Tap "Apply" / "Aplicar" button
        val applyBtn = findClickableByText(root, listOf("Apply", "Aplicar"))
        if (applyBtn != null) {
            clickNode(applyBtn)
            IconPackAutomationState.clear()
            lastActionAtMs = now
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }

    private fun handleSamsungThemes(root: AccessibilityNodeInfo, target: IconPackEntry, now: Long) {
        if (IconPackAutomationState.stage == 0) {
            val iconsSection = findClickableByText(root, listOf("Icons", "Ícones", "Meus itens", "My stuff"))
            if (iconsSection != null) {
                clickNode(iconsSection)
                IconPackAutomationState.stage = 1
                lastActionAtMs = now
                return
            }
        }

        if (IconPackAutomationState.stage <= 1) {
            val packNode = findClickableByText(root, listOf(target.name))
            if (packNode != null) {
                clickNode(packNode)
                IconPackAutomationState.stage = 2
                lastActionAtMs = now
                return
            }
        }

        val applyBtn = findClickableByText(root, listOf("Apply", "Aplicar"))
        if (applyBtn != null) {
            clickNode(applyBtn)
            IconPackAutomationState.clear()
            lastActionAtMs = now
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }

    private fun findClickableByText(
        node: AccessibilityNodeInfo?,
        candidates: List<String>
    ): AccessibilityNodeInfo? {
        if (node == null) return null
        val text = node.text?.toString()?.trim().orEmpty()
        val desc = node.contentDescription?.toString()?.trim().orEmpty()
        for (candidate in candidates) {
            if (text.equals(candidate, ignoreCase = true) ||
                desc.equals(candidate, ignoreCase = true) ||
                (candidate.length >= 4 && text.contains(candidate, ignoreCase = true))
            ) {
                return ascendClickable(node) ?: node
            }
        }
        for (i in 0 until node.childCount) {
            val hit = findClickableByText(node.getChild(i), candidates)
            if (hit != null) return hit
        }
        return null
    }

    private fun ascendClickable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        var curr = node
        var depth = 0
        while (curr != null && depth < 5) {
            if (curr.isClickable) return curr
            curr = curr.parent
            depth++
        }
        return null
    }

    private fun clickNode(node: AccessibilityNodeInfo) {
        node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    override fun onInterrupt() {
        IconPackAutomationState.clear()
    }

    companion object {
        fun isEnabled(context: Context): Boolean {
            val expected = ComponentName(context, IconPackAccessibilityService::class.java).flattenToString()
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabledServices.split(':').any { it.equals(expected, ignoreCase = true) }
        }
    }
}
