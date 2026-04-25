package com.myapp.virtualtry;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;

/**
 * Composites a garment onto the user's photo with perspective warping and silhouette clipping.
 * Integrated with Selfie Segmentation for accurate placement.
 */

public class GarmentCompositor{

    private final Context appContext;
    private static final int MAX_GARMENT_DIM = 1200;

    public GarmentCompositor(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public Bitmap compose(Bitmap userBitmap, Bitmap clothBitmap,
                          PoseKeypoints pose, float scale, float rotation, float offsetX) {
        return compose(userBitmap, clothBitmap, null, pose, scale, rotation, offsetX, 0f);
    }

    public Bitmap compose(Bitmap userBitmap, Bitmap clothBitmap, Bitmap personMask,
                          PoseKeypoints pose, float scale, float rotation, float offsetX, float offsetY) {
        if (userBitmap == null || clothBitmap == null || pose == null) return null;

        // ── Step 1: Pre-process garment
        Bitmap garmentResized = resizeIfNeeded(clothBitmap, MAX_GARMENT_DIM);
        
        // Use a smarter background removal that handles various backgrounds
        Bitmap garmentNoBg = removeBackgroundSmart(garmentResized);
        
        // ── Step 2: Crop to actual content
        Rect contentBounds = findContentBounds(garmentNoBg);
        if (contentBounds.isEmpty()) {
            contentBounds = new Rect(0, 0, garmentNoBg.getWidth(), garmentNoBg.getHeight());
        }

        // ── Step 3: Calculate mapping (Image space coordinates)
        float lsx = pose.getLeftShoulder().x + offsetX;
        float lsy = pose.getLeftShoulder().y + offsetY;
        float rsx = pose.getRightShoulder().x + offsetX;
        float rsy = pose.getRightShoulder().y + offsetY;
        float lhx = pose.getLeftHip().x + offsetX;
        float lhy = pose.getLeftHip().y + offsetY;
        float rhx = pose.getRightHip().x + offsetX;
        float rhy = pose.getRightHip().y + offsetY;

        float imageW = userBitmap.getWidth();
        float imageH = userBitmap.getHeight();

        float shoulderSpan = Math.max(1f, Math.abs(rsx - lsx));
        float hipSpan = Math.max(1f, Math.abs(rhx - lhx));
        float shoulderY = (lsy + rsy) / 2f;
        float hipY = (lhy + rhy) / 2f;
        float torsoHeight = Math.max(1f, hipY - shoulderY);

        // Adjust scale based on user input
        float manualScale = clamp(scale, 0.5f, 2.0f);
        
        // Body is wider than skeletal joints. 1.5x span for better coverage.
        float destWidthTop = shoulderSpan * 1.5f * manualScale;
        float destWidthBottom = hipSpan * 1.5f * manualScale;

        // Shoulder slope alignment
        float shoulderSlope = rsy - lsy;

        float centerTopX = (lsx + rsx) / 2f;
        float centerBottomX = (lhx + rhx) / 2f;
        
        // Move neckline up to cover shirt collar area
        float topY = shoulderY - (torsoHeight * 0.25f);

        // Aspect ratio preserved height
        float garmentW = contentBounds.width();
        float garmentH = contentBounds.height();
        float garmentAspect = garmentH / Math.max(1f, garmentW);
        float destHeight = destWidthTop * garmentAspect;

        // Define destination quad for warping
        float topLeftX = centerTopX - (destWidthTop * 0.5f);
        float topRightX = centerTopX + (destWidthTop * 0.5f);
        float bottomLeftX = centerBottomX - (destWidthBottom * 0.5f);
        float bottomRightX = centerBottomX + (destWidthBottom * 0.5f);

        float topLeftY = topY - (shoulderSlope * 0.5f);
        float topRightY = topY + (shoulderSlope * 0.5f);
        
        float hipSlope = rhy - lhy;
        float bottomLeftY = topY + destHeight - (hipSlope * 0.2f);
        float bottomRightY = topY + destHeight + (hipSlope * 0.2f);

        // ── Step 4: Warp Construction
        float[] src = {
            contentBounds.left,  contentBounds.top,
            contentBounds.right, contentBounds.top,
            contentBounds.right, contentBounds.bottom,
            contentBounds.left,  contentBounds.bottom
        };

        float[] dst = {
            topLeftX,      topLeftY,
            topRightX,     topRightY,
            bottomRightX,  bottomRightY,
            bottomLeftX,   bottomLeftY
        };

        Matrix matrix = new Matrix();
        boolean ok = matrix.setPolyToPoly(src, 0, dst, 0, 4);
        if (!ok) {
            matrix.reset();
            matrix.postScale(destWidthTop / garmentW, destHeight / garmentH);
            matrix.postTranslate(topLeftX, topY);
        }

        if (Math.abs(rotation) > 0.1f) {
            matrix.postRotate(rotation, centerTopX, (topY + (topY + destHeight)) / 2f);
        }

        // ── Step 5: Rendering with Clipping
        Bitmap garmentLayer = Bitmap.createBitmap((int)imageW, (int)imageH, Bitmap.Config.ARGB_8888);
        Canvas layerCanvas = new Canvas(garmentLayer);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        
        // Draw warped garment to temp layer
        layerCanvas.drawBitmap(garmentNoBg, matrix, paint);

        // Clip the garment to the person's silhouette using the segmentation mask
        if (personMask != null) {
            Paint maskPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            maskPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
            
            // Scaled mask if necessary
            if (personMask.getWidth() != imageW || personMask.getHeight() != imageH) {
                Bitmap scaledMask = Bitmap.createScaledBitmap(personMask, (int)imageW, (int)imageH, true);
                layerCanvas.drawBitmap(scaledMask, 0, 0, maskPaint);
                scaledMask.recycle();
            } else {
                layerCanvas.drawBitmap(personMask, 0, 0, maskPaint);
            }
        }

        // ── Step 6: Final Composite
        Bitmap result = userBitmap.copy(Bitmap.Config.ARGB_8888, true);
        Canvas finalCanvas = new Canvas(result);
        finalCanvas.drawBitmap(garmentLayer, 0f, 0f, paint);

        garmentLayer.recycle();
        if (garmentResized != clothBitmap) garmentResized.recycle();
        garmentNoBg.recycle();
        
        return result;
    }

    private Rect findContentBounds(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int left = width, top = height, right = 0, bottom = 0;

        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);

        boolean found = false;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int p = pixels[y * width + x];
                if (((p >> 24) & 0xFF) > 20) {
                    if (x < left) left = x;
                    if (x > right) right = x;
                    if (y < top) top = y;
                    if (y > bottom) bottom = y;
                    found = true;
                }
            }
        }

        if (!found) return new Rect(0, 0, 0, 0);
        return new Rect(left, top, right + 1, bottom + 1);
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private Bitmap removeBackgroundSmart(Bitmap source) {
        int width = source.getWidth();
        int height = source.getHeight();
        Bitmap result = source.copy(Bitmap.Config.ARGB_8888, true);
        int[] pixels = new int[width * height];
        result.getPixels(pixels, 0, width, 0, 0, width, height);

        // Sample background from several points on the edges
        int[] bgSamples = {
            pixels[0], pixels[width - 1], 
            pixels[(height - 1) * width], pixels[width * height - 1],
            pixels[width / 2], pixels[width * (height - 1) + width / 2]
        };
        
        float threshold = 40f; 

        for (int bgColor : bgSamples) {
            int bgR = (bgColor >> 16) & 0xFF, bgG = (bgColor >> 8) & 0xFF, bgB = bgColor & 0xFF;

            for (int i = 0; i < pixels.length; i++) {
                int p = pixels[i];
                int alpha = (p >> 24) & 0xFF;
                if (alpha == 0) continue;

                int r = (p >> 16) & 0xFF, g = (p >> 8) & 0xFF, b = p & 0xFF;
                float dist = (float) Math.sqrt(Math.pow(r - bgR, 2) + Math.pow(g - bgG, 2) + Math.pow(b - bgB, 2));

                if (dist < threshold) {
                    pixels[i] = 0x00000000;
                }
            }
        }

        result.setPixels(pixels, 0, width, 0, 0, width, height);
        return result;
    }

    private Bitmap resizeIfNeeded(Bitmap src, int maxDim) {
        int w = src.getWidth(), h = src.getHeight();
        if (w <= maxDim && h <= maxDim) return src;
        float sf = (float) maxDim / Math.max(w, h);
        return Bitmap.createScaledBitmap(src, (int)(w * sf), (int)(h * sf), true);
    }
}

