package com.projects.lifelinemonitor;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class StaticLoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private TextView tvError;

    private static final Map<String, String> USERS = new HashMap<String, String>() {{
        put("patient1", "Patient 1");
        put("patient2", "Patient 2");
        put("doctor", "Doctor");
        put("nurse", "Nurse");
    }};

    private static final Map<String, String> PASSWORDS = new HashMap<String, String>() {{
        put("patient1", "12345");
        put("patient2", "12345");
        put("doctor", "12345");
        put("nurse", "12345");
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_static_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                Intent intent = new Intent(StaticLoginActivity.this, MainActivity.class);
                String role = USERS.get(username);

                if (role != null && PASSWORDS.containsKey(username)
                        && Objects.equals(PASSWORDS.get(username), password)) {

                    tvError.setVisibility(View.GONE);
                    intent.putExtra("userRole", role);
                    startActivity(intent);
                    finish();
                } else {
                    tvError.setText("Invalid username or password");
                    tvError.setVisibility(View.VISIBLE);
                }

            }
        });
    }
}
