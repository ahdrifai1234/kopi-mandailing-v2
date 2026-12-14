package com.example.kopimandailingv2;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

/**
 * File: app/src/main/java/com/example/kopimandailingv2/HomeFragment.java
 * Tujuan: Menampilkan promo (User) atau panel kelola katalog (Admin) serta daftar kopi.
 */
public class HomeFragment extends Fragment {

    private static final String TAG = "KopiMandailingLog";

    private static class CoffeeItem {
        String name;
        String category;
        String price;

        CoffeeItem(String name, String category, String price) {
            this.name = name;
            this.category = category;
            this.price = price;
        }
    }

    private static final List<CoffeeItem> coffeeList = new ArrayList<>();

    static {
        coffeeList.add(new CoffeeItem("Mandailing Arabica Espresso", "Hot / Strong Roast", "Rp 22.000"));
        coffeeList.add(new CoffeeItem("Mandailing Aren Latte", "Signature Milk Coffee", "Rp 28.000"));
        coffeeList.add(new CoffeeItem("V60 Mandailing Wine", "Manual Brew Specialty", "Rp 34.000"));
    }

    public static int getMenuCount() {
        return coffeeList.size();
    }

    private LinearLayout llCatalog;
    private boolean isAdmin = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        if (getArguments() != null) {
            String status = getArguments().getString(DashboardActivity.ARG_STATUS, "User");
            isAdmin = "Admin".equalsIgnoreCase(status);
        }

        LinearLayout cardPromoGlass = view.findViewById(R.id.card_promo_glass);
        LinearLayout llAdminMenuBar = view.findViewById(R.id.ll_admin_menu_bar);
        AppCompatButton btnAdminAddMenu = view.findViewById(R.id.btn_admin_add_menu);
        AppCompatButton btnPromoOrder = view.findViewById(R.id.btn_promo_order);
        llCatalog = view.findViewById(R.id.ll_coffee_catalog);

        // User melihat promo pelanggan; Admin fokus pada panel kelola menu
        cardPromoGlass.setVisibility(isAdmin ? View.GONE : View.VISIBLE);
        llAdminMenuBar.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

        btnPromoOrder.setOnClickListener(v -> {
            OrderFragment.addOrderFromCatalog("Mandailing Aren Latte", 22400, "Promo Diskon 20%");
            Toast.makeText(requireContext(), "Promo Mandailing Aren Latte ditambahkan ke pesanan!", Toast.LENGTH_SHORT).show();
            navigateToOrderTab();
        });

        btnAdminAddMenu.setOnClickListener(v -> showAddOrEditDialog(null));

