package com.myapp.virtualtry;

/**
 * User-selected garment variant details (size and color).
 */
public class GarmentVariant {
    private final int garmentId;
    private final String size;
    private final int colorResId;

    public GarmentVariant(int garmentId, String size, int colorResId) {
        this.garmentId = garmentId;
        this.size = size;
        this.colorResId = colorResId;
    }

    public int getGarmentId() {
        return garmentId;
    }

    public String getSize() {
        return size;
    }

    public int getColorResId() {
        return colorResId;
    }
}

