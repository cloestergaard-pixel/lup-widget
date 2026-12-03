package dk.lupwidget

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Rect
import android.speech.tts.TextToSpeech
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import java.util.Locale

/** Tilgængelighedstjeneste, der lægger en lup-flade over skærmen. */
class LupService : AccessibilityService() {
    companion object {
        @Volatile var instance: LupService? = null
    }

    private var view: LupView? = null
    private var wm: WindowManager? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pending: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        if (LupPrefs.on(this)) show()
        LupWidget.updateAll(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onUnbind(intent: Intent?): Boolean {
        hide()
        instance = null
        try { tts?.shutdown() } catch (_: Exception) {}
        tts = null
        LupWidget.updateAll(this)
        return super.onUnbind(intent)
    }

    fun isOn(): Boolean = view != null

    fun setOn(on: Boolean) {
        LupPrefs.p(this).edit().putBoolean("on", on).apply()
        if (on) show() else hide()
        speak(if (on) "Lup tændt" else "Lup slukket")
        LupWidget.updateAll(this)
    }

    private fun show() {
        if (view != null) return
        val v = LupView(this)
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        try { wm?.addView(v, lp); view = v } catch (_: Exception) {}
    }

    private fun hide() {
        view?.let { try { wm?.removeView(it) } catch (_: Exception) {} }
        view?.release()
        view = null
    }

    fun speak(text: String) {
        if (!LupPrefs.speak(this) || text.isBlank()) return
        try {
            if (tts == null) {
                pending = text
                tts = TextToSpeech(this) { st ->
                    if (st == TextToSpeech.SUCCESS) {
                        tts?.language = Locale("da", "DK")
                        ttsReady = true
                        pending?.let { tts?.speak(it, TextToSpeech.QUEUE_FLUSH, null, "l") }
                    }
                }
            } else if (ttsReady) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "l")
        } catch (_: Exception) {}
    }

    private fun appName(pkg: String?): String? {
        if (pkg == null) return null
        return try {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
        } catch (_: Exception) { null }
    }

    private fun hit(node: AccessibilityNodeInfo?, x: Int, y: Int, depth: Int): String? {
        if (node == null || depth > 40) return null
        val r = Rect()
        node.getBoundsInScreen(r)
        if (!r.contains(x, y) || !node.isVisibleToUser) return null
        for (i in node.childCount - 1 downTo 0) {
            val s = hit(node.getChild(i), x, y, depth + 1)
            if (s != null) return s
        }
        val d = node.contentDescription?.toString()
        if (!d.isNullOrBlank()) return d
        val t = node.text?.toString()
        if (!t.isNullOrBlank()) return t
        return null
    }

    /** Navnet på det, der er under punktet: fx en app på startskærmen, ellers appens navn. */
    fun labelAt(x: Int, y: Int): String? {
        try {
            for (w in windows) {
                if (w.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) continue
                val r = Rect()
                w.getBoundsInScreen(r)
                if (!r.contains(x, y)) continue
                val root = w.root ?: continue
                return hit(root, x, y, 0) ?: appName(root.packageName?.toString())
            }
        } catch (_: Exception) {}
        return try {
            rootInActiveWindow?.let { hit(it, x, y, 0) ?: appName(it.packageName?.toString()) }
        } catch (_: Exception) { null }
    }
}
