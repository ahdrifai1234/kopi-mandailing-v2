package com.example.kopimandailingv2;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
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

public class MemberFragment extends Fragment {

    private static class VoucherItem {
        String title;
        int costPoints;

        VoucherItem(String title, int costPoints) {
            this.title = title;
            this.costPoints = costPoints;
        }
    }

    private final List<VoucherItem> voucherList = new ArrayList<>();
    private TextView tvMemberPoints;
    private LinearLayout llVoucherList;
    private int pointsBalance = 1250;
    private boolean isAdmin = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_member, container, false);

        String username = "Ahmad Rifai";
        if (getArguments() != null) {
            username = getArguments().getString(DashboardActivity.ARG_USERNAME, "Ahmad Rifai");
            String status = getArguments().getString(DashboardActivity.ARG_STATUS, "User");
            isAdmin = "Admin".equalsIgnoreCase(status);
        }

        TextView tvMemberName = view.findViewById(R.id.tv_member_name);
        tvMemberPoints = view.findViewById(R.id.tv_member_points);
        LinearLayout llAdminRewardPanel = view.findViewById(R.id.ll_admin_reward_panel);
        AppCompatButton btnAdminAddPoints = view.findViewById(R.id.btn_admin_add_points);
        AppCompatButton btnAdminAddVoucher = view.findViewById(R.id.btn_admin_add_voucher);
        llVoucherList = view.findViewById(R.id.ll_voucher_list);

        tvMemberName.setText(username);
        updatePointsText();

        llAdminRewardPanel.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

        if (voucherList.isEmpty()) {
            voucherList.add(new VoucherItem("Gratis Upsize Minuman", 300));
            voucherList.add(new VoucherItem("Potongan Rp 15.000 All Menu", 500));
            voucherList.add(new VoucherItem("Gratis 1 Cup V60 Mandailing Wine", 800));
        }

        btnAdminAddPoints.setOnClickListener(v -> {
            pointsBalance += 200;
            updatePointsText();
            Toast.makeText(requireContext(), "+200 Mandailing Beans ditambahkan!", Toast.LENGTH_SHORT).show();
        });

        btnAdminAddVoucher.setOnClickListener(v -> showAddVoucherDialog());

        renderVouchers();
        return view;
    }

    private void updatePointsText() {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));
        tvMemberPoints.setText(formatter.format(pointsBalance) + " Mandailing Beans");
    }

    private void renderVouchers() {
        llVoucherList.removeAllViews();
        int paddingPx = dpToPx(16);
        int marginBottomPx = dpToPx(12);

        for (VoucherItem voucher : voucherList) {
            LinearLayout card = new LinearLayout(requireContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = marginBottomPx;
            card.setLayoutParams(params);
            card.setBackgroundResource(R.drawable.bg_liquid_glass);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);

            LinearLayout infoCol = new LinearLayout(requireContext());
            infoCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            infoCol.setOrientation(LinearLayout.VERTICAL);

            TextView tvTitle = new TextView(requireContext());
            tvTitle.setText(voucher.title);
            tvTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_milk_white));
            tvTitle.setTextSize(14f);
            tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tvCost = new TextView(requireContext());
            tvCost.setText(voucher.costPoints + " Poin");
            tvCost.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent_crema_gold));
            tvCost.setTextSize(12f);

            infoCol.addView(tvTitle);
            infoCol.addView(tvCost);

            AppCompatButton btnRedeem = new AppCompatButton(requireContext());
            btnRedeem.setText("Redeem");
            btnRedeem.setAllCaps(false);
            btnRedeem.setTextSize(12f);
            btnRedeem.setTypeface(null, android.graphics.Typeface.BOLD);
            btnRedeem.setTextColor(ContextCompat.getColor(requireContext(), R.color.bg_espresso_roast));
            btnRedeem.setBackgroundResource(R.drawable.bg_gold_button);
            btnRedeem.setPadding(dpToPx(14), 0, dpToPx(14), 0);
            btnRedeem.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dpToPx(38)));

            btnRedeem.setOnClickListener(v -> {
                if (pointsBalance >= voucher.costPoints) {
                    pointsBalance -= voucher.costPoints;
                    updatePointsText();
                    Toast.makeText(requireContext(), "Berhasil tukar: " + voucher.title, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Poin tidak mencukupi!", Toast.LENGTH_SHORT).show();
                }
            });

            card.addView(infoCol);
            card.addView(btnRedeem);
            llVoucherList.addView(card);
        }
    }

    private void showAddVoucherDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dpToPx(20), dpToPx(16), dpToPx(20), dpToPx(8));

        EditText etTitle = new EditText(requireContext());
        etTitle.setHint("Nama Voucher Promo");

        EditText etPoints = new EditText(requireContext());
        etPoints.setHint("Kebutuhan Poin (Contoh: 400)");
        etPoints.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        layout.addView(etTitle);
        layout.addView(etPoints);

        new AlertDialog.Builder(requireContext())
                .setTitle("Buat Voucher Promo")
                .setView(layout)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String pointsStr = etPoints.getText().toString().trim();
                    if (title.isEmpty() || pointsStr.isEmpty()) {
                        Toast.makeText(requireContext(), "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int cost = Integer.parseInt(pointsStr);
                    voucherList.add(0, new VoucherItem(title, cost));
                    renderVouchers();
                    Toast.makeText(requireContext(), "Voucher promo baru ditambahkan!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}