package com.example.kopimandailingv2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DashboardActivity extends AppCompatActivity {

    public static final String ARG_USERNAME = "ARG_USERNAME";
    public static final String ARG_STATUS = "ARG_STATUS";

    private String username = "Ahmad Rifai";
    private String status = "User";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        if (getIntent() != null) {
            String extraUser = getIntent().getStringExtra(LoginActivity.EXTRA_USERNAME);
            String extraStatus = getIntent().getStringExtra(LoginActivity.EXTRA_STATUS);
            if (extraUser != null && !extraUser.isEmpty()) {
                username = extraUser;
            }
            if (extraStatus != null && !extraStatus.isEmpty()) {
                status = extraStatus;
            }
        }

        TextView tvDashUsername = findViewById(R.id.tv_dash_username);
        TextView tvDashBadge = findViewById(R.id.tv_dash_badge);
        AppCompatButton btnLogout = findViewById(R.id.btn_dash_logout);
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav_view);

        tvDashUsername.setText(username);
        if ("Admin".equalsIgnoreCase(status)) {
            tvDashBadge.setText("PENGELOLA • ADMIN");
        } else {
            tvDashBadge.setText("MEMBER • USER");
        }

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            } else if (itemId == R.id.nav_order) {
                loadFragment(new OrderFragment());
                return true;
            } else if (itemId == R.id.nav_wishlist) {
                loadFragment(new WishlistFragment());
                return true;
            } else if (itemId == R.id.nav_member) {
                loadFragment(new MemberFragment());
                return true;
            } else if (itemId == R.id.nav_info) {
                loadFragment(new InfoFragment());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }
    }

    private void loadFragment(Fragment fragment) {
        Bundle bundle = new Bundle();
        bundle.putString(ARG_USERNAME, username);
        bundle.putString(ARG_STATUS, status);
        fragment.setArguments(bundle);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}