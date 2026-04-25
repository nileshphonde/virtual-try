# Design Document: Virtual Try-On UI Enhancements

## Overview

This design enhances the existing Android virtual try-on app with realistic garment overlay processing, improved image validation, and enhanced garment selection with size/color variant support. The current implementation uses basic color adjustments; this enhancement introduces pose detection, garment warping, and photorealistic compositing algorithms.

## Main Algorithm/Workflow

```mermaid
sequenceDiagram
    participant User
    participant UI as MainActivity
    participant Validator as ImageValidator
    participant PoseDetector as PoseDetectionEngine
    participant Compositor as GarmentCompositor
    participant Storage as MediaStorage
    
    User->>UI: Upload photo
    UI->>Validator: validateImage(uri)
    Validator-->>UI: ValidationResult
    alt Invalid
        UI->>User: Show error feedback
    else Valid
        UI->>User: Show success feedback
    end
    
    User->>UI: Select garment + variant
    UI->>UI: Update selection state
    
    User->>UI: Click Try-On
    UI->>Validator: validateTryOnInputs()
    Validator-->>UI: InputValidation
    alt Invalid inputs
        UI->>User: Show error
    else Valid
        UI->>PoseDetector: detectPose(bitmap)
        PoseDetector-->>UI: PoseKeypoints
        UI->>Compositor: compositeGarment(bitmap, garment, pose, controls)
        Compositor-->>UI: ProcessedBitmap
        UI->>User: Display result
    end
    
    User->>UI: Save result
    UI->>Storage: saveToGallery(bitmap)
    Storage-->>UI: SaveResult
    UI->>User: Show feedback
```

## Core Interfaces/Types

```java
// Image validation result
class ValidationResult {
    boolean isValid;
    String errorMessage;
    ImageMetadata metadata;
    
    ValidationResult(boolean isValid, String errorMessage, ImageMetadata metadata) {
        this.isValid = isValid;
        this.errorMessage = errorMessage;
        this.metadata = metadata;
    }
}

// Image metadata
class ImageMetadata {
    int width;
    int height;
    String mimeType;
    long fileSizeBytes;
    float aspectRatio;
    
    ImageMetadata(int width, int height, String mimeType, long fileSizeBytes) {
        this.width = width;
        this.height = height;
        this.mimeType = mimeType;
        this.fileSizeBytes = fileSizeBytes;
        this.aspectRatio = (float) width / height;
    }
}

// Pose detection keypoints
class PoseKeypoints {
    PointF leftShoulder;
    PointF rightShoulder;
    PointF leftHip;
    PointF rightHip;
    PointF neck;
    PointF torsoCenter;
    float confidence;
    
    PoseKeypoints(PointF leftShoulder, PointF rightShoulder, 
                  PointF leftHip, PointF rightHip, 
                  PointF neck, PointF torsoCenter, float confidence) {
        this.leftShoulder = leftShoulder;
        this.rightShoulder = rightShoulder;
        this.leftHip = leftHip;
        this.rightHip = rightHip;
        this.neck = neck;
        this.torsoCenter = torsoCenter;
        this.confidence = confidence;
    }
}

// Garment variant selection
class GarmentVariant {
    int garmentId;
    String size;
    int colorResId;
    
    GarmentVariant(int garmentId, String size, int colorResId) {
        this.garmentId = garmentId;
        this.size = size;
        this.colorResId = colorResId;
    }
}

// Try-on processing parameters
class TryOnParams {
    Bitmap userImage;
    GarmentItem garment;
    GarmentVariant variant;
    PoseKeypoints pose;
    float scale;
    float positionX;
    float rotation;
    
    TryOnParams(Bitmap userImage, GarmentItem garment, GarmentVariant variant,
                PoseKeypoints pose, float scale, float positionX, float rotation) {
        this.userImage = userImage;
        this.garment = garment;
        this.variant = variant;
        this.pose = pose;
        this.scale = scale;
        this.positionX = positionX;
        this.rotation = rotation;
    }
}
```

## Key Functions with Formal Specifications

### Function 1: validateImage()

```java
ValidationResult validateImage(Uri imageUri, ContentResolver resolver)
```

**Preconditions:**
- `imageUri` is non-null
- `resolver` is valid ContentResolver instance
- Image file exists at URI

**Postconditions:**
- Returns ValidationResult with isValid=true if all criteria met
- Returns ValidationResult with isValid=false and descriptive errorMessage if validation fails
- metadata field populated with image dimensions and type when validation succeeds
- No modifications to source image file

