package com.myapp.virtualtry;

public class ValidationResult {
    private final boolean isValid;
    private final String errorMessage;
    private final ImageMetadata metadata;

    public ValidationResult(boolean isValid, String errorMessage, ImageMetadata metadata) {
        this.isValid = isValid;
        this.errorMessage = errorMessage;
        this.metadata = metadata;
    }

    public boolean isValid() {
        return isValid;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public ImageMetadata getMetadata() {
        return metadata;
    }
}
