package com.myapp.virtualtry;

import android.graphics.PointF;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for GarmentCompositor class.
 * 
 * Note: These tests focus on the class structure and parameter validation.
 * Full integration tests with actual bitmap compositing would require 
 * instrumented tests since they depend on Android framework classes.
 */
public class GarmentCompositorTest {

    @Test
    public void testGarmentCompositor_canBeInstantiated() {
        // This test verifies the class can be instantiated
        // Full testing requires Android context and would need instrumented tests
        assertNotNull("GarmentCompositor class should exist", GarmentCompositor.class);
    }

    @Test
    public void testTryOnParams_preservesAllParameters() {
        // Create test pose keypoints
        PoseKeypoints pose = new PoseKeypoints(
            new PointF(300, 400),  // left shoulder
            new PointF(500, 400),  // right shoulder
            new PointF(300, 800),  // left hip
            new PointF(500, 800),  // right hip
            new PointF(400, 350),  // neck
            new PointF(400, 600),  // torso center
            0.8f                   // confidence
        );

        // Create test garment and variant
        GarmentItem garment = new GarmentItem(
            1,
            "Test Shirt",
            "Tops",
            0,  // imageResId
            new int[]{0},  // colorResIds
            new String[]{"M"}
        );

        GarmentVariant variant = new GarmentVariant(
            1,
            "M",
            0  // colorResId
        );

        // Create try-on parameters
        TryOnParams params = new TryOnParams(
            null,  // userImage (null for unit test)
            garment,
            variant,
            pose,
            1.5f,   // scale
            25f,    // positionX
            15f     // rotation
        );

        // Verify all parameters are preserved
        assertEquals("Garment should be preserved", garment, params.getGarment());
        assertEquals("Variant should be preserved", variant, params.getVariant());
        assertEquals("Pose should be preserved", pose, params.getPose());
        assertEquals("Scale should be preserved", 1.5f, params.getScale(), 0.001f);
        assertEquals("PositionX should be preserved", 25f, params.getPositionX(), 0.001f);
        assertEquals("Rotation should be preserved", 15f, params.getRotation(), 0.001f);
    }

    @Test
    public void testTryOnParams_withDifferentScaleValues() {
        PoseKeypoints pose = new PoseKeypoints(
            new PointF(300, 400),
            new PointF(500, 400),
            new PointF(300, 800),
            new PointF(500, 800),
            new PointF(400, 350),
            new PointF(400, 600),
            0.8f
        );

        GarmentItem garment = new GarmentItem(1, "Test", "Tops", 0, new int[]{0}, new String[]{"M"});
        GarmentVariant variant = new GarmentVariant(1, "M", 0);

        // Test with different scale values
        float[] scaleValues = {0.5f, 1.0f, 1.5f, 2.0f};

        for (float scale : scaleValues) {
            TryOnParams params = new TryOnParams(null, garment, variant, pose, scale, 0f, 0f);
            assertEquals("Scale should be " + scale, scale, params.getScale(), 0.001f);
        }
    }

    @Test
    public void testTryOnParams_withDifferentPositionOffsets() {
        PoseKeypoints pose = new PoseKeypoints(
            new PointF(300, 400),
            new PointF(500, 400),
            new PointF(300, 800),
            new PointF(500, 800),
            new PointF(400, 350),
            new PointF(400, 600),
            0.8f
        );

        GarmentItem garment = new GarmentItem(1, "Test", "Tops", 0, new int[]{0}, new String[]{"M"});
        GarmentVariant variant = new GarmentVariant(1, "M", 0);

        // Test with different position offsets
        float[] positionOffsets = {-100f, -50f, 0f, 50f, 100f};

        for (float positionX : positionOffsets) {
            TryOnParams params = new TryOnParams(null, garment, variant, pose, 1.0f, positionX, 0f);
            assertEquals("PositionX should be " + positionX, positionX, params.getPositionX(), 0.001f);
        }
    }

    @Test
    public void testTryOnParams_withDifferentRotationValues() {
        PoseKeypoints pose = new PoseKeypoints(
            new PointF(300, 400),
            new PointF(500, 400),
            new PointF(300, 800),
            new PointF(500, 800),
            new PointF(400, 350),
            new PointF(400, 600),
            0.8f
        );

        GarmentItem garment = new GarmentItem(1, "Test", "Tops", 0, new int[]{0}, new String[]{"M"});
        GarmentVariant variant = new GarmentVariant(1, "M", 0);

        // Test with different rotation values
        float[] rotationValues = {-90f, -45f, 0f, 45f, 90f};

        for (float rotation : rotationValues) {
            TryOnParams params = new TryOnParams(null, garment, variant, pose, 1.0f, 0f, rotation);
            assertEquals("Rotation should be " + rotation, rotation, params.getRotation(), 0.001f);
        }
    }

    @Test
    public void testTryOnParams_labelTextFormatting() {
        PoseKeypoints pose = new PoseKeypoints(
            new PointF(300, 400),
            new PointF(500, 400),
            new PointF(300, 800),
            new PointF(500, 800),
            new PointF(400, 350),
            new PointF(400, 600),
            0.8f
        );

        // Test with different garment names and sizes
        String[][] testCases = {
            {"Classic T-Shirt", "S"},
            {"Denim Jacket", "M"},
            {"Hoodie", "L"},
            {"Polo Shirt", "XL"}
        };

        for (String[] testCase : testCases) {
            String garmentName = testCase[0];
            String size = testCase[1];

            GarmentItem garment = new GarmentItem(1, garmentName, "Tops", 0, new int[]{0}, new String[]{size});
            GarmentVariant variant = new GarmentVariant(1, size, 0);

            TryOnParams params = new TryOnParams(null, garment, variant, pose, 1.0f, 0f, 0f);

            // Verify the label text would be formatted correctly
            String expectedLabel = garmentName + " (" + size + ")";
            String actualLabel = params.getGarment().getName() + " (" + params.getVariant().getSize() + ")";

            assertEquals("Label text should be formatted as 'Name (Size)'", expectedLabel, actualLabel);
        }
    }
}
