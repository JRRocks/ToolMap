package fr.toolmap.lora

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothStatusCodes
import android.content.Context
import android.os.Build
import android.os.Handler
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.problem.Problems
import java.util.UUID

/**
 * The Bluetooth pipe to a MeshCore radio (`docs/specs/sans-reseau.md` § 4.2): the Nordic UART service, one frame of the
 * companion protocol per write and per notification, MTU 512 asked. Every event comes back on [handler]'s thread,
 * where the writes are made one at a time. The permission `BLUETOOTH_CONNECT` is checked by the caller.
 */
@SuppressLint("MissingPermission")
class BleUartLink(
    private val context: Context,
    private val address: String,
    private val handler: Handler,
    private val events: Events,
) {
    /** What the pipe tells, on the handler's thread. */
    interface Events {
        fun onOpen()

        fun onFrame(bytes: ByteArray)

        /** The pipe closed (or never opened); [why] for the log. */
        fun onClosed(why: String)
    }

    private var gatt: BluetoothGatt? = null
    private var rx: BluetoothGattCharacteristic? = null
    private val writes = ArrayDeque<ByteArray>()
    private var writing = false
    private var closed = false

    fun open() {
        val manager = context.getSystemService(BluetoothManager::class.java)
        val adapter = manager?.adapter
        if (adapter == null || !adapter.isEnabled) return finish("bluetooth.off")
        val device =
            try {
                adapter.getRemoteDevice(address)
            } catch (e: IllegalArgumentException) {
                Problems.expected("lora.ble.address", e)
                return finish("address")
            }
        EventLog.event("lora.ble.open")
        gatt =
            try {
                device.connectGatt(context, false, callback, BluetoothDevice.TRANSPORT_LE)
            } catch (e: SecurityException) {
                Problems.expected("lora.ble.connect", e)
                null
            }
        if (gatt == null) finish("connect")
    }

    /** Writes one frame; they go one after the other. */
    fun write(bytes: ByteArray) {
        if (closed) return
        writes.addLast(bytes)
        pump()
    }

    fun close() {
        if (closed) return
        closed = true
        writes.clear()
        try {
            gatt?.disconnect()
            gatt?.close()
        } catch (e: SecurityException) {
            Problems.expected("lora.ble.close", e)
        }
        gatt = null
    }

    private fun finish(why: String) {
        if (closed) return
        close()
        EventLog.event("lora.ble.closed", "why" to why)
        events.onClosed(why)
    }

    private fun pump() {
        val g = gatt ?: return
        val c = rx ?: return
        if (writing || closed) return
        val bytes = writes.removeFirstOrNull() ?: return
        writing = true
        val ok =
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    g.writeCharacteristic(c, bytes, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) ==
                        BluetoothStatusCodes.SUCCESS
                } else {
                    @Suppress("DEPRECATION")
                    c.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                    @Suppress("DEPRECATION")
                    c.value = bytes
                    @Suppress("DEPRECATION")
                    g.writeCharacteristic(c)
                }
            } catch (e: SecurityException) {
                Problems.expected("lora.ble.write", e)
                false
            }
        if (!ok) finish("write")
    }

    private fun onServices(g: BluetoothGatt) {
        val service = g.getService(SERVICE)
        val r = service?.getCharacteristic(RX)
        val t = service?.getCharacteristic(TX)
        val cccd = t?.getDescriptor(CCCD)
        if (r == null || t == null || cccd == null) return finish("no.uart")
        rx = r
        val ok =
            try {
                g.setCharacteristicNotification(t, true) &&
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        g.writeDescriptor(cccd, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE) ==
                            BluetoothStatusCodes.SUCCESS
                    } else {
                        @Suppress("DEPRECATION")
                        cccd.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                        @Suppress("DEPRECATION")
                        g.writeDescriptor(cccd)
                    }
            } catch (e: SecurityException) {
                Problems.expected("lora.ble.notify", e)
                false
            }
        if (!ok) finish("notify")
    }

    private val callback =
        object : BluetoothGattCallback() {
            override fun onConnectionStateChange(
                g: BluetoothGatt,
                status: Int,
                newState: Int,
            ) {
                handler.post {
                    if (closed) return@post
                    if (status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED) {
                        val asked =
                            try {
                                g.requestMtu(MTU)
                            } catch (e: SecurityException) {
                                Problems.expected("lora.ble.mtu", e)
                                false
                            }
                        if (!asked) finish("mtu")
                    } else if (newState == BluetoothProfile.STATE_DISCONNECTED ||
                        status != BluetoothGatt.GATT_SUCCESS
                    ) {
                        finish("state:$status")
                    }
                }
            }

            override fun onMtuChanged(
                g: BluetoothGatt,
                mtu: Int,
                status: Int,
            ) {
                handler.post {
                    if (closed) return@post
                    EventLog.event("lora.ble.mtu", "mtu" to mtu, "status" to status)
                    val asked =
                        try {
                            g.discoverServices()
                        } catch (e: SecurityException) {
                            Problems.expected("lora.ble.services", e)
                            false
                        }
                    if (!asked) finish("services")
                }
            }

            override fun onServicesDiscovered(
                g: BluetoothGatt,
                status: Int,
            ) {
                handler.post {
                    if (closed) return@post
                    if (status != BluetoothGatt.GATT_SUCCESS) finish("services:$status") else onServices(g)
                }
            }

            override fun onDescriptorWrite(
                g: BluetoothGatt,
                descriptor: BluetoothGattDescriptor,
                status: Int,
            ) {
                handler.post {
                    if (closed) return@post
                    if (status != BluetoothGatt.GATT_SUCCESS) return@post finish("notify:$status")
                    EventLog.event("lora.ble.ready")
                    events.onOpen()
                    pump()
                }
            }

            override fun onCharacteristicWrite(
                g: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                status: Int,
            ) {
                handler.post {
                    if (closed) return@post
                    writing = false
                    if (status != BluetoothGatt.GATT_SUCCESS) finish("write:$status") else pump()
                }
            }

            override fun onCharacteristicChanged(
                g: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                value: ByteArray,
            ) {
                if (characteristic.uuid != TX) return
                val copy = value.copyOf()
                handler.post { if (!closed) events.onFrame(copy) }
            }

            @Deprecated("Android 12 and earlier")
            override fun onCharacteristicChanged(
                g: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU || characteristic.uuid != TX) return
                @Suppress("DEPRECATION")
                val copy = characteristic.value?.copyOf() ?: return
                handler.post { if (!closed) events.onFrame(copy) }
            }
        }

    companion object {
        /** The Nordic UART service of the MeshCore companion radios. */
        val SERVICE: UUID = UUID.fromString("6e400001-b5a3-f393-e0a9-e50e24dcca9e")
        private val RX: UUID = UUID.fromString("6e400002-b5a3-f393-e0a9-e50e24dcca9e")
        private val TX: UUID = UUID.fromString("6e400003-b5a3-f393-e0a9-e50e24dcca9e")
        private val CCCD: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
        private const val MTU = 512
    }
}