**Loop Invariants:** N/A

### Function 2: detectPose()

```java
PoseKeypoints detectPose(Bitmap image)
```

**Preconditions:**
- `image` is non-null and contains valid bitmap data
- Image dimensions are at least 224x224 pixels
- Image contains a visible human figure

**Postconditions:**
- Returns PoseKeypoints with detected body landmarks
- confidence value between 0.0 and 1.0
- If confidence < 0.6, keypoints may be unreliable
- No modifications to input bitmap

**Loop Invariants:** N/A

### Function 3: compositeGarment()

```java
Bitmap compositeGarment(TryOnParams params)
```

**Preconditions:**
- `params.userImage` is non-null and valid
- `params.garment` is non-null
- `params.pose` is non-null with confidence >= 0.6
- `params.scale` is between 0.5 and 2.0
- `params.rotation` is between -90 and 90 degrees

**Postconditions:**
- Returns new Bitmap with garment composited onto user image
- Original params.userImage remains unmodified
- Result bitmap has same dimensions as params.userImage
- Garment is warped to match body pose and user controls
- Alpha blending applied for realistic integration

**Loop Invariants:** N/A

### Function 4: validateTryOnInputs()

```java
InputValidation validateTryOnInputs(Uri imageUri, GarmentItem garment, GarmentVariant variant)
```

**Preconditions:**
- Parameters may be null (validation checks for this)

**Postconditions:**
- Returns InputValidation with isValid=true if all inputs present and valid
- Returns InputValidation with isValid=false and specific errorMessage if any input missing/invalid
- No side effects on input parameters

**Loop Invariants:** N/A

## Algorithmic Pseudocode

### Main Try-On Processing Algorithm

```java
ALGORITHM processTryOn(imageUri, garment, variant, visualizationControls)
INPUT: imageUri (Uri), garment (GarmentItem), variant (GarmentVariant), 
       visualizationControls (scale, position, rotation)
OUTPUT: result (Bitmap) or error (String)

BEGIN
  // Step 1: Validate inputs
  validation ← validateTryOnInputs(imageUri, garment, variant)
  ASSERT validation.isValid = true
  
  IF NOT validation.isValid THEN
    RETURN Error(validation.errorMessage)
  END IF
  
  // Step 2: Load and decode image
  bitmap ← MediaStore.Images.Media.getBitmap(contentResolver, imageUri)
  ASSERT bitmap ≠ null AND bitmap.width > 0 AND bitmap.height > 0
  
  // Step 3: Detect pose keypoints
  pose ← detectPose(bitmap)
  ASSERT pose.confidence >= 0.6
  
  IF pose.confidence < 0.6 THEN
    RETURN Error("Unable to detect body pose. Please use a clearer frontal photo.")
  END IF
  
  // Step 4: Build processing parameters
  params ← TryOnParams(
    bitmap, 
    garment, 
    variant, 
    pose,
    visualizationControls.scale,
    visualizationControls.position,
    visualizationControls.rotation
  )
  
  // Step 5: Composite garment onto image
  result ← compositeGarment(params)
  ASSERT result ≠ null
  ASSERT result.width = bitmap.width AND result.height = bitmap.height
  
  RETURN Success(result)
END
```

**Preconditions:**
- imageUri points to valid image file
- garment and variant are properly initialized
- visualizationControls contain valid numeric values

**Postconditions:**
- Returns Success with processed bitmap if all steps succeed
- Returns Error with descriptive message if any step fails
- Original image file remains unmodified

**Loop Invariants:** N/A

### Image Validation Algorithm

