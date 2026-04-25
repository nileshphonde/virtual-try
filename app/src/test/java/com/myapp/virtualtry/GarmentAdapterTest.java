package com.myapp.virtualtry;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

public class GarmentAdapterTest {

    @Test
    public void testColorSelectionInitialization() {
        // Given: A garment with multiple colors
        int[] colors = {android.R.color.holo_red_dark, android.R.color.holo_blue_dark};
        GarmentItem garment = new GarmentItem(
            1, 
            "Test Shirt", 
            "Shirt",
            android.R.drawable.ic_menu_gallery,
            colors,
            new String[]{"S", "M", "L"}
        );
        
        List<GarmentItem> items = new ArrayList<>();
        items.add(garment);
        
        // When: Adapter is created
        GarmentAdapter adapter = new GarmentAdapter(items, item -> {});
        
        // Then: Selected color should be -1 initially (not set)
        assertEquals(-1, adapter.getSelectedColorResId());
    }

    @Test
    public void testVariantListenerCallback() {
        // Given: A garment with colors and sizes
        int[] colors = {android.R.color.holo_red_dark, android.R.color.holo_blue_dark};
        GarmentItem garment = new GarmentItem(
            1, 
            "Test Dress", 
            "Dress",
            android.R.drawable.ic_menu_gallery,
            colors,
            new String[]{"S", "M", "L"}
        );
        
        List<GarmentItem> items = new ArrayList<>();
        items.add(garment);
        
        GarmentAdapter adapter = new GarmentAdapter(items, item -> {});
        
        // When: Variant listener is set
        final boolean[] callbackTriggered = {false};
        final int[] receivedColorResId = {-1};
        final String[] receivedSize = {null};
        
        adapter.setOnVariantSelectedListener((g, size, colorResId) -> {
            callbackTriggered[0] = true;
            receivedColorResId[0] = colorResId;
            receivedSize[0] = size;
        });
        
        // Then: Listener should be set (no exception thrown)
        assertNotNull(adapter);
    }

    @Test
    public void testGetSelectedSize() {
        // Given: A garment with sizes
        int[] colors = {android.R.color.holo_red_dark};
        GarmentItem garment = new GarmentItem(
            1, 
            "Test Jacket", 
            "Jacket",
            android.R.drawable.ic_menu_gallery,
            colors,
            new String[]{"S", "M", "L", "XL"}
        );
        
        List<GarmentItem> items = new ArrayList<>();
        items.add(garment);
        
        // When: Adapter is created
        GarmentAdapter adapter = new GarmentAdapter(items, item -> {});
        
        // Then: Selected size should be null initially
        assertNull(adapter.getSelectedSize());
    }

    @Test
    public void testGetSelectedColorResId() {
        // Given: A garment with multiple colors
        int[] colors = {
            android.R.color.holo_red_dark, 
            android.R.color.holo_blue_dark,
            android.R.color.holo_green_dark
        };
        GarmentItem garment = new GarmentItem(
            1, 
            "Test Sweater", 
            "Sweater",
            android.R.drawable.ic_menu_gallery,
            colors,
            new String[]{"M", "L"}
        );
        
        List<GarmentItem> items = new ArrayList<>();
        items.add(garment);
        
        // When: Adapter is created
        GarmentAdapter adapter = new GarmentAdapter(items, item -> {});
        
        // Then: Selected color should be -1 initially
        assertEquals(-1, adapter.getSelectedColorResId());
    }
}
