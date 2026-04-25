package com.myapp.virtualtry;

/**
 * Result of try-on input validation.
 * Similar to ValidationResult but specifically for validating that all required
 * inputs (image URI, garment, variant) are present before starting try-on processing.
 */
public class InputValidation {
    private final boolean isValid;
    private final String errorMessage;

    /**
     * Creates an InputValidation result.
     * 
     * @param isValid true if all required inputs are present and valid
     * @param errorMessage descriptive error message if validation fails, empty string if valid
     */
    public InputValidation(boolean isValid, String errorMessage) {
        this.isValid = isValid;
        this.errorMessage = errorMessage;
    }

    public boolean isValid() {
        return isValid;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
