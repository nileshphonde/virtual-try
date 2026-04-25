package com.myapp.virtualtry;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.segmentation.Segmentation;
import com.google.mlkit.vision.segmentation.Segmenter;
import com.google.mlkit.vision.segmentation.SegmentationMask;
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions;

import java.nio.ByteBuffer;
import java.util.concurrent.TimeUnit;

/**
 * Uses ML Kit Selfie Segmentation to create a mask of the person in the photo.
 */
public class SelfieSegmentationEngine {

    private final Segmenter segmenter;
    private static final long TIMEOUT_MS = 5000L;

    public SelfieSegmentationEngine() {
        SelfieSegmenterOptions options =
                new SelfieSegmenterOptions.Builder()
                        .setDetectorMode(SelfieSegmenterOptions.SINGLE_IMAGE_MODE)
                        .build();
        segmenter = Segmentation.getClient(options);
    }

    /**
     * Generates a binary mask where the person is white (255) and background is black (0).
     */
    public Bitmap getPersonMask(Bitmap bitmap) {
        if (bitmap == null) return null;
        
        try {
            InputImage image = InputImage.fromBitmap(bitmap, 0);
            SegmentationMask mask = Tasks.await(segmenter.process(image), TIMEOUT_MS, TimeUnit.MILLISECONDS);

            int width = mask.getWidth();
            int height = mask.getHeight();
            ByteBuffer buffer = mask.getBuffer();
            
            Bitmap maskBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            int[] pixels = new int[width * height];
            
            buffer.rewind();
            for (int i = 0; i < width * height; i++) {
                float confidence = buffer.getFloat();
                // 0.5 threshold for person vs background
                if (confidence > 0.5f) {
                    pixels[i] = Color.WHITE;
                } else {
                    pixels[i] = Color.TRANSPARENT;
                }
            }
            
            maskBitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            return maskBitmap;
            
        } catch (Exception e) {
            return null;
        }
    }

    public void close() {
        segmenter.close();
    }
}
