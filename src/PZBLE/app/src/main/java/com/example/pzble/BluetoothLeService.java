package com.example.pzble;

import android.annotation.SuppressLint;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import java.util.List;

public class BluetoothLeService extends Service {
    public static final String TAG = "BluetoothLeService";

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        deviceAddress = intent.getStringExtra("deviceAddress");
        return binder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        close();
        return super.onUnbind(intent);
    }

    class LocalBinder extends Binder {
        public BluetoothLeService getService() {
            return BluetoothLeService.this;
        }
    }

    private Binder binder = new LocalBinder();

    private BluetoothAdapter btAdapter;
    private BluetoothManager btManager;
    private BluetoothGatt btGatt;
    private String deviceAddress;

    public static final String ACTION_GATT =
            "com.example.bluetooth.le.ACTION_GATT";
    public static final String ACTION_GATT_CONNECTED =
            "com.example.bluetooth.le.ACTION_GATT_CONNECTED";
    public static final String ACTION_GATT_DISCONNECTED =
            "com.example.bluetooth.le.ACTION_GATT_DISCONNECTED";
    public static final String ACTION_GATT_SERVICES_DISCOVERED =
            "com.example.bluetooth.le.ACTION_GATT_SERVICES_DISCOVERED";
    public static final String ACTION_DATA_AVAILABLE =
            "com.example.bluetooth.le.ACTION_DATA_AVAILABLE";
    public static final String EXTRA_DATA =
            "com.example.bluetooth.le.EXTRA_DATA";

    private final BluetoothGattCallback mGattCallback = new BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            String intentAction;
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                intentAction = ACTION_GATT_CONNECTED;
                broadcastUpdate(intentAction);
                Log.i(TAG, "Connected.");
                Log.i(TAG, "Attempting to start service discovery:" +
                        btGatt.discoverServices());

            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                intentAction = ACTION_GATT_DISCONNECTED;
                Log.i(TAG, "Disconnected.");
                broadcastUpdate(intentAction);
            }
            else if (newState == BluetoothProfile.GATT) {
                intentAction = ACTION_GATT;
                broadcastUpdate(intentAction);
                Log.i(TAG, "Connected to GATT server.");
                Log.i(TAG, "Attempting to start service discovery:" +
                        btGatt.discoverServices());
            }
            else {
                Log.e(TAG, "Encountered an unknown problem --- status: " + status +
                        "|newState: " + newState);
            }
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                broadcastUpdate(ACTION_GATT_SERVICES_DISCOVERED);
            } else {
                Log.w(TAG, "onServicesDiscovered received: " + status);
            }
        }
    };

    private void broadcastUpdate(final String action) {
        final Intent intent = new Intent(action);
        sendBroadcast(intent);
    }

    public boolean initialize() {
        if (btManager == null) {
            btManager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
            if (btManager == null) {
                Log.e(TAG, "Unable to initialize BluetoothManager.");
                return false;
            }
        }

        btAdapter = btManager.getAdapter();
        if (btAdapter == null) {
            Log.e(TAG, "Unable to obtain a BluetoothAdapter.");
            return false;
        }

        return true;
    }

    @SuppressLint("MissingPermission")
    public boolean connect(final String address) {
        if (btAdapter == null || address == null) {
            Log.w(TAG, "BluetoothAdapter not initialized or unspecified address.");
            return false;
        }

        if (deviceAddress != null && address.equals(deviceAddress)
                && btGatt != null) {
            Log.d(TAG, "Trying to use an existing btGatt for connection.");
            if (btGatt.connect()) {
                return true;
            } else {
                return false;
            }
        }

        final BluetoothDevice device = btAdapter.getRemoteDevice(address);
        if (device == null) {
            Log.w(TAG, "Device not found.  Unable to connect.");
            return false;
        }

        btGatt = device.connectGatt(this, false,
                mGattCallback, BluetoothDevice.TRANSPORT_LE);
        Log.d(TAG, "Trying to create a new connection.");
        deviceAddress = address;
        return true;
    }

    @SuppressLint("MissingPermission")
    public void disconnect() {
        if (btAdapter == null || btGatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
            return;
        }
        btGatt.disconnect();
    }

    @SuppressLint("MissingPermission")
    public void close() {
        if (btGatt == null) {
            return;
        }
        btGatt.close();
        btGatt = null;
    }

    public List<BluetoothGattService> getSupportedGattServices() {
        if (btGatt == null) return null;

        return btGatt.getServices();
    }
}
