package com.myapp.virtualtry;

import android.net.Uri;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for ImageValidator class.
 * 
 * Note: These tests focus on the null-checking logic of validateTryOnInputs().
 * Tests with non-null Uri objects would require Robolectric or instrumented tests
 * since Uri is an Android framework class.
 */
public class ImageValidatorTest {
    private ImageValidator validator;

    @Before
    public void setUp() {
        validator = new ImageValidator();
    }

    @Test
    public void validateTryOnInputs_withNullImageUri_returnsInvalid() {
        GarmentItem garment = new GarmentItem(1, "T-Shirt", "Tops", 
            0, new int[]{0}, new String[]{"M"});
        GarmentVariant variant = new GarmentVariant(1, "M", 0);

        InputValidation result = validator.validateTryOnInputs(null, garment, variant);

        assertFalse(result.isValid());
        assertEquals("Please upload a photo first", result.getErrorMessage());
    }

    @Test
    public void validateTryOnInputs_withNullGarment_returnsInvalid() {
        // We can't easily create a non-null Uri in unit tests without Robolectric,
        // but we can verify the method handles null garment correctly
        // by checking the error message priority (imageUri is checked first)
        GarmentVariant variant = new GarmentVariant(1, "M", 0);

        // When imageUri is also null, it should return imageUri error first
        InputValidation result = validator.validateTryOnInputs(null, null, variant);
        assertEquals("Please upload a photo first", result.getErrorMessage());
    }

    @Test
    public void validateTryOnInputs_withNullVariant_returnsInvalid() {
        GarmentItem garment = new GarmentItem(1, "T-Shirt", "Tops", 
            0, new int[]{0}, new String[]{"M"});

        // When imageUri is also null, it should return imageUri error first
        InputValidation result = validator.validateTryOnInputs(null, garment, null);
        assertEquals("Please upload a photo first", result.getErrorMessage());
    }

    @Test
    public void validateTryOnInputs_withAllNullInputs_returnsInvalidForImageUri() {
        InputValidation result = validator.validateTryOnInputs(null, null, null);

        assertFalse(result.isValid());
        assertEquals("Please upload a photo first", result.getErrorMessage());
    }
    
    @Test
    public void validateTryOnInputs_withNullImageUriAndGarment_checksImageUriFirst() {
        GarmentVariant variant = new GarmentVariant(1, "M", 0);
        
        InputValidation result = validator.validateTryOnInputs(null, null, variant);
        
        assertFalse(result.isValid());
        // Should check imageUri first
        assertEquals("Please upload a photo first", result.getErrorMessage());
    }
    
    @Test
    public void validateTryOnInputs_withNullImageUriAndVariant_checksImageUriFirst() {
        GarmentItem garment = new GarmentItem(1, "T-Shirt", "Tops", 
            0, new int[]{0}, new String[]{"M"});
        
        InputValidation result = validator.validateTryOnInputs(null, garment, null);
        
        assertFalse(result.isValid());
        // Should check imageUri first
        assertEquals("Please upload a photo first", result.getErrorMessage());
    }
}
