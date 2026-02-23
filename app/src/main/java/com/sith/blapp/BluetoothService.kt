package com.sith.blapp

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import kotlin.concurrent.thread

class BluetoothService {

    private var socket: BluetoothSocket? = null
    private var input: InputStream? = null
    private var output: OutputStream? = null

    private val SERIAL_UUID: UUID =
        UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    fun connect(
        device: BluetoothDevice,
        onConnected: () -> Unit,
        onError: (String) -> Unit,
        onReceived: (String) -> Unit
    ) {

        thread {

            try {

                val adapter = BluetoothAdapter.getDefaultAdapter()
                adapter?.cancelDiscovery()

                socket = device.createRfcommSocketToServiceRecord(SERIAL_UUID)
                socket?.connect()

                input = socket?.inputStream
                output = socket?.outputStream

                onConnected()

                val buffer = ByteArray(1024)

                while (true) {
                    val bytes = input?.read(buffer) ?: -1
                    if (bytes > 0) {
                        val message = String(buffer, 0, bytes)
                        onReceived(message)
                    }
                }

            } catch (e: Exception) {
                onError(e.message ?: "Connection Failed")
            }
        }
    }


    fun disconnect(onDisconnected: () -> Unit) {
        try {
            socket?.close()
            socket = null
            input = null
            output = null
            onDisconnected()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    fun send(message: String) {
        try {
            output?.write(message.toByteArray())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}