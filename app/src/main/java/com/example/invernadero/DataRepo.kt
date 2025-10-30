package com.example.invernadero

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

data class Reading(val timestamp: String, val temp: Float, val hum: Float)

object DataRepo {
    var tempMin: Float = 20f
    var tempMax: Float = 30f
    var humMin: Float = 40f
    var humMax: Float = 70f

    var currentTemp: Float = 0f
    var currentHum: Float = 0f
    var btConnected: Boolean = false

    val history = mutableListOf<Reading>()
    var lastAlert: String? = null

    fun setConnected(connected: Boolean) {
        btConnected = connected
    }

    fun updateFromBle(temp: Float?, hum: Float?) {
        if (temp != null) currentTemp = clamp(temp, -20f, 60f)
        if (hum  != null) currentHum  = clamp(hum, 0f, 100f)

        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        history += Reading(time, currentTemp, currentHum)

        lastAlert = when {
            currentTemp < tempMin -> "[$time] Alerta: Temperatura por debajo del mínimo (${fmt1(currentTemp)} °C < $tempMin °C)"
            currentTemp > tempMax -> "[$time] Alerta: Temperatura por encima del máximo (${fmt1(currentTemp)} °C > $tempMax °C)"
            currentHum  < humMin  -> "[$time] Alerta: Humedad por debajo del mínimo (${fmt0(currentHum)} % < $humMin %)"
            currentHum  > humMax  -> "[$time] Alerta: Humedad por encima del máximo (${fmt0(currentHum)} % > $humMax %)"
            else -> lastAlert
        }
    }

    private fun clamp(v: Float, lo: Float, hi: Float) = max(lo, min(hi, v))
    private fun fmt1(v: Float) = String.format(Locale.getDefault(), "%.1f", v)
    private fun fmt0(v: Float) = String.format(Locale.getDefault(), "%.0f", v)
}
