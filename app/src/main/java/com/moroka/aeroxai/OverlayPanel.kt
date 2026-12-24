package com.moroka.aeroxai

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayPanel(private val context: Context) {
    private val manager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private var panel: LinearLayout? = null
    private var stats: TextView? = null
    private lateinit var params: WindowManager.LayoutParams

    private val ticker = object : Runnable {
        override fun run() {
            stats?.text = "FPS  ${CaptureService.captureFps}     OBJECT CANDIDATES  ${CaptureService.candidateCount}"
            handler.postDelayed(this, 500)
        }
    }

    fun show() {
        if (panel != null || !android.provider.Settings.canDrawOverlays(context)) return
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        params = WindowManager.LayoutParams(-2, -2, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 150
        }

        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 10, 14, 10)
            background = GradientDrawable().apply {
                setColor(Color.argb(238, 17, 15, 28))
                cornerRadius = 18f
                setStroke(2, Color.rgb(132, 88, 205))
            }
        }
        val header = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val name = TextView(context).apply { text = "AEROX  •  LIVE"; textSize = 11f; setTextColor(Color.rgb(207, 184, 255)); setPadding(2, 3, 18, 5) }
        val fold = TextView(context).apply { text = "—"; textSize = 18f; setTextColor(Color.WHITE); setPadding(8, 0, 8, 4) }
        val close = TextView(context).apply { text = "×"; textSize = 20f; setTextColor(Color.WHITE); setPadding(8, 0, 2, 4) }
        header.addView(name, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(fold)
        header.addView(close)
        box.addView(header)
        stats = TextView(context).apply { text = "FPS  --     OBJECT CANDIDATES  --"; textSize = 10f; setTextColor(Color.WHITE); setPadding(2, 5, 2, 3) }
        box.addView(stats)
        val note = TextView(context).apply { text = "EXPERIMENTAL VISUAL SCAN"; textSize = 8f; setTextColor(Color.rgb(165, 150, 190)); setPadding(2, 4, 2, 0) }
        box.addView(note)

        fold.setOnClickListener {
            val hidden = stats?.visibility == View.GONE
            stats?.visibility = if (hidden) View.VISIBLE else View.GONE
            note.visibility = if (hidden) View.VISIBLE else View.GONE
        }
        close.setOnClickListener { hide() }

        header.setOnTouchListener(object : View.OnTouchListener {
            var downX = 0f
            var downY = 0f
            var startX = 0
            var startY = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { downX = e.rawX; downY = e.rawY; startX = params.x; startY = params.y; return true }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX + (e.rawX - downX).toInt()
                        params.y = startY + (e.rawY - downY).toInt()
                        try { manager.updateViewLayout(box, params) } catch (_: Exception) {}
                        return true
                    }
                }
                return false
            }
        })
        panel = box
        try { manager.addView(box, params); handler.post(ticker) } catch (_: Exception) { panel = null }
    }

    fun hide() {
        handler.removeCallbacks(ticker)
        val current = panel ?: return
        try { manager.removeView(current) } catch (_: Exception) {}
        panel = null
    }
}