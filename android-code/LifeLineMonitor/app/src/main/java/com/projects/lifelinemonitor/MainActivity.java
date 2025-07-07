package com.projects.lifelinemonitor;

import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.projects.lifelinemonitor.models.ChannelSnapshot;
import com.projects.lifelinemonitor.models.FieldValue;
import com.projects.lifelinemonitor.retrofit.ChannelService;
import com.projects.lifelinemonitor.retrofit.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private TextView tvTemperature, tvHeartRate, tvBloodPressure, tvBloodOxygen;
    private TextView tvLastUpdateTime, tvTempLastReadingTime, tvHeartRateLastReadingTime,
            tvBloodOxygenLastReadingTime, tvBloodPressureLastReadingTime;
    private String lastUpdateTime, lastReadingTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initializations();
        requestNotificationPermission();
        getDataFromServer();
        /**
         * Temperature 20 C
         * Blood Pressure SYS, DIA, PUL
         * Blood Oxygen 20 %
         * Heart Rate
         * ECG
         */
    }

    private void getDataFromServer() {
        ChannelService channelService = RetrofitClient.getChannelService();

        Call<ChannelSnapshot> call = channelService.getChannelSnapshot(
                "bc7f9aaf-4f08-4ffc-8942-e3a8f9622f9a", 1);

        call.enqueue(new Callback<ChannelSnapshot>() {
            @Override
            public void onResponse(Call<ChannelSnapshot> call, Response<ChannelSnapshot> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return; // handle error if needed
                }

                ChannelSnapshot snap = response.body();

                FieldValue temp = snap.getFields().get("temperature");
                FieldValue bp = snap.getFields().get("blood_pressure");
                FieldValue spo2 = snap.getFields().get("blood_oxygen");
                FieldValue hr = snap.getFields().get("heart_rate");

                // Set values
                tvTemperature.setText(nonNull(temp) ? temp.getValue() : "--");
                tvHeartRate.setText(nonNull(hr) ? hr.getValue() : "--");
                tvBloodOxygen.setText(nonNull(spo2) ? spo2.getValue() : "--");
                tvBloodPressure.setText(nonNull(bp) ? bp.getValue() : "--");

                // Format reading times using String.format and XML templates
                tvTempLastReadingTime.setText(String.format(lastReadingTime,
                        nonNull(temp) ? temp.getTimestamp() : "--"));
                tvHeartRateLastReadingTime.setText(String.format(lastReadingTime,
                        nonNull(hr) ? hr.getTimestamp() : "--"));
                tvBloodOxygenLastReadingTime.setText(String.format(lastReadingTime,
                        nonNull(spo2) ? spo2.getTimestamp() : "--"));
                tvBloodPressureLastReadingTime.setText(String.format(lastReadingTime,
                        nonNull(bp) ? bp.getTimestamp() : "--"));

                // Format overall last update time
                String nowTime = java.time.LocalTime.now().toString().substring(0, 8);
                tvLastUpdateTime.setText(String.format(lastUpdateTime, nowTime));
            }

            @Override
            public void onFailure(Call<ChannelSnapshot> call, Throwable t) {
                // handle failure
            }
        });
    }


    /* tiny helper */
    private static boolean nonNull(Object o) {
        return o != null;
    }

    private void initializations() {

        tvHeartRate = findViewById(R.id.tvHeartRate);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvBloodPressure = findViewById(R.id.tvBloodPressure);
        tvBloodOxygen = findViewById(R.id.tvBloodOxygen);
        tvLastUpdateTime = findViewById(R.id.tvLastUpdateTime);
        tvTempLastReadingTime = findViewById(R.id.tvTempLastReadingTime);
        tvBloodOxygenLastReadingTime = findViewById(R.id.tvBloodOxygenLastReadingTime);
        tvBloodPressureLastReadingTime = findViewById(R.id.tvBloodPressureLastReadingTime);
        tvHeartRateLastReadingTime = findViewById(R.id.tvHeartRateLastReadingTime);
        lastUpdateTime = getString(R.string.last_update_time);
        lastReadingTime = getString(R.string.last_reading_time);

    }

    private void requestNotificationPermission() {

        int permissionState;
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            permissionState = ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS);
            if (permissionState == PackageManager.PERMISSION_DENIED) {
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        } else {
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (!notificationManager.areNotificationsEnabled()) {
                // Notifications are not enabled, open settings to enable
                Intent intent = new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                intent.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, getPackageName());
                startActivity(intent);
            }
        }

    }
}