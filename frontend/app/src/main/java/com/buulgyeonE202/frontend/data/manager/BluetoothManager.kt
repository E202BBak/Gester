package com.buulgyeonE202.frontend.data.manager

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BluetoothManager @Inject constructor() {

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null

    // ★ 실시간 연결 상태 방송국
    private val _connectionState = MutableStateFlow(false)
    val connectionState = _connectionState.asStateFlow()

    private val TARGET_DEVICE_NAME = "e202-desktop" // 라즈베리파이 호스트네임

    val isConnected: Boolean
        get() = socket?.isConnected == true

    @SuppressLint("MissingPermission")
    suspend fun connectToPi(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) return@withContext false

                val device = bluetoothAdapter.bondedDevices.find {
                    it.name?.equals(TARGET_DEVICE_NAME, ignoreCase = true) == true
                }
                if (device == null) return@withContext false

                Log.d("BluetoothManager", "채널 1번 강제 연결 시도")
                // ★ 리플렉션으로 채널 1번 강제 연결 (필수)
                val method = device.javaClass.getMethod("createInsecureRfcommSocket", Int::class.javaPrimitiveType)
                socket = method.invoke(device, 1) as BluetoothSocket

                socket?.connect()
                outputStream = socket?.outputStream

                _connectionState.value = true // 🟢 연결 성공
                Log.d("BluetoothManager", "연결 성공!")
                true
            } catch (e: Exception) {
                Log.e("BluetoothManager", "연결 실패: ${e.message}")
                disconnect()
                false
            }
        }
    }

    suspend fun sendCoordinates(x: Float, y: Float) {
        withContext(Dispatchers.IO) {
            try {
                if (outputStream == null || socket?.isConnected == false) return@withContext
                val jsonString = "{\"x\":$x,\"y\":$y}\n"
                outputStream?.write(jsonString.toByteArray())
                outputStream?.flush()
            } catch (e: IOException) {
                disconnect()
            }
        }
    }

    fun disconnect() {
        try {
            outputStream?.close()
            socket?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        socket = null
        outputStream = null
        _connectionState.value = false // 🔴 연결 끊김
    }
}