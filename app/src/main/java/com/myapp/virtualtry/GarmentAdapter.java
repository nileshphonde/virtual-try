package com.myapp.virtualtry;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RecyclerView adapter for the garment catalog grid.
 * Features:
 *   – Dynamic color-swatch circles (click to recolour the preview)
 *   – Dynamic size chips (click to select size)
 *   – Selected card highlighted with primary border
 *   – Category filter via {@link #filterByCategory(String)}
 *   – Bitmap preview cache to avoid redundant redraws
 */
public class GarmentAdapter extends RecyclerView.Adapter<GarmentAdapter.ViewHolder> {

    // ── Interfaces ────────────────────────────────────────────────────────────

    public interface OnGarmentClickListener {
        void onGarmentClick(GarmentItem item);
    }

    public interface OnVariantSelectedListener {
        void onVariantSelected(GarmentItem garment, String size, int colorResId);
    }

    // ── Fields ────────────────────────────────────────────────────────────────

    private final List<GarmentItem> allItems;
    private final List<GarmentItem> filteredItems = new ArrayList<>();
    private final OnGarmentClickListener clickListener;
    private OnVariantSelectedListener variantSelectedListener;

    private int selectedItemId = -1;
    private final Map<Integer, Integer> selectedColorMap = new HashMap<>();  // itemId → colorResId
    private final Map<Integer, String>  selectedSizeMap  = new HashMap<>();  // itemId → size

    // For test-compatibility
    private String  selectedSize       = null;
    private int     selectedColorResId = -1;

    // Bitmap cache: key = "itemId_colorResId"
    private final Map<String, Bitmap> bitmapCache = new HashMap<>();

    // ── Constructor ───────────────────────────────────────────────────────────

    public GarmentAdapter(List<GarmentItem> items, OnGarmentClickListener clickListener) {
        this.allItems = new ArrayList<>(items);
        this.filteredItems.addAll(items);
        this.clickListener = clickListener;
        initDefaultSelections();
    }

    private void initDefaultSelections() {
        for (GarmentItem item : allItems) {
            if (item.getColorResIds().length > 0) {
                selectedColorMap.put(item.getId(), item.getColorResIds()[0]);
            }
            // Default size = "M" if present, otherwise first available
            String defaultSize = item.getSizes().length > 0 ? item.getSizes()[0] : null;
            for (String sz : item.getSizes()) {
                if ("M".equals(sz)) { defaultSize = sz; break; }
            }
            if (defaultSize != null) selectedSizeMap.put(item.getId(), defaultSize);
        }
    }

    // ── Public API ────────────────────────────────────────────────────────────

    public void setOnVariantSelectedListener(OnVariantSelectedListener listener) {
        this.variantSelectedListener = listener;
    }

    public String getSelectedSize() {
        return selectedSize;
    }

    public int getSelectedColorResId() {
        return selectedColorResId;
    }

    public List<GarmentItem> getItems() {
        return allItems;
    }

    /** Legacy method kept for tests. */
    public void selectVariant(GarmentItem garment, String size, int colorResId) {
        selectedSize = size;
        selectedColorResId = colorResId;
        if (variantSelectedListener != null) {
            variantSelectedListener.onVariantSelected(garment, size, colorResId);
        }
    }

    /** Legacy method kept for tests. */
    public void triggerGarmentClick(GarmentItem item) {
        if (clickListener != null) clickListener.onGarmentClick(item);
    }

    public void filterByCategory(String category) {
        filteredItems.clear();
        if (category == null || category.isEmpty() || "All".equals(category)) {
            filteredItems.addAll(allItems);
        } else {
            for (GarmentItem item : allItems) {
                if (category.equals(item.getCategory())) filteredItems.add(item);
            }
        }
        selectedItemId = -1;
        notifyDataSetChanged();
    }

    public void clearSelection() {
        selectedItemId = -1;
        selectedSize = null;
        selectedColorResId = -1;
        notifyDataSetChanged();
    }

    // ── RecyclerView.Adapter ──────────────────────────────────────────────────

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_garment_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GarmentItem item = filteredItems.get(position);
        Context ctx = holder.itemView.getContext();

        // ── Basic info
        holder.tvGarmentName.setText(item.getName());
        holder.tvGarmentCategory.setText(item.getCategory());

        // ── Garment preview (real photo from assets, fallback to generated silhouette)
        int colorResId = getColorForItem(item);
        bindPreview(holder, item, colorResId);

        // ── Color swatches
        bindColorSwatches(holder, item, ctx);

        // ── Size chips
        bindSizeChips(holder, item, ctx);

        // ── Selected card border
        boolean isSelected = (item.getId() == selectedItemId);
        holder.cardGarment.setStrokeColor(isSelected
                ? ContextCompat.getColor(ctx, R.color.primary)
                : ContextCompat.getColor(ctx, R.color.divider));
        holder.cardGarment.setStrokeWidth(isSelected ? dpToPx(ctx, 2) : dpToPx(ctx, 1));

        // ── Select button
        holder.btnSelectGarment.setText(isSelected
                ? R.string.btn_selected_garment
                : R.string.btn_select_garment);
        holder.btnSelectGarment.setOnClickListener(v -> handleSelectClick(holder, item, ctx));

        // Card tap also selects
        holder.cardGarment.setOnClickListener(v -> handleSelectClick(holder, item, ctx));
    }

    @Override
    public int getItemCount() {
        return filteredItems.size();
    }

    // ── Bind helpers ──────────────────────────────────────────────────────────

    private void bindColorSwatches(ViewHolder holder, GarmentItem item, Context ctx) {
        holder.llColorSwatches.removeAllViews();
        int currentColor = getColorForItem(item);
        for (int cResId : item.getColorResIds()) {
            View swatch = createSwatch(ctx, cResId, cResId == currentColor);
            swatch.setOnClickListener(v -> {
                selectedColorMap.put(item.getId(), cResId);
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_ID) notifyItemChanged(pos);
            });
            holder.llColorSwatches.addView(swatch);
        }
    }

    private void bindSizeChips(ViewHolder holder, GarmentItem item, Context ctx) {
        holder.llSizeChips.removeAllViews();
        String currentSize = getSizeForItem(item);
        for (String size : item.getSizes()) {
            TextView chip = createSizeChip(ctx, size, size.equals(currentSize));
            chip.setOnClickListener(v -> {
                selectedSizeMap.put(item.getId(), size);
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_ID) notifyItemChanged(pos);
            });
            holder.llSizeChips.addView(chip);
        }
    }

    private void bindPreview(ViewHolder holder, GarmentItem item, int colorResId) {
        Context ctx = holder.itemView.getContext();
        String assetPath = item.getImagePath();
        if (assetPath == null || assetPath.isEmpty()) {
            holder.ivGarmentPreview.setImageBitmap(getPreviewBitmap(ctx, item, colorResId));
            return;
        }

        String tag = item.getId() + "_" + assetPath;
        holder.ivGarmentPreview.setTag(tag);
        holder.ivGarmentPreview.setImageBitmap(getPreviewBitmap(ctx, item, colorResId));

        GarmentImageRepository.loadBitmapAsync(ctx, assetPath, 220, 300, bitmap -> {
            if (bitmap != null && tag.equals(holder.ivGarmentPreview.getTag())) {
                holder.ivGarmentPreview.setImageBitmap(bitmap);
            }
        });
    }

    private void handleSelectClick(ViewHolder holder, GarmentItem item, Context ctx) {
        int pos = holder.getAdapterPosition();
        if (pos == RecyclerView.NO_ID) return;
        selectedItemId = item.getId();

        String size    = getSizeForItem(item);
        int    colorId = getColorForItem(item);

        // Update test-compatible fields
        selectedSize       = size;
        selectedColorResId = colorId;

        if (variantSelectedListener != null) {
            variantSelectedListener.onVariantSelected(item, size, colorId);
        }
        if (clickListener != null) clickListener.onGarmentClick(item);

        notifyDataSetChanged();
    }

    // ── View factories ────────────────────────────────────────────────────────

    private View createSwatch(Context ctx, int colorResId, boolean isSelected) {
        View v = new View(ctx);
        int size = dpToPx(ctx, 20);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.setMargins(dpToPx(ctx, 2), 0, dpToPx(ctx, 2), 0);
        v.setLayoutParams(lp);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(ContextCompat.getColor(ctx, colorResId));
        if (isSelected) d.setStroke(dpToPx(ctx, 2), Color.WHITE);
        else            d.setStroke(dpToPx(ctx, 1), Color.argb(80, 255, 255, 255));
        v.setBackground(d);
        return v;
    }

    private TextView createSizeChip(Context ctx, String size, boolean isSelected) {
        TextView tv = new TextView(ctx);
        tv.setText(size);
        tv.setTextSize(9.5f);
        int hPad = dpToPx(ctx, 7), vPad = dpToPx(ctx, 2);
        tv.setPadding(hPad, vPad, hPad, vPad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dpToPx(ctx, 2), 0, dpToPx(ctx, 2), 0);
        tv.setLayoutParams(lp);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dpToPx(ctx, 5));
        if (isSelected) {
            bg.setColor(ContextCompat.getColor(ctx, R.color.primary));
            tv.setTextColor(Color.WHITE);
        } else {
            bg.setColor(Color.TRANSPARENT);
            bg.setStroke(dpToPx(ctx, 1), ContextCompat.getColor(ctx, R.color.divider));
            tv.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary));
        }
        tv.setBackground(bg);
        return tv;
    }

    // ── Bitmap cache ──────────────────────────────────────────────────────────

    private Bitmap getPreviewBitmap(Context ctx, GarmentItem item, int colorResId) {
        String key = item.getId() + "_" + colorResId;
        if (!bitmapCache.containsKey(key)) {
            int color = ContextCompat.getColor(ctx, colorResId != 0 ? colorResId : R.color.swatch_white);
            bitmapCache.put(key, GarmentBitmapFactory.generatePreview(item, color));
        }
        return bitmapCache.get(key);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    private int getColorForItem(GarmentItem item) {
        Integer c = selectedColorMap.get(item.getId());
        return (c != null) ? c : (item.getColorResIds().length > 0 ? item.getColorResIds()[0] : 0);
    }

    private String getSizeForItem(GarmentItem item) {
        String s = selectedSizeMap.get(item.getId());
        return (s != null) ? s : (item.getSizes().length > 0 ? item.getSizes()[0] : "M");
    }

    private static int dpToPx(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView cardGarment;
        final ImageView        ivGarmentPreview;
        final TextView         tvGarmentName;
        final TextView         tvGarmentCategory;
        final LinearLayout     llColorSwatches;
        final LinearLayout     llSizeChips;
        final MaterialButton   btnSelectGarment;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardGarment       = itemView.findViewById(R.id.card_garment);
            ivGarmentPreview  = itemView.findViewById(R.id.iv_garment_preview);
            tvGarmentName     = itemView.findViewById(R.id.tv_garment_name);
            tvGarmentCategory = itemView.findViewById(R.id.tv_garment_category);
            llColorSwatches   = itemView.findViewById(R.id.ll_color_swatches);
            llSizeChips       = itemView.findViewById(R.id.ll_size_chips);
            btnSelectGarment  = itemView.findViewById(R.id.btn_select_garment);
        }
    }
}