        renderCatalog();
        return view;
    }

    private void navigateToOrderTab() {
        Log.d(TAG, "HomeFragment: Berpindah otomatis ke tab Pesanan");
        BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_nav_view);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_order);
        }
    }

    private void notifyDashboardSummary() {
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).refreshAdminSummary();
        }
    }

    private int parsePrice(String priceText) {
        String digits = priceText.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return 28000;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return 28000;
        }
    }

    private void renderCatalog() {
        llCatalog.removeAllViews();
        int marginBottomPx = dpToPx(12);
        int paddingPx = dpToPx(16);

        for (int i = 0; i < coffeeList.size(); i++) {
            CoffeeItem item = coffeeList.get(i);

            LinearLayout card = new LinearLayout(requireContext());
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            cardParams.bottomMargin = marginBottomPx;
            card.setLayoutParams(cardParams);
            card.setBackgroundResource(R.drawable.bg_liquid_glass);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);

            LinearLayout topRow = new LinearLayout(requireContext());
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout infoCol = new LinearLayout(requireContext());
            LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
            );
            infoCol.setLayoutParams(infoParams);
            infoCol.setOrientation(LinearLayout.VERTICAL);

            TextView tvName = new TextView(requireContext());
            tvName.setText(item.name);
            tvName.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_milk_white));
            tvName.setTextSize(15f);
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tvCategory = new TextView(requireContext());
            tvCategory.setText(item.category);
            tvCategory.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_latte_foam));
            tvCategory.setTextSize(12f);

            TextView tvPrice = new TextView(requireContext());
            tvPrice.setText(item.price);
            tvPrice.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent_crema_gold));
            tvPrice.setTextSize(14f);
            tvPrice.setTypeface(null, android.graphics.Typeface.BOLD);
            tvPrice.setPadding(0, dpToPx(4), 0, 0);

            infoCol.addView(tvName);
            infoCol.addView(tvCategory);
            infoCol.addView(tvPrice);

            AppCompatButton btnOrder = new AppCompatButton(requireContext());
            btnOrder.setText("Pesan");
            btnOrder.setAllCaps(false);
            btnOrder.setTextSize(12f);
            btnOrder.setTypeface(null, android.graphics.Typeface.BOLD);
            btnOrder.setTextColor(ContextCompat.getColor(requireContext(), R.color.bg_espresso_roast));
            btnOrder.setBackgroundResource(R.drawable.bg_gold_button);
            btnOrder.setPadding(dpToPx(16), 0, dpToPx(16), 0);
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    dpToPx(38)
            );
            btnOrder.setLayoutParams(btnParams);
            btnOrder.setOnClickListener(v -> {
                int priceValue = parsePrice(item.price);
                OrderFragment.addOrderFromCatalog(item.name, priceValue, "Dipesan dari Beranda");
                Toast.makeText(requireContext(), item.name + " ditambahkan ke pesanan!", Toast.LENGTH_SHORT).show();
                navigateToOrderTab();
            });

            topRow.addView(infoCol);
            topRow.addView(btnOrder);
            card.addView(topRow);

            if (isAdmin) {
                LinearLayout adminActions = new LinearLayout(requireContext());
                adminActions.setOrientation(LinearLayout.HORIZONTAL);
                adminActions.setGravity(Gravity.END);
                adminActions.setPadding(0, dpToPx(10), 0, 0);

                ImageButton btnEdit = new ImageButton(requireContext());
                btnEdit.setImageResource(R.drawable.ic_edit);
                btnEdit.setBackgroundResource(R.drawable.bg_glass_input);
                btnEdit.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
                LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dpToPx(36), dpToPx(36));
                iconParams.setMarginEnd(dpToPx(8));
                btnEdit.setLayoutParams(iconParams);
                btnEdit.setOnClickListener(v -> showAddOrEditDialog(item));

                ImageButton btnDelete = new ImageButton(requireContext());
                btnDelete.setImageResource(R.drawable.ic_delete);
                btnDelete.setBackgroundResource(R.drawable.bg_danger_pill);
                btnDelete.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
                btnDelete.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(36), dpToPx(36)));
                final int index = i;
                btnDelete.setOnClickListener(v -> {
                    coffeeList.remove(index);
                    renderCatalog();
                    notifyDashboardSummary();
                    Toast.makeText(requireContext(), item.name + " dihapus dari katalog", Toast.LENGTH_SHORT).show();
                });

                adminActions.addView(btnEdit);
                adminActions.addView(btnDelete);
                card.addView(adminActions);
            }

            llCatalog.addView(card);
        }
    }

    private void showAddOrEditDialog(@Nullable CoffeeItem existingItem) {
        LinearLayout dialogLayout = new LinearLayout(requireContext());
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(dpToPx(20), dpToPx(16), dpToPx(20), dpToPx(8));

        EditText etName = new EditText(requireContext());
        etName.setHint("Nama Menu Kopi");
        if (existingItem != null) {
            etName.setText(existingItem.name);
        }

        EditText etCategory = new EditText(requireContext());
        etCategory.setHint("Kategori (Contoh: Manual Brew)");
        if (existingItem != null) {
            etCategory.setText(existingItem.category);
        }

        EditText etPrice = new EditText(requireContext());
        etPrice.setHint("Harga (Contoh: Rp 30.000)");
        if (existingItem != null) {
            etPrice.setText(existingItem.price);
        }

        dialogLayout.addView(etName);
        dialogLayout.addView(etCategory);
        dialogLayout.addView(etPrice);

        new AlertDialog.Builder(requireContext())
                .setTitle(existingItem == null ? "Tambah Menu Kopi" : "Edit Menu Kopi")
                .setView(dialogLayout)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String cat = etCategory.getText().toString().trim();
                    String price = etPrice.getText().toString().trim();

                    if (name.isEmpty() || price.isEmpty()) {
                        Toast.makeText(requireContext(), "Nama dan harga wajib diisi!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (cat.isEmpty()) {
                        cat = "Mandailing Specialty";
                    }

                    if (existingItem == null) {
                        coffeeList.add(new CoffeeItem(name, cat, price));
                        Toast.makeText(requireContext(), "Menu baru ditambahkan!", Toast.LENGTH_SHORT).show();
                    } else {
                        existingItem.name = name;
                        existingItem.category = cat;
                        existingItem.price = price;
                        Toast.makeText(requireContext(), "Menu berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                    }
                    renderCatalog();
                    notifyDashboardSummary();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}