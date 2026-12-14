package com.example.kopimandailingv2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

/**
 * File: app/src/main/java/com/example/kopimandailingv2/LoginActivity.java
 * Tujuan: Memvalidasi login dari akun default maupun data UserModel yang tersimpan.
 */
public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "KopiMandailingLog";
    public static final String EXTRA_USERNAME = "EXTRA_USERNAME";
    public static final String EXTRA_STATUS = "EXTRA_STATUS";

    private EditText etUsername;
    private EditText etPassword;
    private Spinner spStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.et_login_username);
        etPassword = findViewById(R.id.et_login_password);
        spStatus = findViewById(R.id.sp_login_status);
        AppCompatButton btnLogin = findViewById(R.id.btn_login_submit);
        TextView tvLinkRegister = findViewById(R.id.tv_link_register);

        String[] statusOptions = {"User", "Admin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                statusOptions
        ) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = (TextView) view;
                tv.setTextColor(ContextCompat.getColor(LoginActivity.this, R.color.text_milk_white));
                tv.setTextSize(14f);
                return view;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                tv.setTextColor(ContextCompat.getColor(LoginActivity.this, R.color.text_milk_white));
                tv.setBackgroundColor(ContextCompat.getColor(LoginActivity.this, R.color.bg_espresso_roast));
                tv.setPadding(28, 24, 28, 24);
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);

        btnLogin.setOnClickListener(v -> validateAndLogin());

        tvLinkRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void validateAndLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String status = spStatus.getSelectedItem().toString();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Username dan Password wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Cek akun default UTS
        boolean isValidUser = "User".equals(status)
                && ("user".equalsIgnoreCase(username) || "Ahmad Rifai".equalsIgnoreCase(username))
                && "user123".equals(password);

        boolean isValidAdmin = "Admin".equals(status)
                && "admin".equalsIgnoreCase(username)
                && "admin123".equals(password);

        // Cek akun hasil Register dari SharedPreferences via UserModel
        SharedPreferences prefs = getSharedPreferences(RegisterActivity.PREF_NAME, MODE_PRIVATE);
        UserModel savedUser = new UserModel(
                prefs.getString(RegisterActivity.KEY_FULLNAME, ""),
                prefs.getString(RegisterActivity.KEY_USERNAME, ""),
                prefs.getString(RegisterActivity.KEY_PASSWORD, ""),
                prefs.getString(RegisterActivity.KEY_ROLE, "User")
        );

        boolean isValidRegistered = savedUser.getUsername().equalsIgnoreCase(username)
                && savedUser.getPassword().equals(password)
                && savedUser.getRole().equalsIgnoreCase(status);

        if (isValidUser || isValidAdmin || isValidRegistered) {
            String displayName;
            if (isValidRegistered) {
                displayName = savedUser.getFullname();
            } else if (isValidAdmin) {
                displayName = "Admin Barista";
            } else {
                displayName = "Ahmad Rifai";
            }

            Log.d(TAG, "LoginActivity: Login berhasil -> " + displayName + " (" + status + ")");
            Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
            intent.putExtra(EXTRA_USERNAME, displayName);
            intent.putExtra(EXTRA_STATUS, status);
            startActivity(intent);
            finish();
        } else {
            Log.w(TAG, "LoginActivity: Login gagal -> username=" + username + ", status=" + status);
            Toast.makeText(
                    this,
                    "Kombinasi Username, Password, atau Status tidak sesuai!",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}