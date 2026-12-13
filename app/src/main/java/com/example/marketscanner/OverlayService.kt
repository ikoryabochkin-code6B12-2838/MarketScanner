package com.example.marketscanner

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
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

    private val green = 0xFFB7F36B.toInt()
    private val dark = 0xF01B241B.toInt()
    private val white = 0xFFF0F4E9.toInt()

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createBubble()
    }

    private fun params(width: Int, height: Int) = WindowManager.LayoutParams(
        width, height,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START }

    private fun createBubble() {
        bubbleParams = params(54, 54).apply { x = 24; y = 220 }
        bubble = TextView(this).apply {
            text = "MS"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(0xFF101510.toInt())
            setBackgroundColor(green)
            elevation = 12f
            setOnTouchListener(DragTouchListener())
            setOnClickListener { togglePanel() }
        }
        windowManager.addView(bubble, bubbleParams)
    }

    private fun createPanel() {
        panelParams = params(230, WindowManager.LayoutParams.WRAP_CONTENT).apply {
            x = bubbleParams.x
            y = bubbleParams.y + 64
        }
        panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 16)
            setBackgroundColor(dark)
            elevation = 16f
        }
        panel!!.addView(label("MARKET SCANNER", green, 17f))
        panel!!.addView(label("Плавающая панель активна", white, 13f))
        panel!!.addView(label("Порог цены: 0.03 G", green, 14f))
        panel!!.addView(label("Сканирование пока не подключено", 0xFFB8C0B0.toInt(), 12f))
        val close = label("Свернуть", white, 14f).apply {
            setPadding(0, 18, 0, 4)
            setOnClickListener { togglePanel() }
        }
        val stop = label("Выключить окно", 0xFFFFB4A9.toInt(), 14f).apply {
            setPadding(0, 8, 0, 2)
            setOnClickListener { stopSelf() }
        }
        panel!!.addView(close)
        panel!!.addView(stop)
        windowManager.addView(panel, panelParams)
    }

    private fun label(value: String, color: Int, size: Float) = TextView(this).apply {
        text = value
        setTextColor(color)
        textSize = size
    }

    private fun togglePanel() {
        if (expanded) {
            panel?.let { windowManager.removeView(it) }
            panel = null
            expanded = false
        } else {
            createPanel()
            expanded = true
        }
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
                    startX = bubbleParams.x
                    startY = bubbleParams.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) + abs(dy) > 8) moved = true
                    bubbleParams.x = startX + dx
                    bubbleParams.y = startY + dy
                    windowManager.updateViewLayout(bubble, bubbleParams)
                    if (expanded && panel != null) {
                        panelParams.x = bubbleParams.x
                        panelParams.y = bubbleParams.y + 64
                        windowManager.updateViewLayout(panel, panelParams)
                    }
                    return true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) view.performClick()
                    return true
                }
            }
            return false
        }
    }

    override fun onDestroy() {
        panel?.let { windowManager.removeView(it) }
        bubble?.let { windowManager.removeView(it) }
        panel = null
        bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
