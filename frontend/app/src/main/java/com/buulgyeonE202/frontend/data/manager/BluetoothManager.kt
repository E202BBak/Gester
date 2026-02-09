package com.buulgyeonE202.frontend.data.manager

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BluetoothManager @Inject constructor(
    @ApplicationContext private val context: Context // 🟢 [추가] 시스템 알림(Broadcast)을 받기 위해 필요
) {

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null

    // ★ 실시간 연결 상태 방송국
    private val _connectionState = MutableStateFlow(false)
    val connectionState = _connectionState.asStateFlow()

    private val TARGET_DEVICE_NAME = "e202-desktop" // 라즈베리파이 호스트네임
    // 🟢 [추가] 기기의 주소(MAC Address)를 저장할 변수 (이게 있어야 끊길 때도 알아봄)
    private var targetDeviceAddress: String? = null

    // 🟢 [추가] 자동 연결 작업을 수행할 코루틴 스코프
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    val isConnected: Boolean
        get() = socket?.isConnected == true

    // 🟢 [추가] 클래스가 생성될 때 "귀(리스너)"를 엽니다.
    init {
        registerBluetoothReceiver()
    }

    @SuppressLint("MissingPermission")
    suspend fun connectToPi(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) return@withContext false

                // 1. 주소를 모르면 페어링 목록에서 이름으로 찾아서 주소 저장
                if (targetDeviceAddress == null) {
                    val foundDevice = bluetoothAdapter.bondedDevices.find {
                        it.name?.equals(TARGET_DEVICE_NAME, ignoreCase = true) == true
                    }
                    targetDeviceAddress = foundDevice?.address
                }

                // 2. 기기 객체 가져오기 (주소가 있으면 주소로, 없으면 실패)
                if (targetDeviceAddress == null) return@withContext false
                val device = bluetoothAdapter.getRemoteDevice(targetDeviceAddress)

                Log.d("BluetoothManager", "연결 시도: ${device.name} (${device.address})")

                // 3. 리플렉션 연결 (기존 로직 유지)
                val method = device.javaClass.getMethod("createInsecureRfcommSocket", Int::class.javaPrimitiveType)
                socket = method.invoke(device, 1) as BluetoothSocket

                socket?.connect()
                outputStream = socket?.outputStream

                _connectionState.value = true
                Log.d("BluetoothManager", "연결 성공!")
                true
            } catch (e: Exception) {
                Log.e("BluetoothManager", "연결 실패: ${e.message}")
                disconnect()
                false
            }
        }
    }

    suspend fun sendCoordinates(jsonString: String) {
        withContext(Dispatchers.IO) {
            try {
                if (outputStream == null || socket?.isConnected == false) return@withContext
                val messageToSend = "$jsonString\n"
                outputStream?.write(messageToSend.toByteArray())
                outputStream?.flush()
            } catch (e: IOException) {
                Log.e("BluetoothManager", "전송 중 오류 발생: ${e.message}")
                disconnect()
            }
        }
    }

    // [백수연] RemoteControlViewModel, UniversalControlViewModel에서 사용
    suspend fun sendCoordinates_fix(x: Float, y: Float) {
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

    // 26.01.26 백수연(AI) 제스처 액션 전송 기능 추가
    suspend fun sendAction(action: String) {
        withContext(Dispatchers.IO) {
            try {
                // 연결 상태 확인: 스트림이 없거나 소켓이 끊겼으면 중단
                if (outputStream == null || socket?.isConnected == false) return@withContext

                // 메시지 끝에 줄바꿈(\n)을 추가하여 수신측(라즈베리파이 등)에서 데이터의 끝을 알 수 있게 함
                val message = "$action\n"
                outputStream?.write(message.toByteArray())
                outputStream?.flush() // 버퍼 비우기

                Log.d("BluetoothManager", "액션 전송 성공: $action")
            } catch (e: IOException) {
                Log.e("BluetoothManager", "액션 전송 실패: ${e.message}")
                disconnect() // 통신 에러 발생 시 안전하게 연결 해제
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

    private fun registerBluetoothReceiver() {
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED) // 블루투스 껐을 때 대비
        }

        val receiver = object : BroadcastReceiver() {
            @SuppressLint("MissingPermission")
            override fun onReceive(context: Context?, intent: Intent?) {
                val action = intent?.action

                // 1. 블루투스 자체를 껐을 때 처리
                if (action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                    if (intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, -1) == BluetoothAdapter.STATE_OFF) {
                        disconnect()
                    }
                    return
                }

                val device = intent?.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE) ?: return

                // 🟢 [핵심 수정] 이름이 null이어도 주소(Address)가 같으면 우리 짐벌임!
                val isTarget = (targetDeviceAddress != null && device.address == targetDeviceAddress) ||
                        (device.name?.equals(TARGET_DEVICE_NAME, ignoreCase = true) == true)

                if (isTarget) {
                    // 주소가 확보 안 됐다면 지금 저장
                    if (targetDeviceAddress == null) targetDeviceAddress = device.address

                    when (action) {
                        BluetoothDevice.ACTION_ACL_CONNECTED -> {
                            Log.d("BluetoothManager", "자동 연결 감지됨")
                            scope.launch { connectToPi() }
                        }
                        BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                            Log.d("BluetoothManager", "연결 끊김 감지됨")
                            disconnect() // 즉시 UI 업데이트
                        }
                    }
                }
            }
        }
        context.registerReceiver(receiver, filter)
    }
}