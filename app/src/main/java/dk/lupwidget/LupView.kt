package dk.lupwidget

import android.accessibilityservice.AccessibilityService
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.MotionEvent
import android.view.View

/** Fladen over skærmen: fører man fingeren hen over den, vises en forstørrelse. */
class LupView(private val svc: LupService) : View(svc) {
    private val handler = Handler(Looper.getMainLooper())
    private var bmp: Bitmap? = null
    private var capturing = false
    private var down = false
    private var barDown = false
    private var tx = 0f
    private var ty = 0f
    private var label = ""
    private var lastSpoken: String? = null
    private val dens = resources.displayMetrics.density
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.DEFAULT_BOLD }
    private val barH get() = 64f * dens

    private val labelRunnable = Runnable { computeLabel() }

    fun release() {
        handler.removeCallbacksAndMessages(null)
        bmp?.recycle()
        bmp = null
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (e.y > height - barH) { barDown = true; return true }
                down = true
                tx = e.x; ty = e.y
                bmp?.recycle(); bmp = null
                lastSpoken = null
                label = ""
                capture()
                handler.removeCallbacks(labelRunnable)
                handler.postDelayed(labelRunnable, 250)
                invalidate()
            }
            MotionEvent.ACTION_MOVE -> if (down) {
                tx = e.x; ty = e.y
                handler.removeCallbacks(labelRunnable)
                handler.postDelayed(labelRunnable, 220)
                invalidate()
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (barDown) {
                    barDown = false
                    if (e.actionMasked == MotionEvent.ACTION_UP && e.y > height - barH) svc.setOn(false)
                }
                down = false
                handler.removeCallbacks(labelRunnable)
                invalidate()
            }
        }
        return true
    }

    private fun capture() {
        if (Build.VERSION.SDK_INT < 30 || capturing) return
        capturing = true
        try {
            svc.takeScreenshot(Display.DEFAULT_DISPLAY, svc.mainExecutor, object : AccessibilityService.TakeScreenshotCallback {
                override fun onSuccess(r: AccessibilityService.ScreenshotResult) {
                    try {
                        val hb = r.hardwareBuffer
                        val hw = Bitmap.wrapHardwareBuffer(hb, r.colorSpace)
                        val soft = hw?.copy(Bitmap.Config.ARGB_8888, false)
                        hb.close()
                        if (soft != null) { bmp?.recycle(); bmp = soft }
                    } catch (_: Exception) {}
                    capturing = false
                    invalidate()
                }

                override fun onFailure(errorCode: Int) {
                    capturing = false
                    handler.postDelayed({ if (down && bmp == null) capture() }, 450)
                }
            })
        } catch (e: Exception) { capturing = false }
    }

    private fun sizeFrac() = when (LupPrefs.size(svc)) { 0 -> 0.20f; 2 -> 0.40f; else -> 0.30f }

    private fun srcCenter(): Pair<Float, Float> {
        val z = LupPrefs.zoom(svc)
        val lensW = width * 0.94f
        val lensH = height * sizeFrac()
        val sw = lensW / z
        val sh = lensH / z
        val cx = tx.coerceIn(sw / 2, width - sw / 2)
        val cy0 = if (LupPrefs.above(svc)) ty - 120f * dens else ty
        val cy = cy0.coerceIn(sh / 2, height - sh / 2)
        return Pair(cx, cy)
    }

    private fun computeLabel() {
        if (!down) return
        val loc = IntArray(2)
        getLocationOnScreen(loc)
        val (cx, cy) = srcCenter()
        val l = svc.labelAt((cx + loc[0]).toInt(), (cy + loc[1]).toInt())
        if (l != lastSpoken) {
            lastSpoken = l
            label = l ?: ""
            if (label.isNotEmpty()) svc.speak(label)
            invalidate()
        }
    }

    override fun onDraw(c: Canvas) {
        stroke.color = 0xFFFFD600.toInt(); stroke.strokeWidth = 6f * dens
        c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), stroke)
        fill.color = 0xFFFF3D3D.toInt()
        c.drawRect(0f, height - barH, width.toFloat(), height.toFloat(), fill)
        text.color = Color.BLACK; text.textSize = 26f * dens; text.textAlign = Paint.Align.CENTER
        c.drawText("✖ SLUK LUP", width / 2f, height - barH / 2f + 9f * dens, text)

        if (!down) return
        val z = LupPrefs.zoom(svc)
        val lensW = width * 0.94f
        val lensH = height * sizeFrac()
        val sw = lensW / z
        val sh = lensH / z
        val (cx, cy) = srcCenter()

        stroke.color = 0xFFFFD600.toInt(); stroke.strokeWidth = 3f * dens
        c.drawRect(cx - sw / 2, cy - sh / 2, cx + sw / 2, cy + sh / 2, stroke)

        var top = cy - sh / 2 - 22f * dens - lensH
        if (top < 6f * dens) top = cy + sh / 2 + 22f * dens
        val maxTop = height - barH - 6f * dens - lensH
        if (top > maxTop) top = maxTop
        val left = (width - lensW) / 2
        val dst = RectF(left, top, left + lensW, top + lensH)
        val radius = 22f * dens

        c.save()
        val path = Path()
        path.addRoundRect(dst, radius, radius, Path.Direction.CW)
        c.clipPath(path)
        fill.color = Color.BLACK
        c.drawRect(dst, fill)
        val b = bmp
        if (b != null) {
            val loc = IntArray(2)
            getLocationOnScreen(loc)
            val srcW = sw.toInt().coerceIn(1, b.width)
            val srcH = sh.toInt().coerceIn(1, b.height)
            val sx = ((cx + loc[0]) - sw / 2).toInt().coerceIn(0, b.width - srcW)
            val sy = ((cy + loc[1]) - sh / 2).toInt().coerceIn(0, b.height - srcH)
            c.drawBitmap(b, Rect(sx, sy, sx + srcW, sy + srcH), dst, null)
        } else {
            text.color = Color.WHITE; text.textSize = 30f * dens; text.textAlign = Paint.Align.CENTER
            val msg = if (Build.VERSION.SDK_INT < 30) label.ifEmpty { "Kræver Android 11" } else "Henter..."
            c.drawText(msg, dst.centerX(), dst.centerY() + 10f * dens, text)
        }
        c.restore()

        stroke.color = 0xFFFFD600.toInt(); stroke.strokeWidth = 5f * dens
        c.drawRoundRect(dst, radius, radius, stroke)

        if (label.isNotEmpty()) {
            val shown = if (label.length > 30) label.take(29) + "…" else label
            text.textSize = 26f * dens; text.textAlign = Paint.Align.LEFT
            val w = text.measureText(shown) + 36f * dens
            val h = 44f * dens
            val chip = RectF(dst.left + 10f * dens, dst.top + 10f * dens, dst.left + 10f * dens + w, dst.top + 10f * dens + h)
            fill.color = 0xFFFFD600.toInt()
            c.drawRoundRect(chip, 12f * dens, 12f * dens, fill)
            text.color = Color.BLACK
            c.drawText(shown, chip.left + 18f * dens, chip.bottom - 12f * dens, text)
        }
    }
}
