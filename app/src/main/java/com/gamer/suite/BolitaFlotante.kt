package com.gamer.suite

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView

class BolitaFlotante(
    private val context: Context,
    private val windowManager: WindowManager,
    val numero: Int,
    posXInicial: Int,
    posYInicial: Int
) {
    val view: TextView
    val params: WindowManager.LayoutParams
    private var modoMover = false
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f

    private val handler = Handler(Looper.getMainLooper())
    private val desbloquearRunnable = Runnable {
        modoMover = true
        actualizarColor(Color.parseColor("#8800FF00"))
    }

    init {
        view = TextView(context).apply {
            text = numero.toString()
            setTextColor(Color.WHITE)
            textSize = 12f
            gravity = Gravity.CENTER
            background = crearCirculo(Color.parseColor("#6600E5FF"))
        }

        params = WindowManager.LayoutParams(
            90, 90,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = posXInicial
            y = posYInicial
        }

        configurarToque()
        windowManager.addView(view, params)
    }

    private fun crearCirculo(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
            setStroke(3, Color.WHITE)
        }
    }

    private fun actualizarColor(color: Int) {
        view.background = crearCirculo(color)
    }

    fun cambiarTamano(nuevoTamanoPx: Int) {
        params.width = nuevoTamanoPx
        params.height = nuevoTamanoPx
        windowManager.updateViewLayout(view, params)
    }

    fun setModoJuegoRapido(jugando: Boolean) {
        if (jugando) {
            params.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
            actualizarColor(Color.parseColor("#3300E5FF"))
        } else {
            params.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
            actualizarColor(Color.parseColor("#6600E5FF"))
        }
        windowManager.updateViewLayout(view, params)
    }

    private fun configurarToque() {
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    handler.postDelayed(desbloquearRunnable, 10000L)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - initialTouchX
                    val dy = event.rawY - initialTouchY

                    if (!modoMover) {
                        if (Math.abs(dx) > 15 || Math.abs(dy) > 15) {
                            handler.removeCallbacks(desbloquearRunnable)
                        }
                    } else {
                        params.x = initialX + dx.toInt()
                        params.y = initialY + dy.toInt()
                        windowManager.updateViewLayout(view, params)
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    handler.removeCallbacks(desbloquearRunnable)
                    if (modoMover) {
                        modoMover = false
                        actualizarColor(Color.parseColor("#6600E5FF"))
                    }
                    true
                }
                else -> false
            }
        }
    }

    fun eliminar() {
        handler.removeCallbacks(desbloquearRunnable)
        windowManager.removeView(view)
    }
}
