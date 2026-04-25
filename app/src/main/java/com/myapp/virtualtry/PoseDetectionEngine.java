package com.myapp.virtualtry;

import android.graphics.Bitmap;
import android.graphics.PointF;

import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.pose.Pose;
import com.google.mlkit.vision.pose.PoseDetection;
import com.google.mlkit.vision.pose.PoseDetector;
import com.google.mlkit.vision.pose.PoseLandmark;
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions;

import java.util.concurrent.TimeUnit;

/** Free on-device pose estimator built on ML Kit Accurate Pose Detection. */
public class PoseDetectionEngine {

    public static final float MIN_CONFIDENCE = 0.6f;
    private static final long INFERENCE_TIMEOUT_MS = 5000L;

    private final PoseDetector detector;

    public PoseDetectionEngine() {
        AccuratePoseDetectorOptions options =
                new AccuratePoseDetectorOptions.Builder()
                        .setDetectorMode(AccuratePoseDetectorOptions.SINGLE_IMAGE_MODE)
                        .build();
        detector = PoseDetection.getClient(options);
    }

    // ── Public API ────────────────────────────────────────────────────────────

    public PoseKeypoints detectPose(Bitmap userBitmap) {
        if (userBitmap == null || userBitmap.getWidth() <= 0 || userBitmap.getHeight() <= 0) {
            return null;
        }
        try {
            InputImage image = InputImage.fromBitmap(userBitmap, 0);
            Pose pose = Tasks.await(detector.process(image), INFERENCE_TIMEOUT_MS, TimeUnit.MILLISECONDS);

            PoseLandmark leftShoulderLm = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER);
            PoseLandmark rightShoulderLm = pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER);
            PoseLandmark leftHipLm = pose.getPoseLandmark(PoseLandmark.LEFT_HIP);
            PoseLandmark rightHipLm = pose.getPoseLandmark(PoseLandmark.RIGHT_HIP);

            if (leftShoulderLm == null || rightShoulderLm == null || leftHipLm == null || rightHipLm == null) {
                return null;
            }

            PointF leftShoulder = leftShoulderLm.getPosition();
            PointF rightShoulder = rightShoulderLm.getPosition();
            PointF leftHip = leftHipLm.getPosition();
            PointF rightHip = rightHipLm.getPosition();

            PointF neck = midpoint(leftShoulder, rightShoulder);
            PointF hipCenter = midpoint(leftHip, rightHip);
            PointF torsoCenter = midpoint(neck, hipCenter);

            float confidence = averageLikelihood(leftShoulderLm, rightShoulderLm, leftHipLm, rightHipLm);

            return new PoseKeypoints(
                    leftShoulder,
                    rightShoulder,
                    leftHip,
                    rightHip,
                    neck,
                    torsoCenter,
                    confidence
            );
        } catch (Exception ignored) {
            return null;
        }
    }

    public void close() {
        detector.close();
    }

    private PointF midpoint(PointF a, PointF b) {
        return new PointF((a.x + b.x) / 2f, (a.y + b.y) / 2f);
    }

    private float averageLikelihood(PoseLandmark... landmarks) {
        if (landmarks == null || landmarks.length == 0) {
            return 0f;
        }
        float sum = 0f;
        for (PoseLandmark landmark : landmarks) {
            float v = landmark.getInFrameLikelihood();
            if (Float.isNaN(v) || v < 0f) {
                v = 0f;
            }
            sum += Math.min(1f, v);
        }
        return sum / landmarks.length;
    }
}
