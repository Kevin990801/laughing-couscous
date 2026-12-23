package tw.asm.livewallpaper

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import android.os.Handler
import android.os.Looper
import java.util.Locale

class AsmWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = AsmEngine()

    inner class AsmEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private var snapshot: SystemSnapshot? = null
        private val bg = Paint().apply { color = 0xFF050607.toInt() }
        private val panel = Paint().apply { color = 0xFF10161C.toInt() }
        private val white = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF2F5F7.toInt(); textSize = 30f; typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        private val muted = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF87939D.toInt(); textSize = 17f; typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        private val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF50D6A0.toInt(); textSize = 25f; typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF29323A.toInt(); strokeWidth = 1f }
        private val update = object : Runnable {
            override fun run() {
                if (!visible) return
                snapshot = runCatching { SystemSnapshot.read(this@AsmWallpaperService) }.getOrNull()
                drawFrame()
                handler.postDelayed(this, 3000L)
            }
        }

        override fun onVisibilityChanged(visibleNow: Boolean) {
            visible = visibleNow
            if (visible) { handler.removeCallbacks(update); handler.post(update) }
            else handler.removeCallbacks(update)
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            drawFrame()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(update)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            handler.removeCallbacks(update)
            super.onDestroy()
        }

        private fun drawFrame() {
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) render(canvas, snapshot)
            } catch (_: Exception) {
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas)
            }
        }

        private fun render(c: Canvas, s: SystemSnapshot?) {
            val w = c.width.toFloat()
            val h = c.height.toFloat()
            val scale = (w / 440f).coerceIn(0.75f, 1.35f)
            c.save()
            c.scale(scale, scale)
            val width = w / scale
            val height = h / scale
            c.drawColor(0xFF080A0D.toInt())

            val pad = 22f
            val gap = 10f
            val card = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF191F27.toInt() }
            val cardAlt = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF202832.toInt() }
            val hairline = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF303A45.toInt(); strokeWidth = 1f }
            val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF9AA8B7.toInt(); textSize = 12f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            }
            val value = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFF3F6FA.toInt(); textSize = 25f
                typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            }
            val small = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFB2BDC9.toInt(); textSize = 12f
                typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            }
            val green = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF83D6A7.toInt() }
            val blue = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF91BFFF.toInt() }
            val purple = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFB6A1F5.toInt() }
            val amber = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE8BD78.toInt() }

            fun text(txt: String, x: Float, y: Float, paint: Paint, max: Int = 40) {
                val t = if (txt.length > max) txt.take(max - 1) + "…" else txt
                c.drawText(t, x, y, paint)
            }
            fun cardRect(x: Float, y: Float, cw: Float, ch: Float, p: Paint = card) {
                c.drawRoundRect(x, y, x + cw, y + ch, 19f, 19f, p)
            }
            fun heading(txt: String, x: Float, y: Float, tint: Paint = label) = text(txt.uppercase(Locale.US), x, y, tint)
            fun sub(txt: String, x: Float, y: Float, max: Int = 34) = text(txt, x, y, small, max)
            fun big(txt: String, x: Float, y: Float, size: Float = 25f) {
                value.textSize = size
                text(txt, x, y, value, 22)
                value.textSize = 25f
            }
            fun gb(v: Long) = String.format(Locale.US, "%.1f GB", v / 1_073_741_824.0)

            // Keep the native lock-screen clock/notification region clear.
            // Cards below use independent vertical tracks. Their widths/heights follow
            // the amount and type of information instead of forming aligned table rows.
            val date = java.text.SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(java.util.Date())
            val usable = width - pad * 2
            // Content-led masonry proportions. Each card chooses a width suited to its
            // information density; the two vertical tracks advance independently.
            val leftW = usable * 0.60f
            val rightW = usable - leftW - gap
            val leftX = pad
            val rightX = leftX + leftW + gap
            var leftY = 330f
            var rightY = 330f

            fun drawCard(x: Float, y: Float, cw: Float, ch: Float, title: String,
                         titlePaint: Paint = label, background: Paint = card) {
                cardRect(x, y, cw, ch, background)
                heading(title, x + 14f, y + 22f, titlePaint)
            }
            fun drawBattery(y: Float) {
                drawCard(pad, y, usable, 96f, "BATTERY", green, cardAlt)
                big(if (s != null && s.batteryPercent >= 0) "${s.batteryPercent}%" else "--", pad + 15f, y + 59f, 31f)
                if (s != null) {
                    sub("${s.batteryVoltage?.let { "$it V" } ?: "Voltage N/A"}   ·   ${s.batteryTempC?.let { "$it°C" } ?: "Temp N/A"}", pad + 15f, y + 81f)
                    val pct = s.batteryPercent.coerceIn(0, 100) / 100f
                    c.drawRoundRect(width - 118f, y + 48f, width - 17f, y + 56f, 5f, 5f, hairline)
                    c.drawRoundRect(width - 118f, y + 48f, width - 118f + 101f * pct, y + 56f, 5f, 5f, green)
                } else sub("Collecting battery information", pad + 15f, y + 81f)
            }

            // Small identity line, not a second clock. The system owns the actual clock.
            text("ASM", pad, 306f, white.apply { textSize = 18f; color = 0xFFE9EEF4.toInt() })
            text("HARDWARE OVERVIEW", pad + 48f, 306f, muted.apply { textSize = 10f }, 24)
            c.drawLine(pad, 318f, width - pad, 318f, hairline)

            if (s == null) {
                drawCard(pad, 330f, usable, 90f, "INITIALIZING")
                big("Collecting data", pad + 15f, 389f, 20f)
                leftY = 435f
                rightY = 435f
            } else {
                drawBattery(330f)
                leftY = 438f
                rightY = 438f

                // Left track: processor and live network facts.
                drawCard(leftX, leftY, leftW, 132f, "PROCESSOR", blue)
                big("${s.cpuCores} cores", leftX + 14f, leftY + 57f, 25f)
                sub(s.cpuName, leftX + 14f, leftY + 81f, 25)
                sub(s.cpuFreqs.take(2).joinToString("  ") { it.substringAfter("  ") }, leftX + 14f, leftY + 103f, 24)
                leftY += 144f

                drawCard(leftX, leftY, leftW * 0.88f, 91f, "NETWORK", blue, cardAlt)
                big("RX / TX", leftX + 14f, leftY + 54f, 20f)
                sub("${gb(s.rxBytes)} / ${gb(s.txBytes)}", leftX + 14f, leftY + 75f, 25)
                leftY += 103f

                drawCard(leftX, leftY, leftW * 0.66f, 78f, "THERMAL", amber)
                big(s.thermalStatus, leftX + 14f, leftY + 55f, 17f)
                sub("system status", leftX + 14f, leftY + 69f, 20)
                leftY += 90f

                // Right track is independent: card positions do not snap to left-row heights.
                drawCard(rightX, rightY, rightW, 112f, "MEMORY", purple, cardAlt)
                big(gb(s.ramTotal - s.ramAvailable), rightX + 13f, rightY + 55f, 22f)
                sub("of ${gb(s.ramTotal)}", rightX + 13f, rightY + 76f, 18)
                val rp = if (s.ramTotal > 0) (s.ramTotal - s.ramAvailable).toFloat() / s.ramTotal else 0f
                c.drawRoundRect(rightX + 13f, rightY + 87f, rightX + rightW - 13f, rightY + 93f, 4f, 4f, hairline)
                c.drawRoundRect(rightX + 13f, rightY + 87f, rightX + 13f + (rightW - 26f) * rp.coerceIn(0f, 1f), rightY + 93f, 4f, 4f, purple)
                rightY += 124f

                drawCard(rightX, rightY, rightW * 0.92f, 96f, "STORAGE", amber)
                big(gb(s.storageFree), rightX + 13f, rightY + 57f, 22f)
                sub("available", rightX + 13f, rightY + 78f, 18)
                rightY += 108f

                drawCard(rightX, rightY, rightW * 0.78f, 83f, "GPU", purple, cardAlt)
                sub(s.gpu, rightX + 13f, rightY + 48f, 18)
                sub("utilization unavailable", rightX + 13f, rightY + 67f, 20)
                rightY += 95f

                drawCard(rightX, rightY, rightW * 0.90f, 76f, "UPTIME", amber)
                big("${s.uptimeSeconds / 3600}h ${(s.uptimeSeconds % 3600) / 60}m", rightX + 13f, rightY + 55f, 17f)
                rightY += 88f
            }

            // Footer follows the taller track, but never overlaps the system safe area.
            val contentBottom = maxOf(leftY, rightY)
            val footerY = (height - 34f).coerceAtLeast(contentBottom + 18f)
            text("ASM 0.4.2  ·  $date", pad, footerY, muted.apply { textSize = 10f }, 38)
            c.restore()
        }
    }
}
