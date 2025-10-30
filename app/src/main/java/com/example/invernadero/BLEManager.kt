package com.example.invernadero

import android.bluetooth.*
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

class BLEManager(
    private val context: Context,
    private val onReading: (temp: Float?, hum: Float?) -> Unit
) {
    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
    private val bleScanner: BluetoothLeScanner? = bluetoothAdapter?.bluetoothLeScanner
    private var gatt: BluetoothGatt? = null

    private val handler = Handler(Looper.getMainLooper())

    fun startScan(deviceNameFilter: String = "R4WiFi_DHT11") {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            Toast.makeText(context, "Bluetooth no habilitado", Toast.LENGTH_SHORT).show()
            return
        }
        if (bleScanner == null) {
            Toast.makeText(context, "BLE no disponible en este dispositivo", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(context, "Buscando dispositivos BLE…", Toast.LENGTH_SHORT).show()
        bleScanner.startScan(scanCallback)
        handler.postDelayed({ bleScanner.stopScan(scanCallback) }, 10_000)
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            val device = result?.device ?: return
            val name = device.name ?: "(sin nombre)"
            Log.d("BLE", "Encontrado: $name - ${device.address}")

            if (name == "R4WiFi_DHT11" || name.startsWith("R4WiFi")) {
                bleScanner?.stopScan(this)
                Toast.makeText(context, "Conectando a $name…", Toast.LENGTH_SHORT).show()
                gatt = device.connectGatt(context, false, gattCallback)
            }
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    Log.i("BLE", "Conectado a ${gatt.device.name}")
                    DataRepo.setConnected(true)
                    gatt.discoverServices()
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    Log.w("BLE", "Desconectado de ${gatt.device.name}")
                    DataRepo.setConnected(false)
                    Toast.makeText(context, "Dispositivo desconectado", Toast.LENGTH_SHORT).show()
                }
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            val tempUuid = UUID.fromString("00002A6E-0000-1000-8000-00805F9B34FB")
            val humUuid  = UUID.fromString("00002A6F-0000-1000-8000-00805F9B34FB")

            val allChars = gatt.services.flatMap { it.characteristics }
            val tempCh = allChars.firstOrNull { it.uuid == tempUuid }
            val humCh  = allChars.firstOrNull { it.uuid == humUuid  }

            tempCh?.let { enableNotifications(gatt, it); gatt.readCharacteristic(it) }
            humCh ?.let { enableNotifications(gatt, it); gatt.readCharacteristic(it) }
        }

        override fun onCharacteristicRead(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            processCharacteristic(characteristic)
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            processCharacteristic(characteristic)
        }

        private fun enableNotifications(gatt: BluetoothGatt, ch: BluetoothGattCharacteristic) {
            gatt.setCharacteristicNotification(ch, true)
            val cccd = ch.getDescriptor(UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"))
            if (cccd != null) {
                cccd.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                gatt.writeDescriptor(cccd)
            } else {
                Log.w("BLE", "CCCD no encontrado para ${ch.uuid}")
            }
        }

        private fun processCharacteristic(characteristic: BluetoothGattCharacteristic) {
            val uuid = characteristic.uuid.toString().lowercase()
            val data = characteristic.value ?: return

            fun bytesToFloatLE(d: ByteArray): Float? =
                if (d.size >= 4) ByteBuffer.wrap(d.copyOfRange(0, 4))
                    .order(ByteOrder.LITTLE_ENDIAN).float else null

            when {
                uuid.contains("2a6e") -> onReading(bytesToFloatLE(data), null)
                uuid.contains("2a6f") -> onReading(null, bytesToFloatLE(data))
            }
        }
    }
}