```java
ALGORITHM validateImage(imageUri, resolver)
INPUT: imageUri (Uri), resolver (ContentResolver)
OUTPUT: validationResult (ValidationResult)

BEGIN
  // Step 1: Check MIME type
  mimeType ← resolver.getType(imageUri)
  
  IF mimeType = null THEN
    RETURN ValidationResult(false, "Unable to determine file type", null)
  END IF
  
  validMimeTypes ← {"image/jpeg", "image/png", "image/webp"}
  IF mimeType NOT IN validMimeTypes THEN
    RETURN ValidationResult(false, 
      "Invalid file format. Please use JPEG, PNG, or WebP.", null)
  END IF
  
  // Step 2: Decode and check dimensions
  options ← BitmapFactory.Options()
  options.inJustDecodeBounds ← true
  
  inputStream ← resolver.openInputStream(imageUri)
  BitmapFactory.decodeStream(inputStream, null, options)
  inputStream.close()
  
  width ← options.outWidth
  height ← options.outHeight
  
  ASSERT width > 0 AND height > 0
  
  // Step 3: Validate minimum dimensions
  MIN_WIDTH ← 480
  MIN_HEIGHT ← 640
  
  IF width < MIN_WIDTH OR height < MIN_HEIGHT THEN
    RETURN ValidationResult(false, 
      "Image too small. Minimum " + MIN_WIDTH + "x" + MIN_HEIGHT + " required.", null)
  END IF
  
  // Step 4: Validate maximum dimensions
  MAX_WIDTH ← 4096
  MAX_HEIGHT ← 4096
  
  IF width > MAX_WIDTH OR height > MAX_HEIGHT THEN
    RETURN ValidationResult(false, 
      "Image too large. Maximum " + MAX_WIDTH + "x" + MAX_HEIGHT + " allowed.", null)
  END IF
  
  // Step 5: Validate aspect ratio
  aspectRatio ← width / height
  MIN_ASPECT ← 0.5  // Portrait
  MAX_ASPECT ← 2.0  // Landscape
  
  IF aspectRatio < MIN_ASPECT OR aspectRatio > MAX_ASPECT THEN
    RETURN ValidationResult(false, 
      "Invalid aspect ratio. Please use a standard photo orientation.", null)
  END IF
  
  // Step 6: Check file size
  fileDescriptor ← resolver.openFileDescriptor(imageUri, "r")
  fileSizeBytes ← fileDescriptor.getStatSize()
  fileDescriptor.close()
  
  MAX_FILE_SIZE ← 10 * 1024 * 1024  // 10 MB
  
  IF fileSizeBytes > MAX_FILE_SIZE THEN
    RETURN ValidationResult(false, 
      "File too large. Maximum 10 MB allowed.", null)
  END IF
  
  // All validations passed
  metadata ← ImageMetadata(width, height, mimeType, fileSizeBytes)
  RETURN ValidationResult(true, "", metadata)
END
```

**Preconditions:**
- imageUri is non-null
- resolver is valid ContentResolver
- Image file exists and is accessible

**Postconditions:**
- Returns ValidationResult with isValid=true if all checks pass
- Returns ValidationResult with isValid=false and specific error message if any check fails
- metadata populated only when validation succeeds
- No modifications to image file

**Loop Invariants:** N/A

### Pose Detection Algorithm

```java
ALGORITHM detectPose(bitmap)
INPUT: bitmap (Bitmap)
OUTPUT: poseKeypoints (PoseKeypoints)

BEGIN
  // Step 1: Prepare input for ML model
  inputSize ← 257  // Model input dimension
  scaledBitmap ← Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
  
  // Step 2: Convert to normalized float array
  inputArray ← float[1][inputSize][inputSize][3]
  
  FOR y ← 0 TO inputSize - 1 DO
    FOR x ← 0 TO inputSize - 1 DO
      pixel ← scaledBitmap.getPixel(x, y)
      inputArray[0][y][x][0] ← ((pixel >> 16) & 0xFF) / 255.0  // R
      inputArray[0][y][x][1] ← ((pixel >> 8) & 0xFF) / 255.0   // G
      inputArray[0][y][x][2] ← (pixel & 0xFF) / 255.0          // B
    END FOR
  END FOR
  
  // Step 3: Run inference with TensorFlow Lite model
  interpreter ← getTFLiteInterpreter()  // Lazy-loaded singleton
  outputArray ← float[1][17][3]  // 17 keypoints, each with (y, x, confidence)
  
  interpreter.run(inputArray, outputArray)
  
  // Step 4: Extract relevant keypoints and scale to original image
  scaleX ← bitmap.width / inputSize
  scaleY ← bitmap.height / inputSize
  
  leftShoulder ← PointF(
    outputArray[0][5][1] * inputSize * scaleX,
    outputArray[0][5][0] * inputSize * scaleY
  )
  
  rightShoulder ← PointF(
    outputArray[0][6][1] * inputSize * scaleX,
    outputArray[0][6][0] * inputSize * scaleY
  )
  
  leftHip ← PointF(
    outputArray[0][11][1] * inputSize * scaleX,
    outputArray[0][11][0] * inputSize * scaleY
  )
  
  rightHip ← PointF(
    outputArray[0][12][1] * inputSize * scaleX,
    outputArray[0][12][0] * inputSize * scaleY
  )
  
  // Step 5: Calculate derived keypoints
  neck ← PointF(
    (leftShoulder.x + rightShoulder.x) / 2,
    (leftShoulder.y + rightShoulder.y) / 2
  )
  
  torsoCenter ← PointF(
    (neck.x + (leftHip.x + rightHip.x) / 2) / 2,
    (neck.y + (leftHip.y + rightHip.y) / 2) / 2
  )
  
  // Step 6: Calculate average confidence
  confidence ← (
    outputArray[0][5][2] +   // left shoulder
    outputArray[0][6][2] +   // right shoulder
    outputArray[0][11][2] +  // left hip
    outputArray[0][12][2]    // right hip
  ) / 4.0
  
  RETURN PoseKeypoints(leftShoulder, rightShoulder, leftHip, rightHip, 
                       neck, torsoCenter, confidence)
END
```

