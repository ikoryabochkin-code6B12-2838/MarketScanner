package com.example.marketscanner

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val green = 0xFFB7F36B.toInt()
    private val dark = 0xFF101510.toInt()
    private val muted = 0xFF9BA595.toInt()
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); render() }
    override fun onResume() { super.onResume(); if (::root.isInitialized) render() }

    private fun render() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(34), dp(24), dp(28))
            background = rounded(dark, dp(26).toFloat())
        }
        val title = TextView(this).apply {
            text = "MarketScanner"; textSize = 31f
            typeface = Typeface.create("cursive", Typeface.BOLD_ITALIC)
            setTextColor(green); gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Твой рынок. Твои правила."; textSize = 15f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(0xFFE7EBDD.toInt()); gravity = Gravity.CENTER
            setPadding(0, dp(7), 0, dp(24))
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(0xFF1B241B.toInt(), dp(22).toFloat())
            elevation = dp(5).toFloat()
        }
        card.addView(TextView(this).apply {
            text = "СТАТУС ПРИЛОЖЕНИЯ"; textSize = 11f; letterSpacing = .12f; setTextColor(muted)
        })
        card.addView(TextView(this).apply {
            text = if (Settings.canDrawOverlays(this@MainActivity)) "●  Разрешение включено"
                else "○  Нужно разрешить отображение поверх окон"
            textSize = 14f
            setTextColor(if (Settings.canDrawOverlays(this@MainActivity)) green else 0xFFE7EBDD.toInt())
            setPadding(0, dp(9), 0, dp(5))
        })
        card.addView(TextView(this).apply {
            text = "Плавающая панель открывается поверх других приложений. Сканирование рынка пока не подключено."
            textSize = 13f; setTextColor(muted); setLineSpacing(dp(3).toFloat(), 1f)
        })
        val permission = actionButton("Разрешить наложение", 0xFF293729.toInt(), 0xFFE7F4DC.toInt()).apply {
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
        }
        val start = actionButton("Запустить плавающее окно", green, dark).apply {
            isEnabled = Settings.canDrawOverlays(this@MainActivity)
            alpha = if (isEnabled) 1f else .45f
            setOnClickListener {
                startService(Intent(this@MainActivity, OverlayService::class.java)); finish()
            }
        }
        val footer = TextView(this).apply {
            text = "MARKETSCANNER  •  BETA 0.1"; textSize = 10f; letterSpacing = .14f
            setTextColor(0xFF697565.toInt()); gravity = Gravity.CENTER; setPadding(0, dp(26), 0, 0)
        }
        root.addView(title); root.addView(subtitle)
        root.addView(card, matchWrap(dp(18)))
        root.addView(permission, matchWrap(dp(10)))
        root.addView(start, matchWrap()); root.addView(footer)
        setContentView(root)
        root.alpha = 0f; root.translationY = dp(12).toFloat()
        root.animate().alpha(1f).translationY(0f).setDuration(380).start()
    }

    private fun actionButton(value: String, color: Int, textColor: Int) = Button(this).apply {
        text = value; textSize = 14f; isAllCaps = false
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(textColor); background = rounded(color, dp(16).toFloat())
        stateListAnimator = null; elevation = dp(2).toFloat(); minHeight = dp(52)
    }
    private fun rounded(color: Int, radius: Float) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius
    }
    private fun matchWrap(bottom: Int = 0) = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = bottom }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
