package com.example.marketscanner

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private lateinit var bubbleParams: WindowManager.LayoutParams
    private lateinit var panelParams: WindowManager.LayoutParams
    private var expanded = false
    private var selectedTab = "Обзор"
    private val green = 0xFFB7F36B.toInt()
    private val dark = 0xF51B241B.toInt()
    private val white = 0xFFF0F4E9.toInt()
    private val muted = 0xFFADB8A5.toInt()

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createBubble()
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun params(width: Int, height: Int) = WindowManager.LayoutParams(
        width, height, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }

    private fun createBubble() {
        bubbleParams = params(dp(56), dp(56)).apply { x = dp(20); y = dp(220) }
        bubble = TextView(this).apply {
            text = "MS"; textSize = 16f
            typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
            gravity = Gravity.CENTER; setTextColor(0xFF101510.toInt())
            background = rounded(green, 28); elevation = dp(10).toFloat()
            setOnTouchListener(DragTouchListener())
            setOnClickListener { togglePanel() }
        }
        windowManager.addView(bubble, bubbleParams)
        bubble?.scaleX = .75f; bubble?.scaleY = .75f
        bubble?.animate()?.scaleX(1f)?.scaleY(1f)?.setDuration(240)?.start()
    }

    private fun createPanel() {
        panelParams = params(dp(304), WindowManager.LayoutParams.WRAP_CONTENT).apply {
            x = bubbleParams.x.coerceAtMost(resources.displayMetrics.widthPixels - dp(316)).coerceAtLeast(dp(8))
            y = (bubbleParams.y + dp(66)).coerceAtMost(resources.displayMetrics.heightPixels - dp(270))
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = rounded(dark, 24); elevation = dp(18).toFloat()
        }
        val heading = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        heading.addView(TextView(this).apply {
            text = "MarketScanner"; textSize = 21f
            typeface = Typeface.create("cursive", Typeface.BOLD_ITALIC); setTextColor(green)
        }, LinearLayout.LayoutParams(0, dp(32), 1f))
        heading.addView(TextView(this).apply {
            text = "● LIVE"; textSize = 9f; letterSpacing = .08f
            setTextColor(green); gravity = Gravity.CENTER_VERTICAL
        })
        container.addView(heading)

        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            setPadding(0, dp(13), 0, dp(13)); tag = "tabs"
        }
        listOf("Обзор", "Фильтр", "Настройки").forEachIndexed { index, tab ->
            val item = TextView(this).apply {
                text = tab; textSize = 11f; gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                setTextColor(if (tab == selectedTab) 0xFF101510.toInt() else muted)
                background = rounded(if (tab == selectedTab) green else 0xFF293329.toInt(), 13)
                setPadding(dp(7), dp(9), dp(7), dp(9))
                setOnClickListener { selectedTab = tab; refreshPanel() }
            }
            tabs.addView(item, LinearLayout.LayoutParams(0, dp(36), 1f).apply {
                if (index > 0) marginStart = dp(6)
            })
        }
        container.addView(tabs)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(13), dp(12), dp(13), dp(12))
            background = rounded(0xFF222D22.toInt(), 16); tag = "panel_content"
        }
        fillContent(content); container.addView(content)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, 0)
        }
        actions.addView(smallAction("Свернуть", 0xFF293329.toInt(), white).apply {
            setOnClickListener { togglePanel() }
        }, LinearLayout.LayoutParams(0, dp(40), 1f).apply { marginEnd = dp(6) })
        actions.addView(smallAction("Выключить", 0xFF422B28.toInt(), 0xFFFFB4A9.toInt()).apply {
            setOnClickListener { stopSelf() }
        }, LinearLayout.LayoutParams(0, dp(40), 1f).apply { marginStart = dp(6) })
        container.addView(actions)

        panel = container; windowManager.addView(container, panelParams); expanded = true
        container.alpha = 0f; container.scaleX = .94f; container.scaleY = .94f
        container.translationY = dp(8).toFloat()
        container.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f).setDuration(220).start()
    }

    private fun refreshPanel() {
        val old = panel ?: return
        val content = old.findViewWithTag<LinearLayout>("panel_content") ?: return
        content.animate().alpha(0f).translationY(dp(5).toFloat()).setDuration(90).withEndAction {
            content.removeAllViews(); fillContent(content)
            content.alpha = 0f; content.translationY = dp(-5).toFloat()
            content.animate().alpha(1f).translationY(0f).setDuration(160).start()
        }.start()
        val tabs = old.findViewWithTag<LinearLayout>("tabs") ?: return
        for (i in 0 until tabs.childCount) {
            val item = tabs.getChildAt(i) as TextView
            val active = item.text.toString() == selectedTab
            item.setTextColor(if (active) 0xFF101510.toInt() else muted)
            item.background = rounded(if (active) green else 0xFF293329.toInt(), 13)
        }
    }

    private fun fillContent(content: LinearLayout) {
        when (selectedTab) {
            "Фильтр" -> {
                content.addView(label("ЦЕНОВОЙ ФИЛЬТР", green, 10f))
                content.addView(label("Порог цены: 0.03 G", white, 15f).apply { setPadding(0, dp(7), 0, dp(5)) })
                content.addView(label("Настройка сохранена локально. Данные рынка пока не подключены.", muted, 11f))
            }
            "Настройки" -> {
                content.addView(label("ПАРАМЕТРЫ ПАНЕЛИ", green, 10f))
                content.addView(label("Перетаскивай панель за значок MS.", white, 13f).apply { setPadding(0, dp(7), 0, 0) })
                content.addView(label("Уведомления появятся после подключения разрешённого источника данных.", muted, 11f).apply { setPadding(0, dp(5), 0, 0) })
            }
            else -> {
                content.addView(label("СЕЙЧАС", green, 10f))
                content.addView(label("Плавающая панель активна", white, 14f).apply { setPadding(0, dp(7), 0, dp(4)) })
                content.addView(label("Сканирование рынка пока не подключено", muted, 11f))
            }
        }
    }

    private fun label(value: String, color: Int, size: Float) = TextView(this).apply {
        text = value; setTextColor(color); textSize = size
    }
    private fun smallAction(value: String, color: Int, textColor: Int) = TextView(this).apply {
        text = value; gravity = Gravity.CENTER; textSize = 12f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(textColor); background = rounded(color, 13)
    }

    private fun togglePanel() {
        if (expanded) {
            val old = panel ?: return
            expanded = false
            old.animate().alpha(0f).scaleX(.95f).scaleY(.95f).translationY(dp(7).toFloat())
                .setDuration(150).withEndAction {
                    try { windowManager.removeView(old) } catch (_: Exception) { }
                    if (panel === old) panel = null
                }.start()
        } else createPanel()
    }

    private inner class DragTouchListener : View.OnTouchListener {
        private var startX = 0
        private var startY = 0
        private var touchX = 0f
        private var touchY = 0f
        private var moved = false
        override fun onTouch(view: View, event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = bubbleParams.x; startY = bubbleParams.y
                    touchX = event.rawX; touchY = event.rawY; moved = false
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) + abs(dy) > dp(5)) moved = true
                    bubbleParams.x = (startX + dx).coerceIn(0, resources.displayMetrics.widthPixels - dp(56))
                    bubbleParams.y = (startY + dy).coerceIn(0, resources.displayMetrics.heightPixels - dp(56))
                    windowManager.updateViewLayout(bubble, bubbleParams)
                    if (expanded && panel != null) {
                        panelParams.x = bubbleParams.x.coerceAtMost(resources.displayMetrics.widthPixels - dp(312)).coerceAtLeast(dp(8))
                        panelParams.y = (bubbleParams.y + dp(66)).coerceAtMost(resources.displayMetrics.heightPixels - dp(260))
                        windowManager.updateViewLayout(panel, panelParams)
                    }
                    return true
                }
                MotionEvent.ACTION_UP -> { if (!moved) view.performClick(); return true }
            }
            return false
        }
    }

    override fun onDestroy() {
        panel?.let { try { windowManager.removeView(it) } catch (_: Exception) { } }
        bubble?.let { try { windowManager.removeView(it) } catch (_: Exception) { } }
        panel = null; bubble = null; super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
