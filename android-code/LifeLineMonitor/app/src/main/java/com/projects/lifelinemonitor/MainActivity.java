package com.projects.lifelinemonitor;

import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.projects.lifelinemonitor.models.ChannelSnapshot;
import com.projects.lifelinemonitor.models.FieldValue;
import com.projects.lifelinemonitor.retrofit.ChannelService;
import com.projects.lifelinemonitor.retrofit.RetrofitClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private LineChart lineChart;

    private TextView tvTemperature, tvHeartRate, tvOxygen, tvBloodPressure;
    private TextView tvLastUpdateTime, tvGreeting, tvECG;
    private String lastUpdateTime;
    Spinner spinnerFilter;
    String[] options = {"Temperature", "Heart Rate", "Oxygen", "ECG", "Blood Pressure"};
    ArrayAdapter<String> adapter;
    String selected;
    private RecyclerView rvHistory;
    private HistoryAdapter historyAdapter;
    private List<HistoryItem> historyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initializations();
        requestNotificationPermission();
        getDataFromServer();

    }

    String selected_key;

    private void getDataFromServer() {
        ChannelService channelService = RetrofitClient.getChannelService();

        Call<ChannelSnapshot> call = channelService.getChannelSnapshot("bc7f9aaf-4f08-4ffc-8942-e3a8f9622f9a", 1, 20);

        call.enqueue(new Callback<ChannelSnapshot>() {
            @Override
            public void onResponse(Call<ChannelSnapshot> call, Response<ChannelSnapshot> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return; // handle error if needed
                }

                ChannelSnapshot snap = response.body();
                FieldValue ecg = Objects.requireNonNull(snap.getFields().get("ecg")).get(0);
                FieldValue temp = Objects.requireNonNull(snap.getFields().get("temperature")).get(0);
                FieldValue spo2 = Objects.requireNonNull(snap.getFields().get("blood_oxygen")).get(0);
                FieldValue hr = Objects.requireNonNull(snap.getFields().get("heart_rate")).get(0);
                FieldValue bp = Objects.requireNonNull(snap.getFields().get("blood_pressure")).get(0);

                tvTemperature.setText("🌡 Temperature: " + temp.getValue() + "°C");
//                tvHeartRate.setText("❤️ Heart Rate: " + hr.getValue() + " bpm");
                tvOxygen.setText("🫁 Blood Oxygen: " + spo2.getValue() + "%");
                tvECG.setText("\uD83D\uDCC9 ECG: " + ecg.getValue());
                if (!bp.getValue().isEmpty()) {
                    String systolic = bp.getValue().split(",")[0];
                    String diastolic = bp.getValue().split(",")[1];
                    String hrate = bp.getValue().split(",")[2];
                    tvBloodPressure.setText("🩺 Blood Pressure: " + systolic + " / " + diastolic + " mmHg");
                    tvHeartRate.setText("❤️ Heart Rate: " + hrate + " bpm");
                }
                LocalDateTime now = LocalDateTime.now();

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                String nowTime = now.format(formatter);
                tvLastUpdateTime.setText(String.format(lastUpdateTime, nowTime));
                selected_key = "";
                switch (selected) {
                    case "Temperature":
                        historyList.clear();
                        for (FieldValue fieldValue : Objects.requireNonNull(snap.getFields().get("temperature"))) {
                            historyList.add(new HistoryItem(fieldValue.getTimestamp(), "Temp: " + fieldValue.getValue() + "°C"));
                        }
                        selected_key = "temperature";
                        break;
                    case "Heart Rate":
                        historyList.clear();
                        for (FieldValue fieldValue : Objects.requireNonNull(snap.getFields().get("blood_pressure"))) {
                            if (!fieldValue.getValue().isEmpty()) {
                                String hrate = fieldValue.getValue().split(",")[2];
                                historyList.add(new HistoryItem(fieldValue.getTimestamp(), "HR: " + hrate + " bpm"));
                            }
                        }
                        selected_key = "heart_rate";
                        break;
                    case "Oxygen":
                        historyList.clear();
                        for (FieldValue fieldValue : Objects.requireNonNull(snap.getFields().get("blood_oxygen"))) {
                            historyList.add(new HistoryItem(fieldValue.getTimestamp(), "O₂: " + fieldValue.getValue() + "%"));
                        }
                        selected_key = "blood_oxygen";
                        break;
                    case "ECG":
                        historyList.clear();
                        for (FieldValue fieldValue : Objects.requireNonNull(snap.getFields().get("ecg"))) {
                            historyList.add(new HistoryItem(fieldValue.getTimestamp(), "ECG: " + fieldValue.getValue()));
                        }
                        selected_key = "ecg";
                        break;
                    case "Blood Pressure":
                        historyList.clear();
                        for (FieldValue fieldValue : Objects.requireNonNull(snap.getFields().get("blood_pressure"))) {
                            if (!fieldValue.getValue().isEmpty()) {
                                String systolic = fieldValue.getValue().split(",")[0];
                                String diastolic = fieldValue.getValue().split(",")[1];
                                historyList.add(new HistoryItem(fieldValue.getTimestamp(), "Blood Pressure: " + systolic + " / " + diastolic + " mmHg"));
                            }
                        }
                        selected_key = "blood_pressure";
                        break;
                    default:
                        break;
                }
                historyAdapter.notifyDataSetChanged();
                showGraph(Objects.requireNonNull(snap.getFields()));
            }

            @Override
            public void onFailure(Call<ChannelSnapshot> call, Throwable t) {
                // handle failure

            }
        });
    }

    private void showGraph(Map<String, List<FieldValue>> fieldValuesMap) {

        List<Entry> entries = new ArrayList<>();
        List<FieldValue> fieldValues;
        if (selected_key.equals("heart_rate") ) {
            fieldValues = fieldValuesMap.get("blood_pressure");
        } else {
            fieldValues = fieldValuesMap.get(selected_key);
        }

        for (int i = 0; i < fieldValues.size(); i++) {
            try {
                String fieldValue = fieldValues.get(i).getValue();
                if (selected_key.equals("heart_rate")) {
                    fieldValue = fieldValue.split(",")[2];
                }
                float val = Float.parseFloat(fieldValue);
                entries.add(new Entry(i, val));
            } catch (NumberFormatException ignored) {
            }
        }

        LineDataSet dataSet = new LineDataSet(entries, selected + " Last 50");
        dataSet.setColor(Color.BLUE);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setCircleColor(Color.RED);
// Apply theme colors to dataset
        dataSet.setColor(primaryColor);
        dataSet.setValueTextColor(primaryColor);
        dataSet.setCircleColor(accentColor);

// Add a description label to the chart
        Description description = new Description();
        description.setText(selected + " Live Data (last 50 samples)");
        description.setTextSize(12f);
        description.setTextColor(primaryColor);
        lineChart.setDescription(description);

        lineChart.setData(new LineData(dataSet));
        lineChart.invalidate(); // refresh
    }


    /* tiny helper */
    private static boolean nonNull(Object o) {
        return o != null;
    }

    int accentColor, primaryColor;

    private void initializations() {
        lineChart = findViewById(R.id.lineChart);
        primaryColor = ContextCompat.getColor(this, R.color.colorPrimary);
        accentColor = ContextCompat.getColor(this, R.color.colorAccent);
        tvECG = findViewById(R.id.tvECG);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        tvHeartRate = findViewById(R.id.tvHeartRate);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvBloodPressure = findViewById(R.id.tvBloodPressure);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvOxygen = findViewById(R.id.tvOxygen);
        tvLastUpdateTime = findViewById(R.id.tvLastUpdated);
        lastUpdateTime = getString(R.string.last_update_time);
        String role = getIntent().getStringExtra("userRole");

        tvGreeting.setText(getGreetingMessage() + ", " + role);
        findViewById(R.id.btnRefresh).setOnClickListener(v -> {
            getDataFromServer();
        });
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        rvHistory = findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        historyList = new ArrayList<>();

        historyAdapter = new HistoryAdapter(historyList);
        rvHistory.setAdapter(historyAdapter);

        ImageButton btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));

            }
        });
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(adapter);
        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selected = options[position];
                getDataFromServer();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    public static String getGreetingMessage() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        if (hour < 12) {
            return "Good Morning";
        } else if (hour < 17) {
            return "Good Afternoon";
        }
        return "Good Evening";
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

    Handler handler = new Handler();
    Runnable runnable;
    int delay = 5000;

    @Override
    protected void onResume() {
        handler.postDelayed(runnable = new Runnable() {
            public void run() {
                handler.postDelayed(runnable, delay);
                getDataFromServer();
            }
        }, delay);
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(runnable); //stop handler when activity not visible super.onPause();
    }
}