package com.projects.lifelinemonitor;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class StaticLoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private TextView tvError;
    private final String STATIC_USER = "admin";
    private final String STATIC_PASS = "12345";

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

                if (username.equals(STATIC_USER) && password.equals(STATIC_PASS)) {
                    tvError.setVisibility(View.GONE);
                    // Go to dashboard or home
                    startActivity(new Intent(StaticLoginActivity.this, MainActivity.class));
                    finish();
                } else {
                    tvError.setText("Invalid username or password");
                    tvError.setVisibility(View.VISIBLE);
                }
            }
        });
    }
}
