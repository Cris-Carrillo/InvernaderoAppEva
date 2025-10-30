package com.example.invernadero

import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class UserActivity : AppCompatActivity() {

    private lateinit var tvTemp: TextView
    private lateinit var tvHum: TextView
    private lateinit var tvConn: TextView
    private lateinit var tvAlerts: TextView
    private lateinit var historyList: LinearLayout

    private val updater = UiUpdater(this) {
        val t = DataRepo.currentTemp
        val h = DataRepo.currentHum

        val inT = t in DataRepo.tempMin..DataRepo.tempMax
        val inH = h in DataRepo.humMin..DataRepo.humMax

        tvTemp.text = String.format("Temp: %.1f °C • %s", t, if (inT) "Dentro de Rango" else "Fuera de Rango")
        tvHum.text = String.format("Humedad: %.0f %% • %s", h, if (inH) "Dentro de Rango" else "Fuera de Rango")
        tvConn.text = "Conexion: Arduino / Estado = [" + (if (DataRepo.btConnected) " Conectado " else " Desconectado ") + "]"

        // Alertas (muestra la última)
        val lastAlert = DataRepo.lastAlert
        tvAlerts.text = lastAlert ?: "Ninguna"

        // Historial (muestra las últimas 20)
        historyList.removeAllViews()
        DataRepo.history.takeLast(20).reversed().forEach { r ->
            val tv = TextView(this)
            tv.text = "${r.timestamp}  |  T=${"%.1f".format(r.temp)} °C  H=${"%.0f".format(r.hum)} %"
            tv.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            historyList.addView(tv)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)

        tvTemp = findViewById(R.id.tvUserTemp)
        tvHum = findViewById(R.id.tvUserHum)
        tvConn = findViewById(R.id.tvConn)
        tvAlerts = findViewById(R.id.tvAlerts)
        historyList = findViewById(R.id.historyList)
    }

    override fun onResume() {
        super.onResume()
        updater.start()
    }

    override fun onPause() {
        super.onPause()
        updater.stop()
    }
}
