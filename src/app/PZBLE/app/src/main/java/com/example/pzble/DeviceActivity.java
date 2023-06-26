package com.example.pzble;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.util.List;

public class DeviceActivity extends AppCompatActivity {
    private String TAG = "DeviceActivity";

    private BluetoothLeService btLeService;
    private String btName;
    private String btAddress;
    private boolean bound = false;
    private boolean connected;

    private BroadcastReceiver mGattUpdateReceiver;

    private static IntentFilter makeGattUpdateIntentFilter() {
        final IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(BluetoothLeService.ACTION_GATT);
        intentFilter.addAction(BluetoothLeService.ACTION_GATT_CONNECTED);
        intentFilter.addAction(BluetoothLeService.ACTION_GATT_DISCONNECTED);
        intentFilter.addAction(BluetoothLeService.ACTION_DATA_AVAILABLE);
        return intentFilter;
    }

    private final ServiceConnection btServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            BluetoothLeService.LocalBinder binder = (BluetoothLeService.LocalBinder) service;
            btLeService = binder.getService();
            btLeService.initialize();
            btLeService.connect(btAddress);
            bound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            btLeService = null;
            bound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        connected = false;

        setContentView(R.layout.activity_device);

        TextView tvDeviceName = findViewById(R.id.device_name);
        TextView tvDeviceId = findViewById(R.id.device_address);

        Button btnPomiarPojemnosc = findViewById(R.id.btn_measure_capacitance);
        Button btnPomiarEsr = findViewById(R.id.btn_measure_esr);
        TextView tvPojemnosc = findViewById(R.id.tv_capacitance);
        TextView tvEsr = findViewById(R.id.tv_esr);

        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            Bundle extras = intent.getExtras();

            btName = extras.getString("deviceName");
            btAddress = extras.getString("deviceAddress");

            tvDeviceName.setText(btName);
            tvDeviceId.setText(btAddress);

            Intent gattServiceIntent = new Intent(this, BluetoothLeService.class);
            gattServiceIntent.putExtra("deviceAddress", btAddress);
            bindService(gattServiceIntent, btServiceConnection, Context.BIND_AUTO_CREATE);
        }

        mGattUpdateReceiver = new BroadcastReceiver() {
            TextView tvStatus = findViewById(R.id.device_status);

            @Override
            public void onReceive(Context context, Intent intent) {
                final String action = intent.getAction();
                if (BluetoothLeService.ACTION_DATA_AVAILABLE.equals(action)) {
                    // get the data from intent extras
                    String data = intent.getStringExtra("data");
                }
                else if (BluetoothLeService.ACTION_GATT_DISCONNECTED.equals(action)) {
                    connected = false;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvStatus.setTextColor(0xFFFF0000);
                            tvStatus.setText("Disconnected");
                        }
                    });
                }
                else if (BluetoothLeService.ACTION_GATT_CONNECTED.equals(action)) {
                    connected = true;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvStatus.setTextColor(0xFF00FF00);
                            tvStatus.setText("Connected");
                        }
                    });
                }
                else if (BluetoothLeService.ACTION_GATT.equals(action)) {
                    connected = true;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvStatus.setTextColor(0xFF00FF00);
                            tvStatus.setText("GATT");
                        }
                    });
                }
            }
        };

        btnPomiarPojemnosc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (connected) {

                }
                // Start capacitance measurement
            }
        });

        btnPomiarEsr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (connected) {

                }
                // Start ESR measurement
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bound) {
            unbindService(btServiceConnection);
            bound = false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(mGattUpdateReceiver, makeGattUpdateIntentFilter());
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(mGattUpdateReceiver);
    }

}