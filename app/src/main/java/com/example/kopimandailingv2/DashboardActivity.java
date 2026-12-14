package com.example.kopimandailingv2;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * File: app/src/main/java/com/example/kopimandailingv2/DashboardActivity.java
 * Tujuan: Mengatur tampilan Dashboard berbeda untuk User vs Admin dan navigasi 5 Fragment.
 */
public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "KopiMandailingLog";
    public static final String ARG_USERNAME = "ARG_USERNAME";
    public static final String ARG_STATUS = "ARG_STATUS";

    private String username = "Ahmad Rifai";
    private String status = "User";
    private boolean isAdmin = false;

    private TextView tvAdminRevenue;
    private TextView tvAdminOrders;
    private TextView tvAdminMenus;
    private BottomNavigationView bottomNav;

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
        isAdmin = "Admin".equalsIgnoreCase(status);

        TextView tvDashUsername = findViewById(R.id.tv_dash_username);
        TextView tvDashBadge = findViewById(R.id.tv_dash_badge);
        AppCompatButton btnLogout = findViewById(R.id.btn_dash_logout);
        LinearLayout cardUserPanel = findViewById(R.id.card_dash_user_panel);
        LinearLayout cardAdminPanel = findViewById(R.id.card_dash_admin_panel);
        tvAdminRevenue = findViewById(R.id.tv_dash_admin_revenue);
        tvAdminOrders = findViewById(R.id.tv_dash_admin_orders);
        tvAdminMenus = findViewById(R.id.tv_dash_admin_menus);
        AppCompatButton btnQuickOrders = findViewById(R.id.btn_dash_quick_orders);
        AppCompatButton btnQuickInfo = findViewById(R.id.btn_dash_quick_info);
        bottomNav = findViewById(R.id.bottom_nav_view);

        tvDashUsername.setText(username);
        if (isAdmin) {
            tvDashBadge.setText("PENGELOLA • ADMIN");
            tvDashBadge.setBackgroundResource(R.drawable.bg_success_pill);
            tvDashBadge.setTextColor(ContextCompat.getColor(this, R.color.status_success));
            cardAdminPanel.setVisibility(View.VISIBLE);
            cardUserPanel.setVisibility(View.GONE);
            refreshAdminSummary();
        } else {
            tvDashBadge.setText("MEMBER • USER");
            tvDashBadge.setBackgroundResource(R.drawable.bg_gold_pill);
            tvDashBadge.setTextColor(ContextCompat.getColor(this, R.color.accent_crema_gold));
            cardUserPanel.setVisibility(View.VISIBLE);
            cardAdminPanel.setVisibility(View.GONE);
        }

        Log.d(TAG, "DashboardActivity: Dibuka sebagai " + status + " (" + username + ")");

        btnQuickOrders.setOnClickListener(v -> bottomNav.setSelectedItemId(R.id.nav_order));
        btnQuickInfo.setOnClickListener(v -> bottomNav.setSelectedItemId(R.id.nav_info));

        btnLogout.setOnClickListener(v -> {
            Log.d(TAG, "DashboardActivity: Logout oleh " + username);
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        bottomNav.setOnItemSelectedListener(item -> {
            if (isAdmin) {
                refreshAdminSummary();
            }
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

    public void refreshAdminSummary() {
        if (!isAdmin) {
            return;
        }
        tvAdminRevenue.setText(OrderFragment.getTotalRevenueFormatted());
        tvAdminOrders.setText(OrderFragment.getActiveOrderCount() + " Pesanan");
        tvAdminMenus.setText(HomeFragment.getMenuCount() + " Varian");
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