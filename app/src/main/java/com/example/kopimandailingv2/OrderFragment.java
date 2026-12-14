package com.example.kopimandailingv2;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * File: app/src/main/java/com/example/kopimandailingv2/OrderFragment.java
 * Tujuan: Mengelola form pesanan cepat, daftar pesanan aktif (selesai & hapus), dan rekap omzet Admin.
 */
public class OrderFragment extends Fragment {

    private static final String TAG = "KopiMandailingLog";

    private static class OrderItem {
        String coffeeName;
        String sugarLevel;
        String note;
        String status;
        int price;

        OrderItem(String coffeeName, String sugarLevel, String note, String status, int price) {
            this.coffeeName = coffeeName;
            this.sugarLevel = sugarLevel;
            this.note = note;
            this.status = status;
            this.price = price;
        }
    }

    private static final List<OrderItem> orderList = new ArrayList<>();
    private static int totalRevenue = 1450000;
    private static int completedCount = 42;

    static {
        orderList.add(new OrderItem("Mandailing Aren Latte", "Less Sugar", "Es sedang", "Sedang Diseduh", 28000));
        orderList.add(new OrderItem("V60 Mandailing Wine", "No Sugar", "Suhu hangat", "Selesai", 34000));
    }

    public static void addOrderFromCatalog(String coffeeName, int price, String note) {
        orderList.add(0, new OrderItem(coffeeName, "Normal Sugar", note, "Sedang Diseduh", price));
        Log.d(TAG, "OrderFragment: Masuk dari Beranda -> " + coffeeName + " (Rp " + price + ")");
    }

    public static int getActiveOrderCount() {
        int count = 0;
        for (OrderItem item : orderList) {
            if (!"Selesai".equalsIgnoreCase(item.status)) {
                count++;
            }
        }
        return count;
    }

