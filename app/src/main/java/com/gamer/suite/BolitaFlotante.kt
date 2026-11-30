package com.gamer.suite

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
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
    private val prefs: SharedPreferences = context.getSharedPreferences("SuiteGamerPrefs", Context.MODE_PRIVATE)

    var tamanoActual: Int
    var estaVisible: Boolean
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
        tamanoActual = prefs.getInt("tam_$numero", 90)
        estaVisible = prefs.getBoolean("vis_$numero", true)
        val guardadaX = prefs.getInt("posX_$numero", posXInicial)
        val guardadaY = prefs.getInt("posY_$numero", posYInicial)

        view = TextView(context).apply {
            text = numero.toString()
            setTextColor(Color.WHITE)
            textSize = 12f
            gravity = Gravity.CENTER
            background = crearCirculo(Color.parseColor("#6600E5FF"))
            visibility = if (estaVisible) View.VISIBLE else View.GONE
        }

        params = WindowManager.LayoutParams(
            tamanoActual, tamanoActual,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = guardadaX
            y = guardadaY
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

    fun resaltarSeleccionada(seleccionada: Boolean) {
        if (seleccionada) {
            actualizarColor(Color.parseColor("#99FF9800"))
        } else {
            actualizarColor(Color.parseColor("#6600E5FF"))
        }
    }

    fun cambiarTamano(nuevoTamanoPx: Int) {
        tamanoActual = nuevoTamanoPx
        params.width = nuevoTamanoPx
        params.height = nuevoTamanoPx
        windowManager.updateViewLayout(view, params)
        prefs.edit().putInt("tam_$numero", nuevoTamanoPx).apply()
    }

    fun alternarVisibilidad(): Boolean {
        estaVisible = !estaVisible
        view.visibility = if (estaVisible) View.VISIBLE else View.GONE
        prefs.edit().putBoolean("vis_$numero", estaVisible).apply()
        return estaVisible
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
                    handler.postDelayed(desbloquearRunnable, 5000L)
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
                        prefs.edit()
                            .putInt("posX_$numero", params.x)
                            .putInt("posY_$numero", params.y)
                            .apply()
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
