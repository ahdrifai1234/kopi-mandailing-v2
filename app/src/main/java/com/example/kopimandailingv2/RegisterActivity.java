package com.example.kopimandailingv2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

/**
 * File: app/src/main/java/com/example/kopimandailingv2/RegisterActivity.java
 * Tujuan: Menyimpan data pendaftaran ke SharedPreferences melalui UserModel.
 */
public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "KopiMandailingLog";
    public static final String PREF_NAME = "kopi_mandailing_prefs";
    public static final String KEY_FULLNAME = "reg_fullname";
    public static final String KEY_USERNAME = "reg_username";
    public static final String KEY_PASSWORD = "reg_password";
    public static final String KEY_ROLE = "reg_role";

    private EditText etFullname;
    private EditText etUsername;
    private EditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFullname = findViewById(R.id.et_reg_fullname);
        etUsername = findViewById(R.id.et_reg_username);
        etPassword = findViewById(R.id.et_reg_password);
        AppCompatButton btnRegister = findViewById(R.id.btn_reg_submit);
        AppCompatButton btnReset = findViewById(R.id.btn_reg_reset);
        TextView tvLinkLogin = findViewById(R.id.tv_link_login);

        btnRegister.setOnClickListener(v -> {
            String fullname = etFullname.getText().toString().trim();
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (fullname.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show();
                Log.w(TAG, "RegisterActivity: Gagal daftar, ada kolom kosong");
                return;
            }

            UserModel user = new UserModel();
            user.setFullname(fullname);
            user.setUsername(username);
            user.setPassword(password);
            user.setRole("User");

            SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
            prefs.edit()
                    .putString(KEY_FULLNAME, user.getFullname())
                    .putString(KEY_USERNAME, user.getUsername())
                    .putString(KEY_PASSWORD, user.getPassword())
                    .putString(KEY_ROLE, user.getRole())
                    .apply();

            Log.d(TAG, "RegisterActivity: Data disimpan -> " + user.getUsername() + " (" + user.getRole() + ")");
            Toast.makeText(this, "Registrasi berhasil! Silakan login.", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        btnReset.setOnClickListener(v -> {
            etFullname.setText("");
            etUsername.setText("");
            etPassword.setText("");
            etFullname.requestFocus();
            Log.d(TAG, "RegisterActivity: Input di-reset");
        });

        tvLinkLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }
}