package com.mateus.glasswallsync.iconpack

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.mateus.glasswallsync.GlassWallApp
import com.mateus.glasswallsync.MainActivity

enum class IconPackAutomationMode {
    APPLY,
    SCAN
}

object IconPackAutomationState {
    @Volatile
    var mode: IconPackAutomationMode = IconPackAutomationMode.APPLY

    @Volatile
    var pendingEntry: IconPackEntry? = null

    @Volatile
    var scanSource: IconPackSource? = null

    @Volatile
    var armedAtMs: Long = 0L

    @Volatile
    var stage: Int = 0

    @Volatile
    var scrollAttempts: Int = 0

    @Volatile
    var applyClickedAtMs: Long = 0L

    @Volatile
    var iconTabClickedAtMs: Long = 0L

    val scannedNames: LinkedHashSet<String> = linkedSetOf()

    fun armApply(entry: IconPackEntry) {
        mode = IconPackAutomationMode.APPLY
        pendingEntry = entry
        scanSource = entry.source
        armedAtMs = System.currentTimeMillis()
        stage = 0
        scrollAttempts = 0
        applyClickedAtMs = 0L
        iconTabClickedAtMs = 0L
        scannedNames.clear()
        IconPackAccessibilityService.kickPoll()
    }

    fun armScan(source: IconPackSource) {
        mode = IconPackAutomationMode.SCAN
        pendingEntry = null
        scanSource = source
        armedAtMs = System.currentTimeMillis()
        stage = 0
        scrollAttempts = 0
        applyClickedAtMs = 0L
        iconTabClickedAtMs = 0L
        scannedNames.clear()
        IconPackAccessibilityService.kickPoll()
    }

    fun clear() {
        pendingEntry = null
        scanSource = null
        armedAtMs = 0L
        stage = 0
        scrollAttempts = 0
        applyClickedAtMs = 0L
        iconTabClickedAtMs = 0L
        scannedNames.clear()
    }

    fun isArmed(): Boolean {
        if (armedAtMs == 0L) return false
        if (System.currentTimeMillis() - armedAtMs > 45_000L) {
            clear()
            return false
        }
        return when (mode) {
            IconPackAutomationMode.APPLY -> pendingEntry?.name?.isNotBlank() == true
            IconPackAutomationMode.SCAN -> scanSource != null
        }
    }
}

