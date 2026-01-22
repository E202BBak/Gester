package com.buulgyeonE202.frontend.data.manager

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import android.util.Log
import kotlinx.coroutines.Dispatchers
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

    // 파이썬 코드와 동일한 UUID 필수!
    private val MY_UUID: UUID = UUID.fromString("94f39d29-7d6d-437d-973b-fba39e49d4ee")

    // 라즈베리파이의 블루투스 이름 (페어링된 이름)
    private val TARGET_DEVICE_NAME = "e202-desktop"

    // 연결 상태 확인
    val isConnected: Boolean
        get() = socket?.isConnected == true

    @SuppressLint("MissingPermission")
    suspend fun connectToPi(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
                    return@withContext false
                }

                val device = bluetoothAdapter.bondedDevices.find {
                    it.name?.equals(TARGET_DEVICE_NAME, ignoreCase = true) == true
                }
                if (device == null) return@withContext false

                // --- 여기부터 수정 (UUID 방식 대신 채널 1번 강제 호출) ---
                Log.d("BluetoothManager", "채널 1번으로 강제 소켓 생성을 시도합니다.")

                // Java Reflection을 사용하여 숨겨진 메서드 호출
                val method = device.javaClass.getMethod("createInsecureRfcommSocket", Int::class.javaPrimitiveType)
                socket = method.invoke(device, 1) as BluetoothSocket

                socket?.connect()
                outputStream = socket?.outputStream
                // --- 여기까지 수정 ---

                Log.d("BluetoothManager", "연결 성공!")
                true
            } catch (e: Exception) { // IOException을 Exception으로 넓혀서 Reflection 에러까지 잡음
                Log.e("BluetoothManager", "연결 실패: ${e.message}")
                disconnect()
                false
            }
        }
    }

    // sendCoordinates 함수 보강
    suspend fun sendCoordinates(x: Float, y: Float) {
        withContext(Dispatchers.IO) {
            try {
                if (outputStream == null || socket?.isConnected == false) return@withContext

                val jsonString = "{\"x\":$x,\"y\":$y}\n"
                outputStream?.write(jsonString.toByteArray())
                outputStream?.flush() // ✅ 즉시 전송 보장
            } catch (e: IOException) {
                Log.e("BluetoothManager", "연결 유실 감지: ${e.message}")
                // 연결 유실 시 UI에 알리거나 재연결 로직 트리거
                disconnect()
            }
        }
    }

    fun disconnect() {0
        try {
            outputStream?.close()
            socket?.close()
            socket = null
            outputStream = null
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}