package com.myapp.virtualtry;

/**
 * Basic garment catalog model for virtual try-on and variant selection.
 */
public class GarmentItem {
    private final int id;
    private final String name;
    private final String category;
    private final int imageResId;
    private final String imagePath;
    private final int[] colorResIds;
    private final String[] sizes;

    public GarmentItem(int id, String name, String category, int imageResId, int[] colorResIds, String[] sizes) {
        this(id, name, category, imageResId, null, colorResIds, sizes);
    }

    public GarmentItem(int id, String name, String category, int imageResId, String imagePath, int[] colorResIds, String[] sizes) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.imageResId = imageResId;
        this.imagePath = imagePath;
        this.colorResIds = colorResIds;
        this.sizes = sizes;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getImageResId() {
        return imageResId;
    }

    public String getImagePath() {
        return imagePath;
    }

    public int[] getColorResIds() {
        return colorResIds;
    }

    public String[] getSizes() {
        return sizes;
    }
}

