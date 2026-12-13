package com.example.marketscanner

import android.app.Activity
import android.content.Intent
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    override fun onResume() {
        super.onResume()
        if (::root.isInitialized) render()
    }

    private lateinit var root: LinearLayout

    private fun render() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 42, 28, 28)
            setBackgroundColor(dark)
        }
        val title = TextView(this).apply {
            text = "MarketScanner"
            textSize = 28f
            setTextColor(green)
        }
        val subtitle = TextView(this).apply {
            text = "Плавающая панель для Android"
            textSize = 16f
            setTextColor(0xFFE7EBDD.toInt())
            setPadding(0, 10, 0, 28)
        }
        val status = TextView(this).apply {
            text = if (Settings.canDrawOverlays(this@MainActivity))
                "Разрешение наложения выдано"
            else "Нужно разрешить показ поверх других приложений"
            textSize = 14f
            setTextColor(0xFFB8C0B0.toInt())
            setPadding(0, 0, 0, 20)
        }
        val permission = Button(this).apply {
            text = "Разрешить наложение"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            }
        }
        val start = Button(this).apply {
            text = "Запустить плавающее окно"
            isEnabled = Settings.canDrawOverlays(this@MainActivity)
            setOnClickListener {
                startService(Intent(this@MainActivity, OverlayService::class.java))
                finish()
            }
        }
        val note = TextView(this).apply {
            text = "Это первая версия интерфейса. Она создаёт небольшую панель поверх приложений. Распознавание рынка и покупки не выполняются."
            textSize = 13f
            setTextColor(0xFF9BA595.toInt())
            setPadding(0, 28, 0, 0)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(permission, matchWrap())
        root.addView(start, matchWrap())
        root.addView(note)
        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 12 }
}
