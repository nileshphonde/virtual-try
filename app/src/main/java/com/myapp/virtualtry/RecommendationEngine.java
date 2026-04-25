package com.myapp.virtualtry;

import android.graphics.Bitmap;

import java.util.Locale;

/**
 * Produces simple fit and style recommendations from current try-on inputs.
 */
public class RecommendationEngine {

    public int calculateFitScore(PoseKeypoints pose, Bitmap clothBitmap) {
        if (pose == null || clothBitmap == null) {
            return 0;
        }

        int confidencePart = Math.round(Math.min(1f, Math.max(0f, pose.getConfidence())) * 70f);
        int resolutionPart = clothBitmap.getWidth() >= 700 && clothBitmap.getHeight() >= 700 ? 30 : 18;
        return Math.min(100, confidencePart + resolutionPart);
    }

    public String buildRecommendationLabel(int fitScore) {
        if (fitScore >= 85) {
            return "Best fit";
        }
        if (fitScore >= 70) {
            return "Good fit";
        }
        if (fitScore >= 50) {
            return "Try another size";
        }
        return "Needs clearer photos";
    }

    public String buildRecommendationMessage(int fitScore) {
        return String.format(Locale.US, "Fit score: %d/100 (%s)", fitScore, buildRecommendationLabel(fitScore));
    }
}