    public static String getTotalRevenueFormatted() {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));
        return "Rp " + formatter.format(totalRevenue);
    }

    private LinearLayout llOrderList;
    private TextView tvRevenueTotal;
    private TextView tvRevenueCount;
    private boolean isAdmin = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order, container, false);

        if (getArguments() != null) {
            String status = getArguments().getString(DashboardActivity.ARG_STATUS, "User");
            isAdmin = "Admin".equalsIgnoreCase(status);
        }

        LinearLayout cardAdminRevenue = view.findViewById(R.id.card_admin_revenue);
        tvRevenueTotal = view.findViewById(R.id.tv_admin_revenue_total);
        tvRevenueCount = view.findViewById(R.id.tv_admin_revenue_count);
        Spinner spOrderMenu = view.findViewById(R.id.sp_order_menu);
        Spinner spOrderSugar = view.findViewById(R.id.sp_order_sugar);
        EditText etOrderNote = view.findViewById(R.id.et_order_note);
        AppCompatButton btnSubmitOrder = view.findViewById(R.id.btn_submit_order);
        llOrderList = view.findViewById(R.id.ll_order_list);

        cardAdminRevenue.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        updateRevenueDisplay();

        String[] menus = {
                "Mandailing Aren Latte",
                "Mandailing Arabica Espresso",
                "V60 Mandailing Wine"
        };
        String[] sugars = {"Normal Sugar", "Less Sugar", "No Sugar"};

        spOrderMenu.setAdapter(createDarkSpinnerAdapter(menus));
        spOrderSugar.setAdapter(createDarkSpinnerAdapter(sugars));

        btnSubmitOrder.setOnClickListener(v -> {
            String chosenMenu = spOrderMenu.getSelectedItem().toString();
            String chosenSugar = spOrderSugar.getSelectedItem().toString();
            String note = etOrderNote.getText().toString().trim();
            if (note.isEmpty()) {
                note = "Tanpa catatan tambahan";
            }

            int price = getMenuPrice(chosenMenu);
            orderList.add(0, new OrderItem(chosenMenu, chosenSugar, note, "Sedang Diseduh", price));
            etOrderNote.setText("");
            renderOrders();
            notifyDashboardSummary();

            Log.d(TAG, "OrderFragment: Pesanan baru -> " + chosenMenu + " (" + chosenSugar + "), Rp " + price);
            Toast.makeText(requireContext(), "Pesanan " + chosenMenu + " dikirim ke barista!", Toast.LENGTH_SHORT).show();
        });

        renderOrders();
        notifyDashboardSummary();
        return view;
    }

    private void notifyDashboardSummary() {
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).refreshAdminSummary();
        }
    }

    private int getMenuPrice(String menuName) {
        if ("Mandailing Arabica Espresso".equalsIgnoreCase(menuName)) {
            return 22000;
        } else if ("V60 Mandailing Wine".equalsIgnoreCase(menuName)) {
            return 34000;
        }
        return 28000;
    }

    private ArrayAdapter<String> createDarkSpinnerAdapter(String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                items
        ) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                TextView tv = (TextView) v;
                tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_milk_white));
                tv.setTextSize(13f);
                return v;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View v = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) v;
                tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_milk_white));
                tv.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.bg_espresso_roast));
                tv.setPadding(24, 20, 24, 20);
                return v;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private void renderOrders() {
        llOrderList.removeAllViews();
        int paddingPx = dpToPx(16);
        int marginBottomPx = dpToPx(12);
        NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));

        if (orderList.isEmpty()) {
            TextView tvEmpty = new TextView(requireContext());
            tvEmpty.setText("Belum ada pesanan aktif saat ini.");
            tvEmpty.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_latte_foam));
            tvEmpty.setTextSize(13f);
            tvEmpty.setGravity(Gravity.CENTER);
            tvEmpty.setBackgroundResource(R.drawable.bg_liquid_glass);
            tvEmpty.setPadding(paddingPx, dpToPx(24), paddingPx, dpToPx(24));
            llOrderList.addView(tvEmpty);
            return;
        }

        for (int i = 0; i < orderList.size(); i++) {
            OrderItem order = orderList.get(i);

            LinearLayout card = new LinearLayout(requireContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = marginBottomPx;
            card.setLayoutParams(params);
            card.setBackgroundResource(R.drawable.bg_liquid_glass);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);

            TextView tvTitle = new TextView(requireContext());
            tvTitle.setText(order.coffeeName + " • Rp " + formatter.format(order.price));
            tvTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_milk_white));
            tvTitle.setTextSize(15f);
            tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tvDetail = new TextView(requireContext());
            tvDetail.setText(order.sugarLevel + " • " + order.note);
            tvDetail.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_latte_foam));
            tvDetail.setTextSize(12f);
            tvDetail.setPadding(0, dpToPx(4), 0, dpToPx(8));

            TextView tvStatus = new TextView(requireContext());
            tvStatus.setText(order.status);
            tvStatus.setTextSize(11f);
            tvStatus.setTypeface(null, android.graphics.Typeface.BOLD);
            tvStatus.setPadding(dpToPx(10), dpToPx(4), dpToPx(10), dpToPx(4));
            LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            tvStatus.setLayoutParams(badgeParams);

            boolean isFinished = "Selesai".equalsIgnoreCase(order.status);
            if (isFinished) {
                tvStatus.setBackgroundResource(R.drawable.bg_success_pill);
                tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_success));
            } else {
                tvStatus.setBackgroundResource(R.drawable.bg_gold_pill);
                tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent_crema_gold));
            }

            card.addView(tvTitle);
            card.addView(tvDetail);
            card.addView(tvStatus);

            LinearLayout actionRow = new LinearLayout(requireContext());
            actionRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            rowParams.topMargin = dpToPx(12);
            actionRow.setLayoutParams(rowParams);

            if (isAdmin && !isFinished) {
                AppCompatButton btnFinish = new AppCompatButton(requireContext());
                btnFinish.setText("Konfirmasi Selesai");
                btnFinish.setAllCaps(false);
                btnFinish.setTextSize(12f);
                btnFinish.setTypeface(null, android.graphics.Typeface.BOLD);
                btnFinish.setTextColor(ContextCompat.getColor(requireContext(), R.color.bg_espresso_roast));
                btnFinish.setBackgroundResource(R.drawable.bg_gold_button);
                LinearLayout.LayoutParams finishParams = new LinearLayout.LayoutParams(
                        0,
                        dpToPx(38),
                        1f
                );
                finishParams.setMarginEnd(dpToPx(8));
                btnFinish.setLayoutParams(finishParams);

                btnFinish.setOnClickListener(v -> {
                    order.status = "Selesai";
                    totalRevenue += order.price;
                    completedCount += 1;
                    updateRevenueDisplay();
                    renderOrders();
                    notifyDashboardSummary();
                    Log.d(TAG, "OrderFragment: Pesanan selesai -> " + order.coffeeName);
                    Toast.makeText(requireContext(), "Pesanan " + order.coffeeName + " selesai!", Toast.LENGTH_SHORT).show();
                });
                actionRow.addView(btnFinish);
            }

            AppCompatButton btnDelete = new AppCompatButton(requireContext());
            btnDelete.setText("Hapus");
            btnDelete.setAllCaps(false);
            btnDelete.setTextSize(12f);
            btnDelete.setTypeface(null, android.graphics.Typeface.BOLD);
            btnDelete.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_danger));
            btnDelete.setBackgroundResource(R.drawable.bg_danger_pill);
            LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                    (isAdmin && !isFinished) ? 0 : ViewGroup.LayoutParams.MATCH_PARENT,
                    dpToPx(38),
                    (isAdmin && !isFinished) ? 0.6f : 0f
            );
            btnDelete.setLayoutParams(deleteParams);

            final int indexToRemove = i;
            btnDelete.setOnClickListener(v -> {
                String removedName = orderList.get(indexToRemove).coffeeName;
                orderList.remove(indexToRemove);
                renderOrders();
                notifyDashboardSummary();
                Log.d(TAG, "OrderFragment: Pesanan dihapus -> " + removedName);
                Toast.makeText(requireContext(), removedName + " dihapus dari daftar pesanan", Toast.LENGTH_SHORT).show();
            });

            actionRow.addView(btnDelete);
            card.addView(actionRow);

            llOrderList.addView(card);
        }
    }

    private void updateRevenueDisplay() {
        tvRevenueTotal.setText(getTotalRevenueFormatted());
        tvRevenueCount.setText(completedCount + " Transaksi Selesai");
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}