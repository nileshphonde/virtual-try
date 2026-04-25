package com.myapp.virtualtry;

import java.util.Arrays;
import java.util.List;

/**
 * Static catalog of demo garment items.
 * imageResId is repurposed as shape type:  0=shirt  1=jacket  2=dress
 */
public class GarmentCatalog {

    public static List<GarmentItem> getItems() {
        return Arrays.asList(

            // ── Tops ──────────────────────────────────────────────────────────
            new GarmentItem(1, "Classic T-Shirt", "Tops", 0, "garments/classic_tshirt.jpg",
                new int[]{R.color.swatch_white, R.color.swatch_black,
                          R.color.swatch_navy,  R.color.swatch_red},
                new String[]{"XS", "S", "M", "L", "XL"}),

            new GarmentItem(2, "Graphic Tee", "Tops", 0, "garments/graphic_tee.jpg",
                new int[]{R.color.swatch_blue, R.color.swatch_grey,
                          R.color.swatch_black, R.color.swatch_beige},
                new String[]{"S", "M", "L", "XL"}),

            new GarmentItem(3, "Casual Shirt", "Tops", 0, "garments/casual_shirt.jpg",
                new int[]{R.color.swatch_white, R.color.swatch_blue,
                          R.color.swatch_beige, R.color.swatch_teal},
                new String[]{"S", "M", "L", "XL", "XXL"}),

            new GarmentItem(4, "Polo Shirt", "Tops", 0, "garments/polo_shirt.jpg",
                new int[]{R.color.swatch_navy, R.color.swatch_white,
                          R.color.swatch_green, R.color.swatch_red},
                new String[]{"S", "M", "L", "XL"}),

            new GarmentItem(5, "Hoodie", "Tops", 0, "garments/hoodie.jpg",
                new int[]{R.color.swatch_black, R.color.swatch_navy,
                          R.color.swatch_purple, R.color.swatch_grey},
                new String[]{"S", "M", "L", "XL", "XXL"}),

            new GarmentItem(6, "Crop Top", "Tops", 0, "garments/crop_top.jpg",
                new int[]{R.color.swatch_white, R.color.swatch_pink,
                          R.color.swatch_black, R.color.swatch_teal},
                new String[]{"XS", "S", "M", "L"}),

            // ── Jackets ───────────────────────────────────────────────────────
            new GarmentItem(7, "Denim Jacket", "Jackets", 1, "garments/denim_jacket.jpg",
                new int[]{R.color.swatch_blue, R.color.swatch_black,
                          R.color.swatch_grey},
                new String[]{"S", "M", "L", "XL"}),

            new GarmentItem(8, "Blazer", "Jackets", 1, "garments/blazer.jpg",
                new int[]{R.color.swatch_black, R.color.swatch_navy,
                          R.color.swatch_beige, R.color.swatch_grey},
                new String[]{"S", "M", "L", "XL"}),

            new GarmentItem(9, "Leather Jacket", "Jackets", 1, "garments/leather_jacket.jpg",
                new int[]{R.color.swatch_black, R.color.swatch_brown,
                          R.color.swatch_navy},
                new String[]{"S", "M", "L", "XL"}),

            // ── Dresses ───────────────────────────────────────────────────────
            new GarmentItem(10, "Summer Dress", "Dresses", 2, "garments/summer_dress.jpg",
                new int[]{R.color.swatch_pink, R.color.swatch_white,
                          R.color.swatch_blue, R.color.swatch_teal},
                new String[]{"XS", "S", "M", "L"}),

            new GarmentItem(11, "Midi Dress", "Dresses", 2, "garments/midi_dress.jpg",
                new int[]{R.color.swatch_black, R.color.swatch_red,
                          R.color.swatch_green, R.color.swatch_navy},
                new String[]{"XS", "S", "M", "L", "XL"}),

            new GarmentItem(12, "Floral Dress", "Dresses", 2, "garments/floral_dress.jpg",
                new int[]{R.color.swatch_pink, R.color.swatch_beige,
                          R.color.swatch_white},
                new String[]{"XS", "S", "M", "L"})
        );
    }
}

