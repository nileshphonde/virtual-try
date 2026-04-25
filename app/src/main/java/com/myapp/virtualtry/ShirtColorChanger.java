package com.myapp.virtualtry;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PointF;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PointF;

public class ShirtColorChanger {

    public Bitmap changeColor(Bitmap input, Bitmap mask, int newColor, PoseKeypoints pose) {

        Bitmap output = input.copy(Bitmap.Config.ARGB_8888, true);

        int width = output.getWidth();
        int height = output.getHeight();

        if (mask == null) return output;

        float[] targetHsv = new float[3];
        Color.colorToHSV(newColor, targetHsv);

        PointF LS = pose.getLeftShoulder();
        PointF RS = pose.getRightShoulder();
        PointF LH = pose.getLeftHip();

        // shirt region (upper body only)
        int top = (int) Math.min(LS.y, RS.y);
        int bottom = (int) ((LS.y + LH.y) / 2); // STOP at mid torso (IMPORTANT FIX)

        int left = 0;
        int right = width;

        // clamp
        top = Math.max(0, Math.min(top, height - 1));
        bottom = Math.max(0, Math.min(bottom, height - 1));

        for (int y = top; y < bottom; y++) {
            for (int x = left; x < right; x++) {

                int maskPixel = mask.getPixel(x, y);

                // IMPORTANT: only person area
                if (Color.red(maskPixel) < 128) continue;

                int pixel = output.getPixel(x, y);

                float[] hsv = new float[3];
                Color.colorToHSV(pixel, hsv);

                // strong visible change
                hsv[0] = targetHsv[0];
                hsv[1] = 1.0f;
                hsv[2] = hsv[2] * 0.9f;

                output.setPixel(x, y, Color.HSVToColor(hsv));
            }
        }

        return output;
    }
}