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
    private var indiceSeleccionado = 0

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

        listaBolitas[indiceSeleccionado].resaltarSeleccionada(true)
        crearPanelControl()
    }

    private fun crearPanelControl() {
        panelControl = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#CC000000"))
            setPadding(10, 4, 10, 4)
            gravity = Gravity.CENTER_VERTICAL
        }

        val btnAnterior = Button(this).apply {
            text = "<"
            textSize = 11f
            layoutParams = LinearLayout.LayoutParams(70, 80)
        }

        val textoBolita = TextView(this).apply {
            text = " B1 "
            setTextColor(Color.YELLOW)
            textSize = 12f
        }

        val btnSiguiente = Button(this).apply {
            text = ">"
            textSize = 11f
            layoutParams = LinearLayout.LayoutParams(70, 80)
        }

        val seekBar = SeekBar(this).apply {
            max = 160
            progress = listaBolitas[0].tamanoActual - 40
            layoutParams = LinearLayout.LayoutParams(180, LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        val nuevoTamano = 40 + progress
                        listaBolitas[indiceSeleccionado].cambiarTamano(nuevoTamano)
                    }
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        val btnOcultar = Button(this).apply {
            text = "VER"
            textSize = 10f
            layoutParams = LinearLayout.LayoutParams(105, 80)
            setOnClickListener {
                val visible = listaBolitas[indiceSeleccionado].alternarVisibilidad()
                text = if (visible) "VER" else "OCULTA"
            }
        }

        fun actualizarSelector() {
            listaBolitas.forEachIndexed { index, bolita ->
                bolita.resaltarSeleccionada(index == indiceSeleccionado)
            }
            val actual = listaBolitas[indiceSeleccionado]
            textoBolita.text = " B${actual.numero} "
            seekBar.progress = actual.tamanoActual - 40
            btnOcultar.text = if (actual.estaVisible) "VER" else "OCULTA"
        }

        btnAnterior.setOnClickListener {
            indiceSeleccionado = if (indiceSeleccionado > 0) indiceSeleccionado - 1 else 9
            actualizarSelector()
        }

        btnSiguiente.setOnClickListener {
            indiceSeleccionado = if (indiceSeleccionado < 9) indiceSeleccionado + 1 else 0
            actualizarSelector()
        }

        val btnModo = Button(this).apply {
            text = "EDITAR"
            textSize = 10f
            setBackgroundColor(Color.parseColor("#00796B"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(130, 80)
        }

        btnModo.setOnClickListener {
            modoJuegoActivo = !modoJuegoActivo
            listaBolitas.forEach { it.setModoJuegoRapido(modoJuegoActivo) }
            if (modoJuegoActivo) {
                // Modo mini: pastilla diminuta semitransparente
                btnModo.text = "J"
                btnModo.setBackgroundColor(Color.parseColor("#66D32F2F"))
                btnModo.layoutParams = LinearLayout.LayoutParams(65, 55)
                panelControl.setBackgroundColor(Color.TRANSPARENT)
                panelControl.setPadding(0, 0, 0, 0)
                btnAnterior.visibility = View.GONE
                textoBolita.visibility = View.GONE
                btnSiguiente.visibility = View.GONE
                seekBar.visibility = View.GONE
                btnOcultar.visibility = View.GONE
            } else {
                // Modo edición completo
                btnModo.text = "EDITAR"
                btnModo.setBackgroundColor(Color.parseColor("#00796B"))
                btnModo.layoutParams = LinearLayout.LayoutParams(130, 80)
                panelControl.setBackgroundColor(Color.parseColor("#CC000000"))
                panelControl.setPadding(10, 4, 10, 4)
                btnAnterior.visibility = View.VISIBLE
                textoBolita.visibility = View.VISIBLE
                btnSiguiente.visibility = View.VISIBLE
                seekBar.visibility = View.VISIBLE
                btnOcultar.visibility = View.VISIBLE
                actualizarSelector()
            }
        }

        panelControl.addView(btnAnterior)
        panelControl.addView(textoBolita)
        panelControl.addView(btnSiguiente)
        panelControl.addView(seekBar)
        panelControl.addView(btnOcultar)
        panelControl.addView(btnModo)

        val paramsPanel = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 10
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
