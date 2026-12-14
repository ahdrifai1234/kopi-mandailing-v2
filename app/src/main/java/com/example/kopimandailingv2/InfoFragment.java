package com.example.kopimandailingv2;

import android.app.AlertDialog;
import android.os.Bundle;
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
import androidx.fragment.app.Fragment;

public class InfoFragment extends Fragment {

    private TextView tvStoreAddress;
    private TextView tvStoreHours;
    private TextView tvStoreFacilities;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_info, container, false);

        boolean isAdmin = false;
        if (getArguments() != null) {
            String status = getArguments().getString(DashboardActivity.ARG_STATUS, "User");
            isAdmin = "Admin".equalsIgnoreCase(status);
        }

        tvStoreAddress = view.findViewById(R.id.tv_store_address);
        tvStoreHours = view.findViewById(R.id.tv_store_hours);
        tvStoreFacilities = view.findViewById(R.id.tv_store_facilities);
        TextView tvRestrictionNote = view.findViewById(R.id.tv_user_restriction_note);
        AppCompatButton btnAdminEditStore = view.findViewById(R.id.btn_admin_edit_store);

        if (isAdmin) {
            tvRestrictionNote.setVisibility(View.GONE);
            btnAdminEditStore.setVisibility(View.VISIBLE);
        } else {
            tvRestrictionNote.setVisibility(View.VISIBLE);
            btnAdminEditStore.setVisibility(View.GONE);
        }

        btnAdminEditStore.setOnClickListener(v -> showEditStoreDialog());
        return view;
    }

    private void showEditStoreDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);

        EditText etAddress = new EditText(requireContext());
        etAddress.setHint("Alamat Kedai");
        etAddress.setText(tvStoreAddress.getText().toString());

        EditText etHours = new EditText(requireContext());
        etHours.setHint("Jam Operasional");
        etHours.setText(tvStoreHours.getText().toString());

        EditText etFacilities = new EditText(requireContext());
        etFacilities.setHint("Fasilitas Kedai");
        etFacilities.setText(tvStoreFacilities.getText().toString());

        layout.addView(etAddress);
        layout.addView(etHours);
        layout.addView(etFacilities);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Jam Buka & Info Kedai")
                .setView(layout)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String newAddress = etAddress.getText().toString().trim();
                    String newHours = etHours.getText().toString().trim();
                    String newFacilities = etFacilities.getText().toString().trim();

                    if (!newAddress.isEmpty()) {
                        tvStoreAddress.setText(newAddress);
                    }
                    if (!newHours.isEmpty()) {
                        tvStoreHours.setText(newHours);
                    }
                    if (!newFacilities.isEmpty()) {
                        tvStoreFacilities.setText(newFacilities);
                    }
                    Toast.makeText(requireContext(), "Informasi kedai berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}