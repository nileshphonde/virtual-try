package com.myapp.virtualtry;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Draws garment silhouettes onto a transparent-background bitmap.
 */
public class GarmentBitmapFactory {

    public static Bitmap generatePreview(GarmentItem item, int color) {
        return generate(item, color, 180, 230);
    }

    public static Bitmap generateFull(GarmentItem item, int color) {
        return generate(item, color, 600, 780);
    }

    public static Bitmap generate(GarmentItem item, int color, int width, int height) {
        // Use TRANSPARENT background instead of WHITE. 
        // This ensures the compositor correctly identifies the garment boundaries.
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(Color.TRANSPARENT);

        Canvas canvas = new Canvas(bitmap);
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(color);

        Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        edge.setStyle(Paint.Style.STROKE);
        edge.setColor(Color.argb(60, 0, 0, 0));
        edge.setStrokeWidth(Math.max(2f, width * 0.006f));

        Path path;
        switch (item.getImageResId()) {
            case 1:  path = jacketPath(width, height);  break;
            case 2:  path = dressPath(width, height);   break;
            default: path = shirtPath(width, height);   break;
        }

        canvas.drawPath(path, fill);
        canvas.drawPath(path, edge);

        addHighlight(canvas, path, width, height);

        return bitmap;
    }

    private static Path shirtPath(int w, int h) {
        Path p = new Path();
        p.moveTo(w * 0.36f, 0f);
        p.quadTo(w * 0.50f, h * 0.12f, w * 0.64f, 0f);
        p.lineTo(w * 0.88f, 0f);
        p.lineTo(w * 1.0f,  h * 0.28f);
        p.lineTo(w * 0.78f, h * 0.28f);
        p.lineTo(w * 0.85f, h);
        p.lineTo(w * 0.15f, h);
        p.lineTo(w * 0.22f, h * 0.28f);
        p.lineTo(w * 0.0f,  h * 0.28f);
        p.lineTo(w * 0.12f, 0f);
        p.close();
        return p;
    }

    private static Path jacketPath(int w, int h) {
        Path p = new Path();
        p.moveTo(w * 0.60f, 0f);
        p.lineTo(w * 0.90f, 0f);
        p.lineTo(w * 1.0f,  h * 0.30f);
        p.lineTo(w * 0.80f, h * 0.30f);
        p.lineTo(w * 0.87f, h);
        p.lineTo(w * 0.54f, h);
        p.lineTo(w * 0.54f, h * 0.42f);
        p.lineTo(w * 0.62f, h * 0.08f);
        p.lineTo(w * 0.38f, h * 0.08f);
        p.lineTo(w * 0.46f, h * 0.42f);
        p.lineTo(w * 0.46f, h);
        p.lineTo(w * 0.13f, h);
        p.lineTo(w * 0.20f, h * 0.30f);
        p.lineTo(w * 0.0f,  h * 0.30f);
        p.lineTo(w * 0.10f, 0f);
        p.lineTo(w * 0.40f, 0f);
        p.close();
        return p;
    }

    private static Path dressPath(int w, int h) {
        Path p = new Path();
        p.moveTo(w * 0.32f, 0f);
        p.quadTo(w * 0.50f, h * 0.10f, w * 0.68f, 0f);
        p.lineTo(w * 0.85f, 0f);
        p.lineTo(w * 0.78f, h * 0.22f);
        p.lineTo(w * 0.72f, h * 0.42f);
        p.lineTo(w * 0.95f, h);
        p.lineTo(w * 0.05f, h);
        p.lineTo(w * 0.28f, h * 0.42f);
        p.lineTo(w * 0.22f, h * 0.22f);
        p.lineTo(w * 0.15f, 0f);
        p.close();
        return p;
    }

    private static void addHighlight(Canvas canvas, Path path, int w, int h) {
        canvas.save();
        canvas.clipPath(path);
        Paint highlight = new Paint(Paint.ANTI_ALIAS_FLAG);
        highlight.setColor(Color.argb(45, 255, 255, 255));
        highlight.setStyle(Paint.Style.FILL);
        canvas.drawOval(new RectF(w * 0.15f, h * 0.04f, w * 0.55f, h * 0.28f), highlight);
        canvas.restore();
    }
}
