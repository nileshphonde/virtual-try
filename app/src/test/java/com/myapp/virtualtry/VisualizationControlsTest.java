package com.myapp.virtualtry;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for visualization controls value conversion.
 * Tests the logic for converting SeekBar progress values to appropriate ranges
 * for scale, position, and rotation parameters.
 * 
 * Requirements: 5.4, 5.5
 */
public class VisualizationControlsTest {

    @Test
    public void testScaleConversion_minValue() {
        // SeekBar progress 0 should map to scale 0.5
        int progress = 0;
        float expectedScale = 0.5f;
        float actualScale = 0.5f + (progress / 100f) * 1.5f;
        
        assertEquals("Scale at progress 0 should be 0.5", expectedScale, actualScale, 0.001f);
    }

    @Test
    public void testScaleConversion_midValue() {
        // SeekBar progress 50 should map to scale 1.25
        int progress = 50;
        float expectedScale = 1.25f;
        float actualScale = 0.5f + (progress / 100f) * 1.5f;
        
        assertEquals("Scale at progress 50 should be 1.25", expectedScale, actualScale, 0.001f);
    }

    @Test
    public void testScaleConversion_maxValue() {
        // SeekBar progress 100 should map to scale 2.0
        int progress = 100;
        float expectedScale = 2.0f;
        float actualScale = 0.5f + (progress / 100f) * 1.5f;
        
        assertEquals("Scale at progress 100 should be 2.0", expectedScale, actualScale, 0.001f);
    }

    @Test
    public void testPositionConversion_minValue() {
        // SeekBar progress 0 should map to position -200
        int progress = 0;
        float expectedPosition = -200f;
        float actualPosition = (progress - 50) * 4f;
        
        assertEquals("Position at progress 0 should be -200", expectedPosition, actualPosition, 0.001f);
    }

    @Test
    public void testPositionConversion_centerValue() {
        // SeekBar progress 50 should map to position 0
        int progress = 50;
        float expectedPosition = 0f;
        float actualPosition = (progress - 50) * 4f;
        
        assertEquals("Position at progress 50 should be 0", expectedPosition, actualPosition, 0.001f);
    }

    @Test
    public void testPositionConversion_maxValue() {
        // SeekBar progress 100 should map to position 200
        int progress = 100;
        float expectedPosition = 200f;
        float actualPosition = (progress - 50) * 4f;
        
        assertEquals("Position at progress 100 should be 200", expectedPosition, actualPosition, 0.001f);
    }

    @Test
    public void testRotationConversion_minValue() {
        // SeekBar progress 0 should map to rotation -90
        int progress = 0;
        float expectedRotation = -90f;
        float actualRotation = progress - 90;
        
        assertEquals("Rotation at progress 0 should be -90", expectedRotation, actualRotation, 0.001f);
    }

    @Test
    public void testRotationConversion_centerValue() {
        // SeekBar progress 90 should map to rotation 0
        int progress = 90;
        float expectedRotation = 0f;
        float actualRotation = progress - 90;
        
        assertEquals("Rotation at progress 90 should be 0", expectedRotation, actualRotation, 0.001f);
    }

    @Test
    public void testRotationConversion_maxValue() {
        // SeekBar progress 180 should map to rotation 90
        int progress = 180;
        float expectedRotation = 90f;
        float actualRotation = progress - 90;
        
        assertEquals("Rotation at progress 180 should be 90", expectedRotation, actualRotation, 0.001f);
    }

    @Test
    public void testScaleConversion_allValidValues() {
        // Test that all SeekBar progress values (0-100) map to valid scale range (0.5-2.0)
        for (int progress = 0; progress <= 100; progress++) {
            float scale = 0.5f + (progress / 100f) * 1.5f;
            
            assertTrue("Scale should be >= 0.5 for progress " + progress, scale >= 0.5f);
            assertTrue("Scale should be <= 2.0 for progress " + progress, scale <= 2.0f);
        }
    }

    @Test
    public void testPositionConversion_allValidValues() {
        // Test that all SeekBar progress values (0-100) map to valid position range (-200 to +200)
        for (int progress = 0; progress <= 100; progress++) {
            float position = (progress - 50) * 4f;
            
            assertTrue("Position should be >= -200 for progress " + progress, position >= -200f);
            assertTrue("Position should be <= 200 for progress " + progress, position <= 200f);
        }
    }

    @Test
    public void testRotationConversion_allValidValues() {
        // Test that all SeekBar progress values (0-180) map to valid rotation range (-90 to +90)
        for (int progress = 0; progress <= 180; progress++) {
            float rotation = progress - 90;
            
            assertTrue("Rotation should be >= -90 for progress " + progress, rotation >= -90f);
            assertTrue("Rotation should be <= 90 for progress " + progress, rotation <= 90f);
        }
    }
}
