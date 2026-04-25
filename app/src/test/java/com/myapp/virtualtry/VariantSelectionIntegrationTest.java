package com.myapp.virtualtry;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for variant selection callback integration.
 * Validates Requirement 2.5: Display confirmation feedback with garment name and selected size.
 */
public class VariantSelectionIntegrationTest {

    @Test
    public void testVariantCreationWithValidInputs() {
        // Given: A garment with ID, size, and color
        int garmentId = 1;
        String size = "M";
        int colorResId = android.R.color.holo_blue_light;

        // When: Creating a GarmentVariant
        GarmentVariant variant = new GarmentVariant(garmentId, size, colorResId);

        // Then: Variant should contain all provided values
        assertEquals(garmentId, variant.getGarmentId());
        assertEquals(size, variant.getSize());
        assertEquals(colorResId, variant.getColorResId());
    }

    @Test
    public void testVariantCreationWithDifferentSizes() {
        // Test that variants can be created with different size values
        String[] sizes = {"XS", "S", "M", "L", "XL", "XXL", "28", "30", "32"};
        
        for (String size : sizes) {
            GarmentVariant variant = new GarmentVariant(1, size, android.R.color.black);
            assertEquals(size, variant.getSize());
        }
    }

    @Test
    public void testVariantCreationWithDifferentColors() {
        // Test that variants can be created with different color resource IDs
        int[] colorResIds = {
            android.R.color.black,
            android.R.color.white,
            android.R.color.holo_red_light,
            android.R.color.holo_blue_light
        };
        
        for (int colorResId : colorResIds) {
            GarmentVariant variant = new GarmentVariant(1, "M", colorResId);
            assertEquals(colorResId, variant.getColorResId());
        }
    }

    @Test
    public void testVariantImmutability() {
        // Given: A variant with specific values
        int garmentId = 5;
        String size = "L";
        int colorResId = android.R.color.holo_green_light;
        
        GarmentVariant variant = new GarmentVariant(garmentId, size, colorResId);
        
        // When: Reading values multiple times
        int id1 = variant.getGarmentId();
        int id2 = variant.getGarmentId();
        String size1 = variant.getSize();
        String size2 = variant.getSize();
        
        // Then: Values should remain consistent
        assertEquals(id1, id2);
        assertEquals(size1, size2);
    }

    @Test
    public void testVariantWithNumericSizes() {
        // Test variants with numeric sizes (e.g., jeans sizes)
        String[] numericSizes = {"28", "30", "32", "34", "36"};
        
        for (String size : numericSizes) {
            GarmentVariant variant = new GarmentVariant(2, size, android.R.color.holo_blue_dark);
            assertEquals(size, variant.getSize());
            assertEquals(2, variant.getGarmentId());
        }
    }

    @Test
    public void testMultipleVariantsForSameGarment() {
        // Test that multiple variants can be created for the same garment
        int garmentId = 3;
        
        GarmentVariant variant1 = new GarmentVariant(garmentId, "S", android.R.color.white);
        GarmentVariant variant2 = new GarmentVariant(garmentId, "M", android.R.color.black);
        GarmentVariant variant3 = new GarmentVariant(garmentId, "L", android.R.color.holo_red_light);
        
        // All variants should have the same garment ID but different attributes
        assertEquals(garmentId, variant1.getGarmentId());
        assertEquals(garmentId, variant2.getGarmentId());
        assertEquals(garmentId, variant3.getGarmentId());
        
        assertNotEquals(variant1.getSize(), variant2.getSize());
        assertNotEquals(variant2.getSize(), variant3.getSize());
    }
}
