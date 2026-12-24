package com.moroka.aeroxai

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 10, 16)
    private val panel = Color.rgb(20, 19, 31)
    private val purple = Color.rgb(139, 92, 246)
    private val muted = Color.rgb(151, 148, 171)
    private val white = Color.rgb(245, 243, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(22), dp(22), dp(28))
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "MOROKA  /  AEROX"
            textSize = 12f
            letterSpacing = 0.16f
            setTextColor(muted)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        val version = TextView(this).apply {
            text = "BETA  •  0.1.0"
            textSize = 10f
            letterSpacing = 0.08f
            setTextColor(Color.rgb(196, 170, 255))
            gravity = Gravity.CENTER
            setPadding(dp(11), dp(7), dp(11), dp(7))
            background = rounded(Color.rgb(42, 30, 67), 30)
        }
        top.addView(brand, LinearLayout.LayoutParams(0, dp(34), 1f))
        top.addView(version)
        content.addView(top)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(30), dp(18), dp(26))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(39, 26, 65), Color.rgb(20, 19, 34), Color.rgb(16, 17, 27))
            ).apply { cornerRadius = dp(24).toFloat(); setStroke(dp(1), Color.rgb(67, 48, 101)) }
        }
        val orb = TextView(this).apply {
            text = "A"
            textSize = 34f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(167, 119, 255), Color.rgb(91, 49, 165))
            ).apply { shape = GradientDrawable.OVAL }
        }
        hero.addView(orb, LinearLayout.LayoutParams(dp(76), dp(76)).apply { bottomMargin = dp(18) })
        hero.addView(label("AEROX AI", 29f, white, true).apply { letterSpacing = 0.08f })
        hero.addView(label("GEOMETRY DASH ANALYSIS SYSTEM", 10f, muted, true).apply {
            letterSpacing = 0.15f
            setPadding(0, dp(7), 0, dp(18))
        })
        val state = TextView(this).apply {
            text = "●  CAPTURE READY  /  VISUAL SCAN EXPERIMENTAL"
            textSize = 9f
            letterSpacing = 0.06f
            setTextColor(Color.rgb(196, 170, 255))
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(9), dp(12), dp(9))
            background = rounded(Color.rgb(43, 31, 65), 30)
        }
        hero.addView(state)
        content.addView(hero, marginTop(28))

        content.addView(sectionTitle("CONTROL CENTER"), marginTop(28))
        val controlCard = card()
        controlCard.addView(label("Screen analysis", 18f, white, true))
        controlCard.addView(label(
            "Floating HUD and experimental visual scan. Candidate count is heuristic, not classified game objects.",
            13f, muted, false
        ).apply { setPadding(0, dp(8), 0, dp(18)) })
        val disabled = TextView(this).apply {
            text = "EXPERIMENTAL FRAME ANALYZER"
            textSize = 11f
            letterSpacing = 0.07f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(203, 190, 226))
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = rounded(Color.rgb(42, 34, 57), 13)
        }
        controlCard.addView(disabled)
        val captureButton = TextView(this).apply {
            text = "START SCREEN CAPTURE"
            textSize = 12f
            letterSpacing = 0.08f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(14), dp(16), dp(14), dp(16))
            background = rounded(purple, 14)
            setOnClickListener { requestScreenCapture() }
        }
        controlCard.addView(captureButton, marginTop(14))
        val stopButton = TextView(this).apply {
            text = "STOP CAPTURE"
            textSize = 11f
            letterSpacing = 0.08f
            gravity = Gravity.CENTER
            setTextColor(muted)
            setPadding(dp(12), dp(13), dp(12), dp(13))
            background = rounded(Color.rgb(34, 32, 45), 14)
            setOnClickListener { stopService(android.content.Intent(this@MainActivity, CaptureService::class.java)) }
        }
        controlCard.addView(stopButton, marginTop(8))
        content.addView(controlCard, marginTop(12))

        content.addView(sectionTitle("SYSTEM METRICS"), marginTop(25))
        val metrics = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        metrics.addView(metric("FPS", "—", "Capture rate"), LinearLayout.LayoutParams(0, dp(106), 1f))
        metrics.addView(space(10), LinearLayout.LayoutParams(dp(10), 1))
        metrics.addView(metric("OBJECTS", "—", "Detected"), LinearLayout.LayoutParams(0, dp(106), 1f))
        content.addView(metrics, marginTop(12))

        val footer = label("DESIGNED BY MOROKA STUDIO", 10f, Color.rgb(104, 101, 122), true).apply {
            letterSpacing = 0.14f
            gravity = Gravity.CENTER
            setPadding(0, dp(30), 0, dp(4))
        }
        content.addView(footer)
        scroll.addView(content)
        page.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        setContentView(page)
        UpdateChecker(this).check()
    }

    private fun requestScreenCapture() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(android.content.Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            ))
            return
        }
        val manager = getSystemService(android.content.Context.MEDIA_PROJECTION_SERVICE) as android.media.projection.MediaProjectionManager
        startActivityForResult(manager.createScreenCaptureIntent(), 4102)
    }

    @Deprecated("Use Activity Result APIs in a future UI refactor")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 4102 && resultCode == RESULT_OK && data != null) {
            val intent = android.content.Intent(this, CaptureService::class.java).apply {
                putExtra(CaptureService.EXTRA_RESULT_CODE, resultCode)
                putExtra(CaptureService.EXTRA_RESULT_DATA, data)
            }
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            typeface = Typeface.create(if (bold) "sans-serif-medium" else "sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 10f
        letterSpacing = 0.17f
        setTextColor(Color.rgb(158, 139, 198))
        typeface = Typeface.DEFAULT_BOLD
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(17), dp(17), dp(17), dp(17))
        background = rounded(panel, 19).apply { setStroke(dp(1), Color.rgb(45, 40, 61)) }
    }

    private fun metric(name: String, value: String, caption: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(14), dp(12), dp(10), dp(12))
        background = rounded(panel, 17).apply { setStroke(dp(1), Color.rgb(45, 40, 61)) }
        addView(TextView(this@MainActivity).apply {
            text = name
            textSize = 9f
            letterSpacing = 0.12f
            setTextColor(muted)
        })
        addView(TextView(this@MainActivity).apply {
            text = value
            textSize = 25f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(3), 0, dp(1))
        })
        addView(TextView(this@MainActivity).apply {
            text = caption
            textSize = 10f
            setTextColor(muted)
        })
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun space(width: Int): View = View(this)

    private fun marginTop(value: Int) = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = dp(value) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
