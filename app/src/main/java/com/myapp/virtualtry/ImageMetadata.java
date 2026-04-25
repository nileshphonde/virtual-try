package com.myapp.virtualtry;

public class ImageMetadata {
    private final int width;
    private final int height;
    private final String mimeType;
    private final long fileSizeBytes;
    private final float aspectRatio;

    public ImageMetadata(int width, int height, String mimeType, long fileSizeBytes) {
        this.width = width;
        this.height = height;
        this.mimeType = mimeType;
        this.fileSizeBytes = fileSizeBytes;
        this.aspectRatio = (float) width / height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public String getMimeType() {
        return mimeType;
    }

    public long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public float getAspectRatio() {
        return aspectRatio;
    }
}
