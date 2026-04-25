package com.myapp.virtualtry;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Loads garment photos from assets and caches them in memory.
 */
public class GarmentImageRepository {

    public interface BitmapCallback {
        void onBitmapReady(@Nullable Bitmap bitmap);
    }

    private static final Map<String, Bitmap> CACHE = new ConcurrentHashMap<>();
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private GarmentImageRepository() {
    }

    public static void loadBitmapAsync(Context context, String assetPath, int reqW, int reqH, BitmapCallback callback) {
        if (TextUtils.isEmpty(assetPath)) {
            callback.onBitmapReady(null);
            return;
        }

        String key = assetPath + "_" + reqW + "x" + reqH;
        Bitmap cached = CACHE.get(key);
        if (cached != null && !cached.isRecycled()) {
            callback.onBitmapReady(cached);
            return;
        }

        EXECUTOR.execute(() -> {
            Bitmap decoded = decodeAsset(context, assetPath, reqW, reqH);
            if (decoded != null) {
                CACHE.put(key, decoded);
            }
            MAIN.post(() -> callback.onBitmapReady(decoded));
        });
    }

    @Nullable
    public static Bitmap loadBitmapSync(Context context, String assetPath, int reqW, int reqH) {
        if (TextUtils.isEmpty(assetPath)) {
            return null;
        }

        String key = assetPath + "_" + reqW + "x" + reqH;
        Bitmap cached = CACHE.get(key);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }

        Bitmap decoded = decodeAsset(context, assetPath, reqW, reqH);
        if (decoded != null) {
            CACHE.put(key, decoded);
        }
        return decoded;
    }

    @Nullable
    private static Bitmap decodeAsset(Context context, String assetPath, int reqW, int reqH) {
        try (InputStream is = context.getAssets().open(assetPath)) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(is, null, options);

            int sample = 1;
            while ((options.outWidth / sample) > reqW * 2 || (options.outHeight / sample) > reqH * 2) {
                sample *= 2;
            }

            try (InputStream is2 = context.getAssets().open(assetPath)) {
                BitmapFactory.Options decodeOptions = new BitmapFactory.Options();
                decodeOptions.inSampleSize = Math.max(1, sample);
                return BitmapFactory.decodeStream(is2, null, decodeOptions);
            }
        } catch (Exception ignored) {
            return null;
        }
    }
}