**Preconditions:**
- bitmap is non-null and contains valid image data
- bitmap dimensions are at least 224x224 pixels
- TensorFlow Lite model file exists in assets

**Postconditions:**
- Returns PoseKeypoints with detected landmarks
- Keypoint coordinates scaled to original bitmap dimensions
- confidence value between 0.0 and 1.0
- Original bitmap remains unmodified

**Loop Invariants:**
- For pixel conversion loops: All previously processed pixels have valid normalized RGB values [0.0, 1.0]
- Array indices remain within bounds throughout iteration

### Garment Compositing Algorithm

```java
ALGORITHM compositeGarment(params)
INPUT: params (TryOnParams)
OUTPUT: result (Bitmap)

BEGIN
  // Step 1: Create mutable output bitmap
  result ← params.userImage.copy(Bitmap.Config.ARGB_8888, true)
  canvas ← Canvas(result)
  
  // Step 2: Load garment template image
  garmentBitmap ← BitmapFactory.decodeResource(
    resources, 
    params.garment.getImageResId()
  )
  
  // Step 3: Apply color variant tint
  colorFilter ← PorterDuffColorFilter(
    getColor(params.variant.colorResId),
    PorterDuff.Mode.MULTIPLY
  )
  
  paint ← Paint()
  paint.setColorFilter(colorFilter)
  paint.setAntiAlias(true)
  
  // Step 4: Calculate garment placement based on pose
  pose ← params.pose
  
  shoulderWidth ← distance(pose.leftShoulder, pose.rightShoulder)
  torsoHeight ← distance(pose.neck, pose.torsoCenter) * 2
  
  // Base garment dimensions on body measurements
  garmentWidth ← shoulderWidth * 1.2 * params.scale
  garmentHeight ← torsoHeight * 1.5 * params.scale
  
  // Center on torso
  garmentX ← pose.torsoCenter.x - garmentWidth / 2 + params.positionX
  garmentY ← pose.neck.y - garmentHeight * 0.2
  
  // Step 5: Create transformation matrix
  matrix ← Matrix()
  
  // Scale garment to fit body
  scaleX ← garmentWidth / garmentBitmap.width
  scaleY ← garmentHeight / garmentBitmap.height
  matrix.postScale(scaleX, scaleY)
  
  // Rotate based on shoulder angle and user control
  shoulderAngle ← atan2(
    pose.rightShoulder.y - pose.leftShoulder.y,
    pose.rightShoulder.x - pose.leftShoulder.x
  )
  totalRotation ← toDegrees(shoulderAngle) + params.rotation
  matrix.postRotate(totalRotation, garmentWidth / 2, garmentHeight / 2)
  
  // Translate to position
  matrix.postTranslate(garmentX, garmentY)
  
  // Step 6: Apply perspective warp for realism
  // Simulate depth by adjusting top/bottom width
  bodyTilt ← (pose.leftShoulder.y + pose.rightShoulder.y) / 2 - pose.neck.y
  perspectiveFactor ← 1.0 + (bodyTilt / result.height) * 0.3
  
  matrix.postScale(perspectiveFactor, 1.0, pose.torsoCenter.x, pose.torsoCenter.y)
  
  // Step 7: Draw garment with alpha blending
  paint.setAlpha(230)  // Slight transparency for realism
  canvas.drawBitmap(garmentBitmap, matrix, paint)
  
  // Step 8: Apply subtle shadow for depth
  shadowPaint ← Paint()
  shadowPaint.setColor(Color.BLACK)
  shadowPaint.setAlpha(40)
  shadowPaint.setMaskFilter(BlurMaskFilter(8, BlurMaskFilter.Blur.NORMAL))
  
  shadowMatrix ← Matrix(matrix)
  shadowMatrix.postTranslate(4, 4)  // Offset shadow
  canvas.drawBitmap(garmentBitmap, shadowMatrix, shadowPaint)
  
  // Step 9: Add garment label overlay
  labelPaint ← Paint()
  labelPaint.setColor(Color.WHITE)
  labelPaint.setTextSize(32)
  labelPaint.setAntiAlias(true)
  labelPaint.setShadowLayer(4, 2, 2, Color.BLACK)
  
  labelText ← params.garment.getName() + " (" + params.variant.size + ")"
  canvas.drawText(labelText, 20, result.height - 40, labelPaint)
  
  RETURN result
END
```

