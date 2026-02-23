package com.sith.blapp

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {

    private lateinit var bluetoothService: BluetoothService
    private lateinit var tvTerminal: TextView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: Button
    private lateinit var btnConnect: Button

    private lateinit var btnDisconnect: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTerminal = findViewById(R.id.tvTerminal)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
        btnConnect = findViewById(R.id.btnConnect)

        bluetoothService = BluetoothService()

        requestBluetoothPermissions()

        btnConnect.setOnClickListener {
            showDeviceList()
        }

        btnDisconnect = findViewById(R.id.btnDisconnect)

        btnDisconnect.setOnClickListener {

            bluetoothService.disconnect {

                runOnUiThread {
                    tvTerminal.append("Disconnected Successfully\n")
                }
            }
        }

        btnSend.setOnClickListener {
            val msg = etMessage.text.toString() + "\n"
            bluetoothService.send(msg)
            etMessage.text.clear()
        }
    }

    private fun showDeviceList() {

        val adapter = BluetoothAdapter.getDefaultAdapter()

        if (adapter == null || !adapter.isEnabled) {
            tvTerminal.append("Bluetooth OFF\n")
            return
        }

        val devices = adapter.bondedDevices.toList()

        if (devices.isEmpty()) {
            tvTerminal.append("No paired devices found\n")
            return
        }

        val names = devices.map { it.name + "\n" + it.address }

        AlertDialog.Builder(this)
            .setTitle("Select Device")
            .setItems(names.toTypedArray()) { _, which ->
                connectToDevice(devices[which])
            }
            .show()
    }

    private fun connectToDevice(device: BluetoothDevice) {

        tvTerminal.append("Connecting to ${device.name}...\n")

        bluetoothService.connect(
            device,
            onConnected = {
                runOnUiThread {
                    tvTerminal.append("Connected to ${device.name}\n")
                }
            },
            onError = {
                runOnUiThread {
                    tvTerminal.append("Error: $it\n")
                }
            },
            onReceived = {
                runOnUiThread {
                    tvTerminal.append(it)
                }
            }
        )
    }

    private fun requestBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val permissions = arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
            ActivityCompat.requestPermissions(this, permissions, 1)
        }
    }
}