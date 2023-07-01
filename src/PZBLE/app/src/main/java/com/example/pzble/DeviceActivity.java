package com.example.pzble;

import static com.example.pzble.Common.MEASURE_CAPACITANCE;
import static com.example.pzble.Common.MEASURE_ESR;
import static com.example.pzble.Common.WRITE_UUID;
import static com.example.pzble.Common.SERVICE_UUID;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.text.InputFilter;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.util.Arrays;

public class DeviceActivity extends AppCompatActivity {
    private AlertDialog progressDialog;

    private String TAG = "DeviceActivity";

    private BluetoothLeService btLeService;
    private String btName;
    private String btAddress;
    private boolean bound = false;
    private boolean connected;

    private BroadcastReceiver mGattUpdateReceiver;

    private StringBuilder receivedDataBuffer = new StringBuilder();

    private void showProgressDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(R.layout.progress_dialog);
        builder.setCancelable(false);
        progressDialog = builder.create();
        progressDialog.show();
    }

    private void dismissProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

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

    private boolean clickHandler(String data) {
        if (connected) {
            showProgressDialog();

            BluetoothGattService writeService = btLeService.getSupportedGattService(SERVICE_UUID);
            if (writeService != null) {
                BluetoothGattCharacteristic writeCharacteristic = writeService.getCharacteristic(WRITE_UUID);
                if (writeCharacteristic != null) {
                    EditText etSamples = findViewById(R.id.edit_text_samples);
                    data += "," + etSamples.getText().toString();
                    writeCharacteristic.setValue(data.getBytes());
                    return btLeService.writeCharacteristic(writeCharacteristic);
                }
            }
        }
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        connected = false;

        setContentView(R.layout.activity_device);

        TextView tvDeviceName = findViewById(R.id.device_name);
        TextView tvDeviceId = findViewById(R.id.device_address);

        Button btnMeasureCapacitance = findViewById(R.id.btn_measure_capacitance);
        Button btnMeasureEsr = findViewById(R.id.btn_measure_esr);
        TextView tvCapacitance = findViewById(R.id.tv_capacitance);
        TextView tvEsr = findViewById(R.id.tv_esr);

        EditText etSamples = (EditText) findViewById(R.id.edit_text_samples);
        etSamples.setFilters(new InputFilter[]{ new InputFilterMinMax("1", "20")});
        etSamples.setText("5");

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
                    String data = intent.getStringExtra("com.example.bluetooth.le.EXTRA_DATA");
                    receivedDataBuffer.append(data.replace("\n", ""));
                    processDataIfComplete();
                }
                else if (BluetoothLeService.ACTION_GATT_DISCONNECTED.equals(action)) {
                    connected = false;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvStatus.setTextColor(0xFFFF0000); // red
                            tvStatus.setText("Disconnected");
                        }
                    });
                }
                else if (BluetoothLeService.ACTION_GATT_CONNECTED.equals(action)) {
                    connected = true;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvStatus.setTextColor(0xFF00FF00); // green
                            tvStatus.setText("Connected");
                        }
                    });
                }
                else if (BluetoothLeService.ACTION_GATT.equals(action)) {
                    connected = true;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvStatus.setTextColor(0xFF00FF00); // green
                            tvStatus.setText("GATT");
                        }
                    });
                }
            }
        };

        btnMeasureCapacitance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                clickHandler(MEASURE_CAPACITANCE);
            }
        });

        btnMeasureEsr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                clickHandler(MEASURE_ESR);
            }
        });
    }

    private boolean isDataComplete(String data) {
        if (data.contains("$")) {
            return data.split("\\$")[1].equals("END");
        }
        else {
            return false;
        }
    }

    private void processDataIfComplete() {
        String receivedData = receivedDataBuffer.toString();

        if (isDataComplete(receivedData)) {
            processData(receivedData);
            receivedDataBuffer.setLength(0);
        }
    }

    private void processData(String data) {
        String actual_data = data.split("\\$")[0];
        String[] values = actual_data.split("\\|");
        String operation = values[0];
        String[] capValues = Arrays.copyOfRange(values, 1, values.length);
        Float[] floatCapValues = Arrays.stream(capValues).map(Float::valueOf).toArray(Float[]::new);

        EditText etSamples = findViewById(R.id.edit_text_samples);
        int samples = Integer.parseInt(etSamples.getText().toString());

        if (operation.equals("CAP")) {
            // calculating average
            float capsum = 0;
            for (Float floatCapValue : floatCapValues) {
                capsum += floatCapValue;
            }
            float avgCap = capsum / samples;

            // calculating standard deviation
            float sdsum = 0;
            for (Float floatCapValue : floatCapValues) {
                sdsum += Math.pow(Math.abs(floatCapValue - avgCap), 2);
            }
            float sd = (float)Math.sqrt(sdsum/(samples - 1));

            // calculating uncertainty
            float unc = sd/(float)Math.sqrt(samples);

            runOnUiThread(new Runnable() {
                String capText = new DecimalFormat("#.####")
                        .format((avgCap*1000000)) + " uF";
                String sdText = new DecimalFormat("#.####")
                        .format((sd*1000000)) + " uF";
                String uncText = new DecimalFormat("#.####")
                        .format((unc*1000000)) + " uF";
                @Override
                public void run() {
                    TextView tv = findViewById(R.id.tv_capacitance);
                    tv.setText(capText);
                    TextView sdTv = findViewById(R.id.tv_sd);
                    sdTv.setText(sdText);
                    TextView uncTv = findViewById(R.id.tv_uncertainty);
                    uncTv.setText(uncText);
                }
            });
        }
        else if (operation.equals("ESR")) {
            runOnUiThread(new Runnable() {
                String text = new DecimalFormat("#.######")
                        .format((Float.parseFloat(values[1]))) + " Ω";
                @Override
                public void run() {
                    TextView tv = findViewById(R.id.tv_esr);
                    tv.setText(text);
                }
            });
        }
        dismissProgressDialog();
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
