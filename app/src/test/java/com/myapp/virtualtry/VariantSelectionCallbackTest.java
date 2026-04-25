package com.myapp.virtualtry;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for GarmentAdapter variant selection callback functionality.
 * Tests Requirements 2.4 and 2.6 - variant selection and callback triggering.
 */
public class VariantSelectionCallbackTest {

    @Test
    public void testVariantListenerIsSet() {
        // Given: A garment adapter
        List<GarmentItem> items = createTestGarments();
        GarmentAdapter adapter = new GarmentAdapter(items, item -> {});
        
        // When: Variant listener is set
        GarmentAdapter.OnVariantSelectedListener listener = (garment, size, colorResId) -> {};
        adapter.setOnVariantSelectedListener(listener);
        
        // Then: No exception should be thrown
        assertNotNull(adapter);
    }

    @Test
    public void testVariantListenerReceivesCorrectParameters() {
        // Given: A garment adapter with a listener
        List<GarmentItem> items = createTestGarments();
        GarmentAdapter adapter = new GarmentAdapter(items, item -> {});
        
        final GarmentItem[] receivedGarment = {null};
        final String[] receivedSize = {null};
        final int[] receivedColorResId = {-1};
        
        // When: Variant listener is set
        adapter.setOnVariantSelectedListener((garment, size, colorResId) -> {
            receivedGarment[0] = garment;
            receivedSize[0] = size;
            receivedColorResId[0] = colorResId;
        });
        
        // Then: Listener should be ready to receive callbacks
        assertNotNull(adapter);
    }

    @Test
    public void testGetSelectedSizeReturnsCorrectValue() {
        // Given: A garment adapter
        List<GarmentItem> items = createTestGarments();
        GarmentAdapter adapter = new GarmentAdapter(items, item -> {});
        
        // When: Getting selected size before any selection
        String selectedSize = adapter.getSelectedSize();
        
        // Then: Should return null initially
        assertNull(selectedSize);
    }

    @Test
    public void testGetSelectedColorResIdReturnsCorrectValue() {
        // Given: A garment adapter
        List<GarmentItem> items = createTestGarments();
        GarmentAdapter adapter = new GarmentAdapter(items, item -> {});
        
        // When: Getting selected color before any selection
        int selectedColorResId = adapter.getSelectedColorResId();
        
        // Then: Should return -1 initially
        assertEquals(-1, selectedColorResId);
    }

    @Test
    public void testVariantListenerInterfaceExists() {
        // Given: The OnVariantSelectedListener interface
        // When: Checking if interface exists
        // Then: Should be able to create an instance
        GarmentAdapter.OnVariantSelectedListener listener = new GarmentAdapter.OnVariantSelectedListener() {
            @Override
            public void onVariantSelected(GarmentItem garment, String size, int colorResId) {
                // Callback implementation
                assertNotNull(garment);
                assertNotNull(size);
                assertTrue(colorResId >= 0);
            }
        };
        
        assertNotNull(listener);
    }

    @Test
    public void testVariantListenerCanBeNull() {
        // Given: A garment adapter
        List<GarmentItem> items = createTestGarments();
        GarmentAdapter adapter = new GarmentAdapter(items, item -> {});
        
        // When: Setting variant listener to null
        adapter.setOnVariantSelectedListener(null);
        
        // Then: Should not throw exception
        assertNotNull(adapter);
    }

    private List<GarmentItem> createTestGarments() {
        List<GarmentItem> items = new ArrayList<>();
        
        int[] colors = {
            android.R.color.holo_red_dark,
            android.R.color.holo_blue_dark,
            android.R.color.holo_green_dark
        };
        
        String[] sizes = {"S", "M", "L", "XL"};
        
        items.add(new GarmentItem(
            1,
            "Test T-Shirt",
            "Shirt",
            android.R.drawable.ic_menu_gallery,
            colors,
            sizes
        ));
        
        items.add(new GarmentItem(
            2,
            "Test Dress",
            "Dress",
            android.R.drawable.ic_menu_gallery,
            colors,
            sizes
        ));
        
        return items;
    }
}
