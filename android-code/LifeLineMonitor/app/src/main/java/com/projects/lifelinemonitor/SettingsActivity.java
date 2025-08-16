package com.projects.lifelinemonitor;

import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.projects.lifelinemonitor.models.ChannelSnapshot;
import com.projects.lifelinemonitor.models.ThresholdRequest;
import com.projects.lifelinemonitor.retrofit.ChannelService;
import com.projects.lifelinemonitor.retrofit.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsActivity extends AppCompatActivity {

    private TextView tvTempValue, tvHeartValue, tvOxyValue;
    private SeekBar seekBarTemp, seekBarHeart, seekBarOxy;
    private Button btnSave;
    private ChannelService channelService;

    private final String CHANNEL_ID = "0633052d-3245-4175-a150-a356b0e1d8bf";
    private final int TEMP_MIN = 30, TEMP_MAX = 45;
    private final int HEART_MIN = 40, HEART_MAX = 180;
    private final int OXY_MIN = 80, OXY_MAX = 110;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        tvTempValue = findViewById(R.id.tvTempValue);
        tvHeartValue = findViewById(R.id.tvHeartValue);
        tvOxyValue = findViewById(R.id.tvOxyValue);

        seekBarTemp = findViewById(R.id.seekBarTemp);
        seekBarHeart = findViewById(R.id.seekBarHeart);
        seekBarOxy = findViewById(R.id.seekBarOxy);

        btnSave = findViewById(R.id.btnSave);
        channelService = RetrofitClient.getChannelService();

        setupSeekBar(seekBarTemp, tvTempValue, TEMP_MIN, TEMP_MAX, "°C");
        setupSeekBar(seekBarHeart, tvHeartValue, HEART_MIN, HEART_MAX, " BPM");
        setupSeekBar(seekBarOxy, tvOxyValue, OXY_MIN, OXY_MAX, "%");

        loadThresholds();

        btnSave.setOnClickListener(v -> saveThresholds());
    }

    private void setupSeekBar(SeekBar seekBar, TextView valueText, int min, int max, String unit) {
        seekBar.setMax(max - min);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                valueText.setText((min + progress) + unit);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    private void loadThresholds() {
        Call<ChannelSnapshot> call = channelService.getChannelSnapshot(CHANNEL_ID, 1, 1);
        call.enqueue(new Callback<ChannelSnapshot>() {
            @Override
            public void onResponse(Call<ChannelSnapshot> call, Response<ChannelSnapshot> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ChannelSnapshot snapshot = response.body();

                    int temp = Integer.parseInt(snapshot.getFields().get("th_temperature").get(0).getValue());
                    int heart = Integer.parseInt(snapshot.getFields().get("th_heart_rate").get(0).getValue());
                    int oxy = Integer.parseInt(snapshot.getFields().get("th_blood_oxygen").get(0).getValue());

                    seekBarTemp.setProgress(temp - TEMP_MIN);
                    seekBarHeart.setProgress(heart - HEART_MIN);
                    seekBarOxy.setProgress(oxy - OXY_MIN);

                    tvTempValue.setText(temp + "°C");
                    tvHeartValue.setText(heart + " BPM");
                    tvOxyValue.setText(oxy + "%");
                }
            }

            @Override
            public void onFailure(Call<ChannelSnapshot> call, Throwable t) {
                Toast.makeText(SettingsActivity.this, "Failed to load thresholds", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveThresholds() {
        int temp = TEMP_MIN + seekBarTemp.getProgress();
        int heart = HEART_MIN + seekBarHeart.getProgress();
        int oxy = OXY_MIN + seekBarOxy.getProgress();

        ThresholdRequest request = new ThresholdRequest(CHANNEL_ID, temp, heart, oxy);
        channelService.setThresholds(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(SettingsActivity.this, "Saved successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(SettingsActivity.this, "Save failed", Toast.LENGTH_SHORT).show();
                }
            }


            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(SettingsActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
