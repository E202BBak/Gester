package com.buulgyeonE202.frontend.data.manager

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HidControlManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val TAG = "HidControlManager"
    private var bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var hidDevice: BluetoothHidDevice? = null

    // PC 연결 여부 확인
    var connectedDevice: BluetoothDevice? = null
        private set

    // 키보드(HID) 설정값 (표준 프로토콜)
    private val hidDescriptor = byteArrayOf(
        0x05, 0x01, 0x09, 0x06, 0xA1.toByte(), 0x01, 0x05, 0x07, 0x19, 0xE0.toByte(),
        0x29, 0xE7.toByte(), 0x15, 0x00, 0x25, 0x01, 0x75, 0x01, 0x95.toByte(), 0x08,
        0x81.toByte(), 0x02, 0x95.toByte(), 0x01, 0x75, 0x08, 0x81.toByte(), 0x01,
        0x95.toByte(), 0x05, 0x75, 0x01, 0x05, 0x08, 0x19, 0x01, 0x29, 0x05,
        0x91.toByte(), 0x02, 0x95.toByte(), 0x01, 0x75, 0x03, 0x91.toByte(), 0x01,
        0x95.toByte(), 0x06, 0x75, 0x08, 0x15, 0x00, 0x25, 0x65, 0x05, 0x07,
        0x19, 0x00, 0x29, 0x65, 0x81.toByte(), 0x00, 0xC0.toByte()
    )

    private val sdpSettings = BluetoothHidDeviceAppSdpSettings(
        "Gimbal Keyboard", "Android HID", "Samsung",
        BluetoothHidDevice.SUBCLASS1_COMBO, hidDescriptor
    )

    // 초기화: 앱 켜질 때 호출
    fun initialize() {
        if (bluetoothAdapter == null) return
        bluetoothAdapter?.getProfileProxy(context, object : BluetoothProfile.ServiceListener {
            @SuppressLint("MissingPermission")
            override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
                if (profile == BluetoothProfile.HID_DEVICE) {
                    hidDevice = proxy as BluetoothHidDevice
                    hidDevice?.registerApp(sdpSettings, null, null, Executors.newCachedThreadPool(), object : BluetoothHidDevice.Callback() {
                        override fun onConnectionStateChanged(device: BluetoothDevice?, state: Int) {
                            if (state == BluetoothProfile.STATE_CONNECTED) {
                                connectedDevice = device
                                Log.d(TAG, "PC 연결됨: ${device?.name}")
                            } else {
                                connectedDevice = null
                                Log.d(TAG, "PC 연결 해제됨")
                            }
                        }
                    })
                }
            }
            override fun onServiceDisconnected(profile: Int) {}
        }, BluetoothProfile.HID_DEVICE)
    }

    // 키 전송 함수
    @SuppressLint("MissingPermission")
    fun sendKey(keyCode: Byte, modifier: Byte = 0) {
        val device = connectedDevice ?: return

        // [1] 누름 신호 (Modifier + KeyCode)
        // 배열의 첫 번째 칸(index 0)이 Modifier(Ctrl/Alt 등) 자리입니다.
        hidDevice?.sendReport(device, 0, byteArrayOf(modifier, 0, keyCode, 0, 0, 0, 0, 0))

        // [2] 뗌 신호 (모두 0으로 초기화 -> Release)
        // 이걸 보내야 94번 이슈(Release 보장)가 해결됩니다.
        hidDevice?.sendReport(device, 0, byteArrayOf(0, 0, 0, 0, 0, 0, 0, 0))
    }
}