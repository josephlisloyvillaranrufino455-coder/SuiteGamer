package com.gamer.suite

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class OverlayGamerService : Service() {

    private lateinit var windowManager: WindowManager
    private val listaBolitas = mutableListOf<BolitaFlotante>()
    private lateinit var panelControl: LinearLayout
    private var modoJuegoActivo = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        for (i in 1..10) {
            val bolita = BolitaFlotante(
                context = this,
                windowManager = windowManager,
                numero = i,
                posXInicial = 80 + (i * 55),
                posYInicial = 250
            )
            listaBolitas.add(bolita)
        }

        crearPanelControl()
    }

    private fun crearPanelControl() {
        panelControl = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#BB000000"))
            setPadding(16, 8, 16, 8)
            gravity = Gravity.CENTER_VERTICAL
        }

        val textoTamano = TextView(this).apply {
            text = "Tam: "
            setTextColor(Color.WHITE)
            textSize = 12f
        }

        val seekBar = SeekBar(this).apply {
            max = 150
            progress = 50
            layoutParams = LinearLayout.LayoutParams(220, LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    val nuevoTamano = 40 + progress
                    listaBolitas.forEach { it.cambiarTamano(nuevoTamano) }
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        val btnModo = Button(this).apply {
            text = "EDITAR (10s)"
            textSize = 11f
            setBackgroundColor(Color.parseColor("#00796B"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                modoJuegoActivo = !modoJuegoActivo
                listaBolitas.forEach { it.setModoJuegoRapido(modoJuegoActivo) }
                if (modoJuegoActivo) {
                    text = "JUGANDO (0ms)"
                    setBackgroundColor(Color.parseColor("#D32F2F"))
                    textoTamano.visibility = View.GONE
                    seekBar.visibility = View.GONE
                } else {
                    text = "EDITAR (10s)"
                    setBackgroundColor(Color.parseColor("#00796B"))
                    textoTamano.visibility = View.VISIBLE
                    seekBar.visibility = View.VISIBLE
                }
            }
        }

        panelControl.addView(textoTamano)
        panelControl.addView(seekBar)
        panelControl.addView(btnModo)

        val paramsPanel = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 15
        }

        windowManager.addView(panelControl, paramsPanel)
    }

    override fun onDestroy() {
        super.onDestroy()
        listaBolitas.forEach { it.eliminar() }
        if (::panelControl.isInitialized) {
            windowManager.removeView(panelControl)
        }
    }
}
