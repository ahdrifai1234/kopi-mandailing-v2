package com.example.kopimandailingv2;

import android.app.AlertDialog;
import android.os.Bundle;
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

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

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

    private final List<CoffeeItem> coffeeList = new ArrayList<>();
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

        LinearLayout llAdminMenuBar = view.findViewById(R.id.ll_admin_menu_bar);
        AppCompatButton btnAdminAddMenu = view.findViewById(R.id.btn_admin_add_menu);
        AppCompatButton btnPromoOrder = view.findViewById(R.id.btn_promo_order);
        llCatalog = view.findViewById(R.id.ll_coffee_catalog);

        llAdminMenuBar.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

        if (coffeeList.isEmpty()) {
            coffeeList.add(new CoffeeItem("Mandailing Arabica Espresso", "Hot / Strong Roast", "Rp 22.000"));
            coffeeList.add(new CoffeeItem("Mandailing Aren Latte", "Signature Milk Coffee", "Rp 28.000"));
            coffeeList.add(new CoffeeItem("V60 Mandailing Wine", "Manual Brew Specialty", "Rp 34.000"));
        }

        btnPromoOrder.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Promo Mandailing Aren Latte (Diskon 20%) dipilih!", Toast.LENGTH_SHORT).show()
        );

        btnAdminAddMenu.setOnClickListener(v -> showAddOrEditDialog(null));

        renderCatalog();
        return view;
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
            btnOrder.setOnClickListener(v ->
                    Toast.makeText(requireContext(), item.name + " ditambahkan ke pesanan!", Toast.LENGTH_SHORT).show()
            );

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
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}