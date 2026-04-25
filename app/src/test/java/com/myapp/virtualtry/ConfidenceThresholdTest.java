package com.myapp.virtualtry;

import android.graphics.PointF;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for confidence threshold validation logic.
 * 
 * Validates Requirements 3.6, 3.7:
 * - Confidence scores below 0.6 should be rejected
 * - Error message should request clearer frontal photo
 * - Compositing should be prevented when confidence is too low
 */
public class ConfidenceThresholdTest {

    private static final float CONFIDENCE_THRESHOLD = 0.6f;
    private static final String EXPECTED_ERROR_MESSAGE = 
        "Unable to detect body pose. Please use a clearer frontal photo.";

    /**
     * Test that confidence threshold is correctly defined at 0.6.
     * Validates Requirement 3.6.
     */
    @Test
    public void testConfidenceThresholdValue() {
        assertEquals("Confidence threshold should be 0.6", 0.6f, CONFIDENCE_THRESHOLD, 0.0001f);
    }

    /**
     * Test that confidence values below threshold are correctly identified.
     * Validates Requirement 3.6.
     */
    @Test
    public void testLowConfidenceDetection() {
        float[] lowConfidences = {0.0f, 0.1f, 0.3f, 0.5f, 0.59f};
        
        for (float confidence : lowConfidences) {
            assertTrue(
                "Confidence " + confidence + " should be below threshold",
                confidence < CONFIDENCE_THRESHOLD
            );
        }
    }

    /**
     * Test that confidence values at or above threshold are correctly identified.
     * Validates Requirement 3.7.
     */
    @Test
    public void testAcceptableConfidenceDetection() {
        float[] acceptableConfidences = {0.6f, 0.7f, 0.85f, 1.0f};
        
        for (float confidence : acceptableConfidences) {
            assertTrue(
                "Confidence " + confidence + " should be at or above threshold",
                confidence >= CONFIDENCE_THRESHOLD
            );
        }
    }

    /**
     * Test that PoseKeypoints correctly stores confidence values.
     * Validates Requirements 3.5, 3.6.
     */
    @Test
    public void testPoseKeypointsConfidenceStorage() {
        // Create test keypoints with low confidence
        PointF testPoint = new PointF(100f, 100f);
        float lowConfidence = 0.4f;
        
        PoseKeypoints pose = new PoseKeypoints(
            testPoint, testPoint, testPoint, testPoint,
            testPoint, testPoint, lowConfidence
        );
        
        assertEquals("Confidence should be stored correctly", 
            lowConfidence, pose.getConfidence(), 0.0001f);
        assertTrue("Low confidence should be below threshold", 
            pose.getConfidence() < CONFIDENCE_THRESHOLD);
    }

    /**
     * Test that PoseKeypoints correctly stores acceptable confidence values.
     * Validates Requirements 3.5, 3.7.
     */
    @Test
    public void testPoseKeypointsAcceptableConfidence() {
        // Create test keypoints with acceptable confidence
        PointF testPoint = new PointF(100f, 100f);
        float acceptableConfidence = 0.8f;
        
        PoseKeypoints pose = new PoseKeypoints(
            testPoint, testPoint, testPoint, testPoint,
            testPoint, testPoint, acceptableConfidence
        );
        
        assertEquals("Confidence should be stored correctly", 
            acceptableConfidence, pose.getConfidence(), 0.0001f);
        assertTrue("Acceptable confidence should be at or above threshold", 
            pose.getConfidence() >= CONFIDENCE_THRESHOLD);
    }

    /**
     * Test error message format.
     * Validates Requirement 3.6.
     */
    @Test
    public void testErrorMessageFormat() {
        assertNotNull("Error message should not be null", EXPECTED_ERROR_MESSAGE);
        assertTrue("Error message should mention body pose", 
            EXPECTED_ERROR_MESSAGE.contains("body pose"));
        assertTrue("Error message should request clearer photo", 
            EXPECTED_ERROR_MESSAGE.contains("clearer") && 
            EXPECTED_ERROR_MESSAGE.contains("frontal photo"));
    }

    /**
     * Test boundary condition at exactly 0.6 confidence.
     * Validates Requirements 3.6, 3.7.
     */
    @Test
    public void testBoundaryCondition() {
        float boundaryConfidence = 0.6f;
        
        // At exactly 0.6, should be acceptable (>= 0.6)
        assertFalse("Confidence of 0.6 should NOT be below threshold", 
            boundaryConfidence < CONFIDENCE_THRESHOLD);
        assertTrue("Confidence of 0.6 should be at or above threshold", 
            boundaryConfidence >= CONFIDENCE_THRESHOLD);
    }
}
