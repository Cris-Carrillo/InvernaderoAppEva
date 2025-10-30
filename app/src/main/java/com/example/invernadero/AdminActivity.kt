package com.example.invernadero

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class AdminActivity : AppCompatActivity() {

    private lateinit var tvTemp: TextView
    private lateinit var tvHum: TextView
    private lateinit var etTmin: EditText
    private lateinit var etTmax: EditText
    private lateinit var etHmin: EditText
    private lateinit var etHmax: EditText
    private lateinit var tvBtState: TextView

    private lateinit var ble: BLEManager

    private val updater = UiUpdater(this) {
        tvTemp.text = String.format("%.1f °C", DataRepo.currentTemp)
        tvHum.text  = String.format("%.0f %%", DataRepo.currentHum)
        tvBtState.text = "Arduino / [${if (DataRepo.btConnected) "Conectado" else "Desconectado"}]"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        tvTemp = findViewById(R.id.tvTemp)
        tvHum = findViewById(R.id.tvHum)
        etTmin = findViewById(R.id.etTmin)
        etTmax = findViewById(R.id.etTmax)
        etHmin = findViewById(R.id.etHmin)
        etHmax = findViewById(R.id.etHmax)
        tvBtState = findViewById(R.id.tvBtState)

        etTmin.setText(DataRepo.tempMin.toString())
        etTmax.setText(DataRepo.tempMax.toString())
        etHmin.setText(DataRepo.humMin.toString())
        etHmax.setText(DataRepo.humMax.toString())

        ble = BLEManager(this) { t, h ->
            DataRepo.updateFromBle(t, h)
            DataRepo.setConnected(true)
        }

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener {
            val tmin = etTmin.text.toString().toFloatOrNull()
            val tmax = etTmax.text.toString().toFloatOrNull()
            val hmin = etHmin.text.toString().toFloatOrNull()
            val hmax = etHmax.text.toString().toFloatOrNull()

            if (tmin != null && tmax != null && hmin != null && hmax != null && tmin < tmax && hmin < hmax) {
                DataRepo.tempMin = tmin; DataRepo.tempMax = tmax
                DataRepo.humMin  = hmin; DataRepo.humMax  = hmax
                Toast.makeText(this, "Umbrales guardados", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Valores inválidos", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<MaterialButton>(R.id.btnConnect).setOnClickListener {
            if (BlePermissions.ensure(this)) ble.startScan()
        }
        findViewById<MaterialButton>(R.id.btnDisconnect).setOnClickListener {
            DataRepo.setConnected(false)
            Toast.makeText(this, "Arduino desconectado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() { super.onResume(); updater.start() }
    override fun onPause()  { super.onPause();  updater.stop()  }
}
