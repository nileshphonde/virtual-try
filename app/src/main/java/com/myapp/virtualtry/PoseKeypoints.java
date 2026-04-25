package com.myapp.virtualtry;

import android.graphics.PointF;

/**
 * Minimal body keypoints used by the compositor.
 */
public class PoseKeypoints {
    private final PointF leftShoulder;
    private final PointF rightShoulder;
    private final PointF leftHip;
    private final PointF rightHip;
    private final PointF neck;
    private final PointF torsoCenter;
    private final float confidence;

    public PoseKeypoints(
            PointF leftShoulder,
            PointF rightShoulder,
            PointF leftHip,
            PointF rightHip,
            PointF neck,
            PointF torsoCenter,
            float confidence
    ) {
        this.leftShoulder = leftShoulder;
        this.rightShoulder = rightShoulder;
        this.leftHip = leftHip;
        this.rightHip = rightHip;
        this.neck = neck;
        this.torsoCenter = torsoCenter;
        this.confidence = confidence;
    }

    public PointF getLeftShoulder() {
        return leftShoulder;
    }

    public PointF getRightShoulder() {
        return rightShoulder;
    }

    public PointF getLeftHip() {
        return leftHip;
    }

    public PointF getRightHip() {
        return rightHip;
    }

    public PointF getNeck() {
        return neck;
    }

    public PointF getTorsoCenter() {
        return torsoCenter;
    }

    public float getConfidence() {
        return confidence;
    }
}

