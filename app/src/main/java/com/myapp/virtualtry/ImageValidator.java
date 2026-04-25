package com.myapp.virtualtry;

import android.content.ContentResolver;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ImageValidator {
    // Validation constants
    private static final int MIN_WIDTH = 400;
    private static final int MIN_HEIGHT = 400;
    private static final int MAX_WIDTH = 4096;
    private static final int MAX_HEIGHT = 4096;
    private static final float MIN_ASPECT_RATIO = 0.5f;
    private static final float MAX_ASPECT_RATIO = 2.0f;
    private static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10 MB
    
    private static final Set<String> VALID_MIME_TYPES = new HashSet<>(Arrays.asList(
        "image/jpeg",
        "image/png",
        "image/webp"
    ));

    /**
     * Validates an image file for virtual try-on processing.
     * 
     * @param imageUri URI of the image to validate
     * @param resolver ContentResolver to access the image
     * @return ValidationResult containing validation status, error message, and metadata
     */
    public ValidationResult validateImage(Uri imageUri, ContentResolver resolver) {
        if (imageUri == null || resolver == null) {
            return new ValidationResult(false, "Invalid image URI or resolver", null);
        }

        try {
            // Step 1: Check MIME type
            String mimeType = resolver.getType(imageUri);
            
            if (mimeType == null) {
                return new ValidationResult(false, "Unable to determine file type", null);
            }
            
            if (!VALID_MIME_TYPES.contains(mimeType)) {
                return new ValidationResult(false, 
                    "Invalid file format. Please use JPEG, PNG, or WebP.", null);
            }

            // Step 2: Decode and check dimensions
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            
            InputStream inputStream = resolver.openInputStream(imageUri);
            if (inputStream == null) {
                return new ValidationResult(false, "Unable to open image file", null);
            }
            
            BitmapFactory.decodeStream(inputStream, null, options);
            inputStream.close();
            
            int width = options.outWidth;
            int height = options.outHeight;
            
            if (width <= 0 || height <= 0) {
                return new ValidationResult(false, "Invalid image dimensions", null);
            }

            // Step 3: Validate minimum dimensions
            if (width < MIN_WIDTH || height < MIN_HEIGHT) {
                return new ValidationResult(false, 
                    "Image too small. Minimum " + MIN_WIDTH + "x" + MIN_HEIGHT + " required.", null);
            }

            // Step 4: Validate maximum dimensions
            if (width > MAX_WIDTH || height > MAX_HEIGHT) {
                return new ValidationResult(false, 
                    "Image too large. Maximum " + MAX_WIDTH + "x" + MAX_HEIGHT + " allowed.", null);
            }

            // Step 5: Validate aspect ratio
            float aspectRatio = (float) width / height;
            
            if (aspectRatio < MIN_ASPECT_RATIO || aspectRatio > MAX_ASPECT_RATIO) {
                return new ValidationResult(false, 
                    "Invalid aspect ratio. Please use a standard photo orientation.", null);
            }

            // Step 6: Check file size
            ParcelFileDescriptor fileDescriptor = resolver.openFileDescriptor(imageUri, "r");
            if (fileDescriptor == null) {
                return new ValidationResult(false, "Unable to access file information", null);
            }
            
            long fileSizeBytes = fileDescriptor.getStatSize();
            fileDescriptor.close();
            
            if (fileSizeBytes > MAX_FILE_SIZE_BYTES) {
                return new ValidationResult(false, 
                    "File too large. Maximum 10 MB allowed.", null);
            }

            // All validations passed
            ImageMetadata metadata = new ImageMetadata(width, height, mimeType, fileSizeBytes);
            return new ValidationResult(true, "", metadata);
            
        } catch (IOException e) {
            return new ValidationResult(false, 
                "Error reading image file: " + e.getMessage(), null);
        } catch (Exception e) {
            return new ValidationResult(false, 
                "Unexpected error during validation: " + e.getMessage(), null);
        }
    }

    /**
     * Validates that all required inputs for try-on processing are present.
     * 
     * @param userImageUri URI of the user photo
     * @param clothImageUri URI of the cloth photo
     * @return InputValidation containing validation status and error message
     */
    public InputValidation validateTryOnInputs(Uri userImageUri, Uri clothImageUri) {
        // Check that user image is non-null
        if (userImageUri == null) {
            return new InputValidation(false, "Please upload a photo of yourself first");
        }

        // Check that cloth image is non-null
        if (clothImageUri == null) {
            return new InputValidation(false, "Please upload a photo of the cloth");
        }

        // All required inputs are present
        return new InputValidation(true, "");
    }

    /**
     * Backward-compatible validation for garment/variant based workflows.
     */
    public InputValidation validateTryOnInputs(Uri userImageUri, GarmentItem garment, GarmentVariant variant) {
        if (userImageUri == null) {
            return new InputValidation(false, "Please upload a photo first");
        }
        if (garment == null) {
            return new InputValidation(false, "Please select a garment to try on");
        }
        if (variant == null) {
            return new InputValidation(false, "Please choose size and color options");
        }
        return new InputValidation(true, "");
    }
}
