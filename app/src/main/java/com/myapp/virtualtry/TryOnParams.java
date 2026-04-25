package com.myapp.virtualtry;

import android.graphics.Bitmap;

/**
 * Parameters used to synthesize a virtual try-on frame.
 */
public class TryOnParams {
    private final Bitmap userImage;
    private final GarmentItem garment;
    private final GarmentVariant variant;
    private final PoseKeypoints pose;
    private final float scale;
    private final float positionX;
    private final float rotation;

    public TryOnParams(
            Bitmap userImage,
            GarmentItem garment,
            GarmentVariant variant,
            PoseKeypoints pose,
            float scale,
            float positionX,
            float rotation
    ) {
        this.userImage = userImage;
        this.garment = garment;
        this.variant = variant;
        this.pose = pose;
        this.scale = scale;
        this.positionX = positionX;
        this.rotation = rotation;
    }

    public Bitmap getUserImage() {
        return userImage;
    }

    public GarmentItem getGarment() {
        return garment;
    }

    public GarmentVariant getVariant() {
        return variant;
    }

    public PoseKeypoints getPose() {
        return pose;
    }

    public float getScale() {
        return scale;
    }

    public float getPositionX() {
        return positionX;
    }

    public float getRotation() {
        return rotation;
    }
}

