package com.example.kopimandailingv2;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class WishlistFragment extends Fragment {

    private static class WishlistItem {
        String name;
        String origin;
        boolean isFavorite;
        boolean inStock;

        WishlistItem(String name, String origin, boolean isFavorite, boolean inStock) {
            this.name = name;
            this.origin = origin;
            this.isFavorite = isFavorite;
            this.inStock = inStock;
        }
    }

    private final List<WishlistItem> wishlist = new ArrayList<>();
    private LinearLayout llContainer;
    private boolean isAdmin = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wishlist, container, false);

        if (getArguments() != null) {
            String status = getArguments().getString(DashboardActivity.ARG_STATUS, "User");
            isAdmin = "Admin".equalsIgnoreCase(status);
        }

        llContainer = view.findViewById(R.id.ll_wishlist_container);

        if (wishlist.isEmpty()) {
            wishlist.add(new WishlistItem("Mandailing Aren Latte", "Biji Arabika Mandailing Natal", true, true));
            wishlist.add(new WishlistItem("V60 Mandailing Wine", "Fermentasi Wine Process", true, true));
            wishlist.add(new WishlistItem("Mandailing Cold Brew", "Single Origin Dark Roast", false, false));
        }

        renderWishlist();
        return view;
    }

    private void renderWishlist() {
        llContainer.removeAllViews();
        int paddingPx = dpToPx(16);
        int marginBottomPx = dpToPx(12);

        for (WishlistItem item : wishlist) {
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

            LinearLayout topRow = new LinearLayout(requireContext());
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout textCol = new LinearLayout(requireContext());
            textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            textCol.setOrientation(LinearLayout.VERTICAL);

            TextView tvName = new TextView(requireContext());
            tvName.setText(item.name);
            tvName.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_milk_white));
            tvName.setTextSize(15f);
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tvOrigin = new TextView(requireContext());
            tvOrigin.setText(item.origin);
            tvOrigin.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_latte_foam));
            tvOrigin.setTextSize(12f);

            TextView tvStock = new TextView(requireContext());
            tvStock.setText(item.inStock ? "Tersedia" : "Habis");
            tvStock.setTextSize(11f);
            tvStock.setTypeface(null, android.graphics.Typeface.BOLD);
            tvStock.setPadding(dpToPx(10), dpToPx(3), dpToPx(10), dpToPx(3));
            LinearLayout.LayoutParams stockParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            stockParams.topMargin = dpToPx(8);
            tvStock.setLayoutParams(stockParams);

            if (item.inStock) {
                tvStock.setBackgroundResource(R.drawable.bg_success_pill);
                tvStock.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_success));
            } else {
                tvStock.setBackgroundResource(R.drawable.bg_danger_status_pill);
                tvStock.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_danger));
            }

            textCol.addView(tvName);
            textCol.addView(tvOrigin);
            textCol.addView(tvStock);

            ImageButton btnFav = new ImageButton(requireContext());
            btnFav.setImageResource(item.isFavorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            btnFav.setColorFilter(ContextCompat.getColor(requireContext(), R.color.accent_crema_gold));
            btnFav.setBackgroundResource(R.drawable.bg_glass_input);
            btnFav.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
            btnFav.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(40), dpToPx(40)));
            btnFav.setOnClickListener(v -> {
                item.isFavorite = !item.isFavorite;
                renderWishlist();
                Toast.makeText(
                        requireContext(),
                        item.isFavorite ? item.name + " disimpan ke Favorit" : item.name + " dihapus dari Favorit",
                        Toast.LENGTH_SHORT
                ).show();
            });

            topRow.addView(textCol);
            topRow.addView(btnFav);
            card.addView(topRow);

            if (isAdmin) {
                AppCompatButton btnToggleStock = new AppCompatButton(requireContext());
                btnToggleStock.setText("Ubah Status Stok");
                btnToggleStock.setAllCaps(false);
                btnToggleStock.setTextSize(12f);
                btnToggleStock.setTypeface(null, android.graphics.Typeface.BOLD);
                btnToggleStock.setTextColor(ContextCompat.getColor(requireContext(), R.color.bg_espresso_roast));
                btnToggleStock.setBackgroundResource(R.drawable.bg_gold_button);
                LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dpToPx(38)
                );
                btnParams.topMargin = dpToPx(12);
                btnToggleStock.setLayoutParams(btnParams);

                btnToggleStock.setOnClickListener(v -> {
                    item.inStock = !item.inStock;
                    renderWishlist();
                    Toast.makeText(
                            requireContext(),
                            "Stok " + item.name + " diubah menjadi " + (item.inStock ? "Tersedia" : "Habis"),
                            Toast.LENGTH_SHORT
                    ).show();
                });

                card.addView(btnToggleStock);
            }

            llContainer.addView(card);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}