**Preconditions:**
- params.userImage is non-null and valid
- params.garment is non-null with valid imageResId
- params.pose has confidence >= 0.6
- params.scale between 0.5 and 2.0
- params.rotation between -90 and 90 degrees

**Postconditions:**
- Returns new Bitmap with garment composited
- Original params.userImage unmodified
- Result has same dimensions as input image
- Garment positioned and warped based on pose keypoints
- Alpha blending and shadows applied for realism

**Loop Invariants:** N/A

## Example Usage

```java
// Example 1: Image validation
Uri selectedUri = /* from gallery picker */;
ValidationResult validation = validateImage(selectedUri, getContentResolver());

if (!validation.isValid) {
    showFeedback(FeedbackType.ERROR, validation.errorMessage);
    return;
}

showFeedback(FeedbackType.SUCCESS, 
    "Photo uploaded: " + validation.metadata.width + "x" + validation.metadata.height);

// Example 2: Garment variant selection
GarmentItem selectedGarment = /* from RecyclerView */;
GarmentVariant variant = new GarmentVariant(
    selectedGarment.getId(),
    "M",  // Selected size
    R.color.swatch_blue  // Selected color
);

// Example 3: Complete try-on workflow
private void startEnhancedTryOnProcess() {
    // Validate inputs
    InputValidation validation = validateTryOnInputs(
        selectedImageUri, 
        selectedGarment, 
        selectedVariant
    );
    
    if (!validation.isValid) {
        showFeedback(FeedbackType.ERROR, validation.errorMessage);
        return;
    }
    
    // Show processing UI
    isProcessing = true;
    btnTryOn.setEnabled(false);
    progressTryOn.setVisibility(View.VISIBLE);
    
    // Process asynchronously
    new Thread(() -> {
        try {
            // Load image
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                getContentResolver(), 
                selectedImageUri
            );
            
            // Detect pose
            PoseKeypoints pose = detectPose(bitmap);
            
            if (pose.confidence < 0.6) {
                runOnUiThread(() -> {
                    showFeedback(FeedbackType.ERROR, 
                        "Unable to detect body pose. Please use a clearer frontal photo.");
                    resetProcessingState();
                });
                return;
            }
            
            // Build parameters
            TryOnParams params = new TryOnParams(
                bitmap,
                selectedGarment,
                selectedVariant,
                pose,
                0.5f + (sbScale.getProgress() / 100f),
                (sbPosition.getProgress() - 50) * 4f,
                sbRotate.getProgress() - 90
            );
            
            // Composite garment
            Bitmap result = compositeGarment(params);
            
            // Update UI on main thread
            runOnUiThread(() -> {
                ivOutput.setImageBitmap(result);
                llOutputSection.setVisibility(View.VISIBLE);
                showFeedback(FeedbackType.SUCCESS, "✨ Your try-on is ready!");
                resetProcessingState();
            });
            
        } catch (Exception e) {
            runOnUiThread(() -> {
                showFeedback(FeedbackType.ERROR, "Processing failed: " + e.getMessage());
                resetProcessingState();
            });
        }
    }).start();
}

// Example 4: Enhanced garment adapter with variant selection
private void setupEnhancedGarmentSelection() {
    garmentAdapter.setOnVariantSelectedListener((garment, size, colorResId) -> {
        selectedGarment = garment;
        selectedVariant = new GarmentVariant(garment.getId(), size, colorResId);
        showFeedback(FeedbackType.INFO, 
            "Selected: " + garment.getName() + " - Size " + size);
    });
}
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Image Validation Consistency

*For any* image URI and content resolver, when image validation succeeds, the image metadata must satisfy all validation constraints: dimensions between 480x640 and 4096x4096 pixels, MIME type of JPEG/PNG/WebP, aspect ratio between 0.5 and 2.0, and file size under 10 MB.

**Validates: Requirements 1.1, 1.2, 1.3, 1.6, 1.8**

### Property 2: Validation Rejection Completeness

*For any* image that fails validation, the system must provide a descriptive error message and prevent progression to try-on processing.

**Validates: Requirements 1.2, 1.4, 1.5, 1.7, 1.9, 1.11**

### Property 3: Garment Variant Creation

*For any* garment, size selection, and color selection, creating a variant must produce a GarmentVariant object with the garment ID, selected size, and selected color resource ID.

**Validates: Requirements 2.4, 2.6**

### Property 4: Garment Variant Consistency

*For any* garment and variant where the variant's garment ID matches the garment's ID, the variant's size must be in the garment's available sizes and the variant's color must be in the garment's available colors.

**Validates: Requirements 2.4**

### Property 5: Pose Detection Completeness

*For any* user photo processed by pose detection, the resulting PoseKeypoints must contain all required landmarks: left shoulder, right shoulder, left hip, right hip, neck, and torso center.

**Validates: Requirements 3.1, 3.2**

### Property 6: Pose Detection Confidence Bounds

*For any* bitmap processed by pose detection, the resulting confidence score must be between 0.0 and 1.0 inclusive.

**Validates: Requirements 3.5**

### Property 7: Derived Landmark Calculations

*For any* detected pose keypoints, the neck position must equal the midpoint between left and right shoulders, and the torso center must be calculated from neck and hip positions.

**Validates: Requirements 3.3, 3.4**

### Property 8: Low Confidence Rejection

*For any* pose detection result with confidence below 0.6, the system must reject the try-on request with an error message requesting a clearer photo.

**Validates: Requirements 3.6**

### Property 9: Compositing Preserves Dimensions

*For any* try-on parameters, the composited result bitmap must have the same width and height as the original user image.

**Validates: Requirements 4.9**

### Property 10: Non-Destructive Processing

*For any* try-on parameters, after compositing the garment, the original user image bitmap must remain unmodified.

**Validates: Requirements 4.10**

### Property 11: Garment Scaling Based on Body Measurements

*For any* compositing operation, the garment dimensions must be proportional to the detected shoulder width and torso height from the pose keypoints.

**Validates: Requirements 4.1**

### Property 12: Garment Positioning on Torso

*For any* compositing operation, the garment must be positioned centered on the detected torso center point.

**Validates: Requirements 4.2**

### Property 13: Garment Rotation Matches Pose

*For any* compositing operation, the garment rotation must match the angle of the detected shoulder line.

**Validates: Requirements 4.3**

### Property 14: Visualization Control Bounds

*For any* user adjustment to visualization controls, the scale must be clamped between 0.5 and 2.0, and rotation must be clamped between -90 and 90 degrees.

**Validates: Requirements 5.1, 5.3**

### Property 15: Control Changes Trigger Recompositing

*For any* modification to visualization controls (scale, position, or rotation), the system must apply the changes by recompositing the garment with the updated parameters.

**Validates: Requirements 5.4, 5.5**

### Property 16: Try-On Input Validation

*For any* try-on initiation, validation must confirm that a user photo URI, garment, and garment variant are all present and non-null before proceeding.

**Validates: Requirements 6.1, 6.3, 6.5, 6.7**

### Property 17: Processing State Management

*For any* try-on processing operation, the try-on button must be disabled during processing and re-enabled upon completion (success or failure).

**Validates: Requirements 7.1, 7.5, 7.7**

### Property 18: Asynchronous Processing

*For any* try-on operation, image loading, pose detection, and compositing must execute on a background thread without blocking the main UI thread.

**Validates: Requirements 7.8**

### Property 19: Result Display Completeness

*For any* successful try-on processing, the system must display the result image, show success feedback, and provide a save option.

**Validates: Requirements 7.3, 7.4, 8.1**

### Property 20: Save Operation Feedback

*For any* save operation, the system must display confirmation feedback on success or error feedback with a descriptive message on failure.

**Validates: Requirements 8.3, 8.4**