class IconPackAccessibilityService : AccessibilityService() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var lastActionAtMs = 0L
    private var pollScheduled = false

    private val pollRunnable = object : Runnable {
        override fun run() {
            pollScheduled = false
            if (!IconPackAutomationState.isArmed()) return
            processCurrentWindow()
            if (IconPackAutomationState.isArmed()) {
                schedulePoll(450L)
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        if (IconPackAutomationState.isArmed()) {
            schedulePoll(250L)
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        if (instance === this) instance = null
        mainHandler.removeCallbacks(pollRunnable)
        pollScheduled = false
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        mainHandler.removeCallbacks(pollRunnable)
        pollScheduled = false
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!IconPackAutomationState.isArmed()) return
        val pkg = event?.packageName?.toString() ?: return
        if (pkg != PKG_THEME_PARK && pkg != PKG_SAMSUNG_THEMES && pkg != PKG_ICON_PACK_STUDIO) return
        processCurrentWindow()
        schedulePoll(450L)
    }

    private fun schedulePoll(delayMs: Long) {
        if (pollScheduled) return
        pollScheduled = true
        mainHandler.postDelayed(pollRunnable, delayMs)
    }

    private fun processCurrentWindow() {
        if (!IconPackAutomationState.isArmed()) return
        val root = rootInActiveWindow ?: return
        val pkg = root.packageName?.toString() ?: return
        if (pkg != PKG_THEME_PARK && pkg != PKG_SAMSUNG_THEMES && pkg != PKG_ICON_PACK_STUDIO) return

        val now = System.currentTimeMillis()
        if (IconPackAutomationState.mode == IconPackAutomationMode.SCAN) {
            handleScan(pkg, root, now)
            return
        }

        val target = IconPackAutomationState.pendingEntry ?: return
        when (pkg) {
            PKG_THEME_PARK -> handleThemePark(root, target, now)
            PKG_SAMSUNG_THEMES -> handleSamsungThemes(root, target, now)
            PKG_ICON_PACK_STUDIO -> handleIconPackStudio(root, target, now)
        }
    }

    private fun handleScan(pkg: String, root: AccessibilityNodeInfo, now: Long) {
        val source = IconPackAutomationState.scanSource ?: return
        if (now - lastActionAtMs < 650L) return

        if (IconPackAutomationState.stage == 0) {
            when (pkg) {
                PKG_THEME_PARK -> {
                    val tab = findClickableByText(root, listOf("Icon", "Ícone", "Ícones"), exactOnly = true)
                    if (tab != null) {
                        clickNode(tab)
                        IconPackAutomationState.stage = 1
                        lastActionAtMs = now
                        return
                    }
                }
                PKG_SAMSUNG_THEMES -> {
                    val iconsLabel = findNodeByText(root, listOf("Icons", "Ícones"), exactOnly = true)
                    if (iconsLabel != null && !iconsLabel.isSelected) {
                        val clickableTab = ascendClickable(iconsLabel, maxDepth = 8) ?: iconsLabel
                        clickNode(clickableTab)
                        lastActionAtMs = now
                        return
                    }
                    if (iconsLabel != null && iconsLabel.isSelected) {
                        if (now - lastActionAtMs < 1_000L) return
                        IconPackAutomationState.stage = 1
                    } else {
                        val myStuff = findClickableByText(root, listOf("Meu conteúdo", "Meus itens", "My stuff"), exactOnly = false)
                        if (myStuff != null) {
                            clickNode(myStuff)
                            lastActionAtMs = now
                            return
                        }
                    }
                }
                PKG_ICON_PACK_STUDIO -> {
                    IconPackAutomationState.stage = 1
                }
            }
        }

        val ignoredLabels = setOf(
            "theme park", "theme", "keyboard", "quick panel", "icon", "icons", "ícone", "ícones",
            "volume panel", "create new", "criar novo", "themes", "temas", "wallpapers",
            "papéis de parede", "pap. par.", "aods", "meu conteúdo", "meus itens", "my stuff",
            "installed", "instalados", "purchased", "comprados", "apply", "aplicar",
            "delete", "excluir", "edit", "editar", "icon pack studio", "library", "biblioteca",
            "community", "comunidade", "my packs", "meus pacotes", "explore", "explorar",
            "search", "pesquisar", "settings", "configurações", "download", "baixar",
            "free", "grátis", "all", "todos", "icon pack", "hot", "new", "7 days",
            "30 days", "all time", "animated", "video"
        )

        collectVisiblePackLabels(root, ignoredLabels, IconPackAutomationState.scannedNames)

        if (IconPackAutomationState.scrollAttempts < 3) {
            val scrollable = findFirstScrollable(root)
            if (scrollable != null) {
                scrollable.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
                IconPackAutomationState.scrollAttempts++
                lastActionAtMs = now
                return
            }
        }

        val results = IconPackAutomationState.scannedNames.toList()
        (applicationContext as? GlassWallApp)?.iconPackRepository?.addDiscoveredPacks(source, results)
        IconPackAutomationState.clear()
        lastActionAtMs = now

        val returnIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        runCatching { startActivity(returnIntent) }
    }

    private fun collectVisiblePackLabels(
        node: AccessibilityNodeInfo?,
        ignored: Set<String>,
        out: MutableSet<String>
    ) {
        if (node == null) return
        val text = node.text?.toString()?.trim().orEmpty()
        val lower = text.lowercase()
        val hasLeadingSymbol = text.isNotEmpty() && !text[0].isLetterOrDigit() && text[0] != '['
        val isAutoUser = Regex("^user\\d+$", RegexOption.IGNORE_CASE).matches(text)
        if (text.length in 2..48 &&
            !hasLeadingSymbol &&
            !isAutoUser &&
            !text.all { it.isDigit() || it == ':' || it == '.' || it == '%' } &&
            lower !in ignored &&
            !text.startsWith("Click ", ignoreCase = true) &&
            !text.startsWith("Toque ", ignoreCase = true)
        ) {
            out.add(text)
        }
        for (i in 0 until node.childCount) {
            collectVisiblePackLabels(node.getChild(i), ignored, out)
        }
    }

    private fun handleThemePark(root: AccessibilityNodeInfo, target: IconPackEntry, now: Long) {
        val candidates = buildNameCandidates(target)

        if (IconPackAutomationState.stage == 3) {
            val confirmBtn = findClickableByText(
                root,
                listOf("OK", "Confirm", "Confirmar", "Continue", "Continuar"),
                exactOnly = true
            )
            if (confirmBtn != null && now - lastActionAtMs >= 500L) {
                val isDefaultThemePrompt = hasText(root, listOf("default theme", "tema padrão"))
                clickNode(confirmBtn)
                if (isDefaultThemePrompt) {
                    // Theme Park first resets to the default theme, then returns to the list;
                    // re-arm stage 0 so we automatically click the icon pack -> Apply on pass 2.
                    IconPackAutomationState.stage = 0
                    IconPackAutomationState.scrollAttempts = 0
                    IconPackAutomationState.iconTabClickedAtMs = 0L
                    IconPackAutomationState.applyClickedAtMs = 0L
                    IconPackAutomationState.armedAtMs = now
                    lastActionAtMs = now + 2_800L
                } else {
                    lastActionAtMs = now
                }
                return
            }

            val elapsedSinceApply = now - IconPackAutomationState.applyClickedAtMs
            val stillApplying = hasText(root, listOf("Applying", "Aplicando"))
            val applyStillVisible = findClickableByText(root, listOf("Apply", "Aplicar"), exactOnly = true) != null

            if ((!stillApplying && !applyStillVisible && elapsedSinceApply >= 3_500L) || elapsedSinceApply >= 9_000L) {
                IconPackAutomationState.clear()
                lastActionAtMs = now
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
            return
        }

        if (now - lastActionAtMs < 600L) return

        val popupApplyBtn = findClickableByText(root, listOf("Apply", "Aplicar"), exactOnly = true)
        if (popupApplyBtn != null && IconPackAutomationState.stage >= 1) {
            clickNode(popupApplyBtn)
            IconPackAutomationState.stage = 3
            IconPackAutomationState.applyClickedAtMs = now
            lastActionAtMs = now
            return
        }

        val alreadyAppliedBtn = findClickableByText(root, listOf("Unapply", "Desaplicar"), exactOnly = true)
        if (alreadyAppliedBtn != null && IconPackAutomationState.stage >= 1) {
            IconPackAutomationState.clear()
            lastActionAtMs = now
            performGlobalAction(GLOBAL_ACTION_BACK)
            performGlobalAction(GLOBAL_ACTION_HOME)
            return
        }

        if (IconPackAutomationState.stage == 0) {
            val directPack = findClickableByText(root, candidates, exactOnly = true)
            if (directPack != null) {
                clickNode(directPack)
                IconPackAutomationState.stage = 2
                lastActionAtMs = now
                return
            }

            val iconTab = findClickableByText(root, listOf("Icon", "Ícone", "Ícones"), exactOnly = true)
            if (iconTab != null) {
                clickNode(iconTab)
                IconPackAutomationState.stage = 1
                IconPackAutomationState.iconTabClickedAtMs = now
                lastActionAtMs = now
                return
            }
        }

        if (IconPackAutomationState.stage <= 1) {
            val packNode = findClickableByText(root, candidates, exactOnly = true)
                ?: findClickableByText(root, candidates, exactOnly = false)
            if (packNode != null) {
                clickNode(packNode)
                IconPackAutomationState.stage = 2
                lastActionAtMs = now
                return
            }

            // Wait for Icon tab grid animation to settle before scrolling
            if (now - IconPackAutomationState.iconTabClickedAtMs >= 1_100L &&
                IconPackAutomationState.scrollAttempts < 4
            ) {
                val scrollable = findFirstScrollable(root)
                if (scrollable != null) {
                    scrollable.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
                    IconPackAutomationState.scrollAttempts++
                    lastActionAtMs = now
                    return
                }
            }
        }

        if (popupApplyBtn != null) {
            clickNode(popupApplyBtn)
            IconPackAutomationState.stage = 3
            IconPackAutomationState.applyClickedAtMs = now
            lastActionAtMs = now
        }
    }

    private fun handleSamsungThemes(root: AccessibilityNodeInfo, target: IconPackEntry, now: Long) {
        val candidates = buildNameCandidates(target)

        if (IconPackAutomationState.stage == 3) {
            val confirmBtn = findClickableByText(
                root,
                listOf("OK", "Confirm", "Confirmar", "Apply", "Aplicar", "Continue", "Continuar"),
                exactOnly = true
            )
            if (confirmBtn != null && now - lastActionAtMs >= 600L) {
                clickNode(confirmBtn)
                lastActionAtMs = now
                return
            }
            val stillApplying = hasText(root, listOf("Applying", "Aplicando", "%"))
            if ((!stillApplying && now - IconPackAutomationState.applyClickedAtMs >= 3_000L) ||
                now - IconPackAutomationState.applyClickedAtMs >= 10_000L
            ) {
                IconPackAutomationState.clear()
                lastActionAtMs = now
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
            return
        }

        if (now - lastActionAtMs < 600L) return

        val applyBtn = findClickableByText(root, listOf("Apply", "Aplicar"), exactOnly = true)
        if (applyBtn != null && IconPackAutomationState.stage >= 1) {
            clickNode(applyBtn)
            IconPackAutomationState.stage = 3
            IconPackAutomationState.applyClickedAtMs = now
            lastActionAtMs = now
            return
        }

        if (IconPackAutomationState.stage == 0) {
            val iconsLabel = findNodeByText(root, listOf("Icons", "Ícones"), exactOnly = true)
            if (iconsLabel != null && !iconsLabel.isSelected) {
                val clickableTab = ascendClickable(iconsLabel, maxDepth = 8) ?: iconsLabel
                clickNode(clickableTab)
                lastActionAtMs = now
                return
            }
            if (iconsLabel != null && iconsLabel.isSelected) {
                IconPackAutomationState.stage = 1
            } else {
                val myStuff = findClickableByText(root, listOf("Meu conteúdo", "Meus itens", "My stuff"), exactOnly = false)
                if (myStuff != null) {
                    clickNode(myStuff)
                    lastActionAtMs = now
                    return
                }
            }
        }

        if (IconPackAutomationState.stage <= 1) {
            val packNode = findClickableByText(root, candidates, exactOnly = true)
                ?: findClickableByText(root, candidates, exactOnly = false)
            if (packNode != null) {
                clickNode(packNode)
                IconPackAutomationState.stage = 2
                lastActionAtMs = now
                return
            }

            if (IconPackAutomationState.scrollAttempts < 4) {
                val scrollable = findFirstScrollable(root)
                if (scrollable != null) {
                    scrollable.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
                    IconPackAutomationState.scrollAttempts++
                    lastActionAtMs = now
                    return
                }
            }
        }

        if (applyBtn != null) {
            clickNode(applyBtn)
            IconPackAutomationState.stage = 3
            IconPackAutomationState.applyClickedAtMs = now
            lastActionAtMs = now
        }
    }

    private fun handleIconPackStudio(root: AccessibilityNodeInfo, target: IconPackEntry, now: Long) {
        val candidates = buildNameCandidates(target)

        if (IconPackAutomationState.stage == 3) {
            val confirmBtn = findClickableByText(
                root,
                listOf("OK", "Confirm", "Confirmar", "Export", "Exportar", "Apply", "Aplicar", "Install", "Instalar"),
                exactOnly = true
            )
            if (confirmBtn != null && now - lastActionAtMs >= 700L) {
                clickNode(confirmBtn)
                lastActionAtMs = now
                return
            }
            if (now - IconPackAutomationState.applyClickedAtMs >= 4_000L) {
                IconPackAutomationState.clear()
                lastActionAtMs = now
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
            return
        }

        if (now - lastActionAtMs < 650L) return

        val actionBtn = findClickableByText(
            root,
            listOf("Apply", "Aplicar", "Export", "Exportar"),
            exactOnly = true
        )
        if (actionBtn != null && IconPackAutomationState.stage >= 1) {
            clickNode(actionBtn)
            IconPackAutomationState.stage = 3
            IconPackAutomationState.applyClickedAtMs = now
            lastActionAtMs = now
            return
        }

        if (IconPackAutomationState.stage <= 1) {
            val packNode = findClickableByText(root, candidates, exactOnly = true)
                ?: findClickableByText(root, candidates, exactOnly = false)
            if (packNode != null) {
                clickNode(packNode)
                IconPackAutomationState.stage = 2
                lastActionAtMs = now
                return
            }

            if (IconPackAutomationState.scrollAttempts < 4) {
                val scrollable = findFirstScrollable(root)
                if (scrollable != null) {
                    scrollable.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
                    IconPackAutomationState.scrollAttempts++
                    lastActionAtMs = now
                    return
                }
            }
        }
    }

    private fun buildNameCandidates(target: IconPackEntry): List<String> {
        val base = target.name.trim()
        val aliases = linkedSetOf(base)
        when {
            base.contains("Vanta", ignoreCase = true) || target.packageName.contains("vanta", ignoreCase = true) -> {
                aliases.add("VantaIcons")
                aliases.add("Vanta Glass Icons")
            }
            base.contains("Icon Pack Studio", ignoreCase = true) ||
                base.contains("IPS", ignoreCase = true) ||
                target.packageName.contains("iconpackstudio", ignoreCase = true) -> {
                aliases.add("IPSExported")
                aliases.add("Icon Pack Studio")
            }
            base.equals("JellyGloss", ignoreCase = true) -> {
                aliases.add("JellyGloss")
            }
            base.equals("JellyGlossAll", ignoreCase = true) -> {
                aliases.add("JellyGlossAll")
            }
            target.packageName.contains("jellygloss", ignoreCase = true) -> {
                aliases.add("JellyGloss")
                aliases.add("JellyGlossAll")
            }
            base.contains("Obsidian", ignoreCase = true) || target.packageName.contains("obsidian", ignoreCase = true) -> {
                aliases.add("ObsidianStone")
            }
            base.contains("Padrão", ignoreCase = true) || base.equals("Default", ignoreCase = true) -> {
                aliases.add("Default")
                aliases.add("Padrão")
            }
        }
        return aliases.toList()
    }

    private fun hasText(node: AccessibilityNodeInfo?, candidates: List<String>): Boolean {
        if (node == null) return false
        val text = node.text?.toString()?.trim().orEmpty()
        if (text.isNotEmpty() && candidates.any { text.contains(it, ignoreCase = true) }) {
            return true
        }
        for (i in 0 until node.childCount) {
            if (hasText(node.getChild(i), candidates)) return true
        }
        return false
    }

    private fun findFirstScrollable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.isScrollable && node.childCount > 0) return node
        for (i in 0 until node.childCount) {
            val hit = findFirstScrollable(node.getChild(i))
            if (hit != null) return hit
        }
        return null
    }

    private fun findNodeByText(
        node: AccessibilityNodeInfo?,
        candidates: List<String>,
        exactOnly: Boolean = false
    ): AccessibilityNodeInfo? {
        if (node == null) return null
        for (candidate in candidates) {
            val hit = findNodeForSingleCandidate(node, candidate, exactOnly)
            if (hit != null) return hit
        }
        return null
    }

    private fun findNodeForSingleCandidate(
        node: AccessibilityNodeInfo?,
        candidate: String,
        exactOnly: Boolean
    ): AccessibilityNodeInfo? {
        if (node == null) return null
        val text = node.text?.toString()?.trim().orEmpty()
        val desc = node.contentDescription?.toString()?.trim().orEmpty()
        val matched = if (exactOnly) {
            text.equals(candidate, ignoreCase = true) || desc.equals(candidate, ignoreCase = true)
        } else {
            text.equals(candidate, ignoreCase = true) ||
                desc.equals(candidate, ignoreCase = true) ||
                (candidate.length >= 4 && text.contains(candidate, ignoreCase = true))
        }
        if (matched) return node
        for (i in 0 until node.childCount) {
            val hit = findNodeForSingleCandidate(node.getChild(i), candidate, exactOnly)
            if (hit != null) return hit
        }
        return null
    }

    private fun findClickableByText(
        node: AccessibilityNodeInfo?,
        candidates: List<String>,
        exactOnly: Boolean = false
    ): AccessibilityNodeInfo? {
        val hit = findNodeByText(node, candidates, exactOnly) ?: return null
        return ascendClickable(hit, maxDepth = 8) ?: hit
    }

    private fun ascendClickable(node: AccessibilityNodeInfo?, maxDepth: Int = 5): AccessibilityNodeInfo? {
        var curr = node
        var depth = 0
        while (curr != null && depth < maxDepth) {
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
        mainHandler.removeCallbacks(pollRunnable)
        pollScheduled = false
    }

    companion object {
        private const val PKG_THEME_PARK = "com.samsung.android.themedesigner"
        private const val PKG_SAMSUNG_THEMES = "com.samsung.android.themestore"
        private const val PKG_ICON_PACK_STUDIO = "ginlemon.iconpackstudio"

        @Volatile
        var instance: IconPackAccessibilityService? = null
            private set

        fun kickPoll() {
            val svc = instance ?: return
            svc.mainHandler.post { svc.schedulePoll(250L) }
        }

        fun launchFromPrivilegedContext(context: Context, intent: Intent) {
            val svc = instance
            if (svc != null) {
                runCatching {
                    svc.startActivity(intent)
                    return
                }
            }
            context.startActivity(intent)
        }

        fun isEnabled(context: Context): Boolean {
            if (instance != null) return true
            val expected = ComponentName(context, IconPackAccessibilityService::class.java).flattenToString()
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabledServices.split(':').any { it.equals(expected, ignoreCase = true) }
        }
    }
}
