# Implementation Plan: Virtual Try-On UI Enhancements

## Overview

This plan implements enhanced virtual try-on capabilities for the Android app, including ML-based pose detection, realistic garment compositing with warping, improved image validation, and garment variant selection (size/color). The implementation builds on the existing MainActivity.java and adds new components for validation, pose detection, and compositing.

## Tasks

- [x] 1. Set up core data structures and validation framework
  - [x] 1.1 Create ValidationResult and ImageMetadata classes
    - Implement ValidationResult with isValid, errorMessage, and metadata fields
    - Implement ImageMetadata with width, height, mimeType, fileSizeBytes, and aspectRatio
    - Add constructors and getter methods
    - _Requirements: 1.1, 1.3, 1.10_
  
  - [x] 1.2 Create PoseKeypoints class for body landmark data
    - Implement PoseKeypoints with shoulder, hip, neck, torsoCenter, and confidence fields
    - Add constructor with all required PointF parameters
    - _Requirements: 3.2, 3.3, 3.4, 3.5_
  
  - [x] 1.3 Create GarmentVariant class for size/color selection
    - Implement GarmentVariant with garmentId, size, and colorResId fields
    - Add constructor and getter methods
    - _Requirements: 2.4, 2.5_
  
  - [x] 1.4 Create TryOnParams class for processing parameters
    - Implement TryOnParams with userImage, garment, variant, pose, scale, positionX, and rotation fields
    - Add constructor with all parameters
    - _Requirements: 4.1, 4.2, 4.3, 5.1, 5.3_

- [x] 2. Implement ImageValidator class with comprehensive validation
  - [x] 2.1 Create ImageValidator class with validateImage() method
    - Implement MIME type validation for JPEG, PNG, WebP
    - Implement dimension validation (min 480x640, max 4096x4096)
    - Implement aspect ratio validation (0.5 to 2.0)
    - Implement file size validation (max 10 MB)
    - Return ValidationResult with appropriate error messages
    - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 1.8, 1.9, 1.10, 1.11_
  
  - [ ]* 2.2 Write property test for image validation
    - **Property 1: Image Validation Consistency**
    - **Validates: Requirements 1.1, 1.2, 1.3, 1.6, 1.8**
  
  - [ ]* 2.3 Write property test for validation rejection
    - **Property 2: Validation Rejection Completeness**
    - **Validates: Requirements 1.2, 1.4, 1.5, 1.7, 1.9, 1.11**
  
  - [x] 2.4 Add validateTryOnInputs() method to ImageValidator
    - Check that imageUri is non-null
    - Check that garment is non-null
    - Check that variant is non-null
    - Return InputValidation with specific error messages
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7_
  
  - [ ]* 2.5 Write property test for try-on input validation
    - **Property 16: Try-On Input Validation**
    - **Validates: Requirements 6.1, 6.3, 6.5, 6.7**

- [x] 3. Implement PoseDetectionEngine with TensorFlow Lite
  - [x] 3.1 Add TensorFlow Lite dependencies to build.gradle
    - Add implementation for org.tensorflow:tensorflow-lite
    - Add implementation for org.tensorflow:tensorflow-lite-support
    - Sync project
    - _Requirements: 3.1_
  
  - [x] 3.2 Add pose detection model file to assets
    - Download or create posenet_mobilenet_v1_100_257x257_multi_kpt_stripped.tflite
    - Place in app/src/main/assets/ directory
    - _Requirements: 3.1_
  
  - [x] 3.3 Create PoseDetectionEngine class with detectPose() method
    - Implement lazy-loaded TFLite interpreter singleton
    - Scale input bitmap to 257x257 pixels
    - Convert bitmap to normalized float array [0.0, 1.0]
    - Run inference to get 17 keypoints with (y, x, confidence)
    - Extract shoulder and hip keypoints (indices 5, 6, 11, 12)
    - Scale keypoint coordinates back to original image dimensions
    - Calculate neck as midpoint of shoulders
    - Calculate torsoCenter from neck and hip positions
    - Calculate average confidence from 4 main keypoints
    - Return PoseKeypoints object
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5_
  
  - [ ]* 3.4 Write property test for pose detection completeness
    - **Property 5: Pose Detection Completeness**
    - **Validates: Requirements 3.1, 3.2**
  
  - [ ]* 3.5 Write property test for confidence bounds
    - **Property 6: Pose Detection Confidence Bounds**
    - **Validates: Requirements 3.5**
  
  - [ ]* 3.6 Write property test for derived landmark calculations
    - **Property 7: Derived Landmark Calculations**
    - **Validates: Requirements 3.3, 3.4**
  
  - [x] 3.7 Add confidence threshold check in MainActivity
    - Check if pose.confidence < 0.6
    - Display error message: "Unable to detect body pose. Please use a clearer frontal photo."
    - Prevent compositing if confidence too low
    - _Requirements: 3.6, 3.7_
  
  - [ ]* 3.8 Write property test for low confidence rejection
    - **Property 8: Low Confidence Rejection**
    - **Validates: Requirements 3.6**

- [x] 4. Checkpoint - Ensure validation and pose detection work
  - Ensure all tests pass, ask the user if questions arise.

- [x] 5. Implement GarmentCompositor class for realistic overlay
  - [x] 5.1 Create GarmentCompositor class with compositeGarment() method
    - Create mutable copy of user image as output bitmap
    - Load garment template from resources
    - Apply color variant using PorterDuffColorFilter with MULTIPLY mode
    - Calculate shoulder width and torso height from pose keypoints
    - Calculate garment dimensions based on body measurements and scale parameter
    - Position garment centered on torso center with positionX offset
    - _Requirements: 4.1, 4.2, 4.5_
  
  - [x] 5.2 Add transformation matrix for garment warping
    - Create Matrix for garment transformations
    - Apply scaling based on calculated garment dimensions
    - Calculate shoulder angle from pose keypoints
    - Apply rotation combining shoulder angle and user rotation parameter
    - Apply translation to position garment on torso
    - Apply perspective warping based on body tilt
    - _Requirements: 4.3, 4.4_
  
  - [x] 5.3 Add alpha blending and shadow effects
    - Set paint alpha to 230 for slight transparency
    - Draw garment bitmap with transformation matrix
    - Create shadow paint with black color and 40 alpha
    - Apply blur mask filter to shadow (radius 8)
    - Draw shadow bitmap with offset (4, 4)
    - _Requirements: 4.6, 4.7_
  
  - [x] 5.4 Add garment label overlay to result
    - Create text paint with white color and shadow
    - Format label text with garment name and size
    - Draw label at bottom-left of result image
    - _Requirements: 4.8_
  
  - [ ]* 5.5 Write property test for dimension preservation
    - **Property 9: Compositing Preserves Dimensions**
    - **Validates: Requirements 4.9**
  
  - [ ]* 5.6 Write property test for non-destructive processing
    - **Property 10: Non-Destructive Processing**
    - **Validates: Requirements 4.10**
  
  - [ ]* 5.7 Write property test for garment scaling
    - **Property 11: Garment Scaling Based on Body Measurements**
    - **Validates: Requirements 4.1**
  
  - [ ]* 5.8 Write property test for garment positioning
    - **Property 12: Garment Positioning on Torso**
    - **Validates: Requirements 4.2**
  
  - [ ]* 5.9 Write property test for garment rotation
    - **Property 13: Garment Rotation Matches Pose**
    - **Validates: Requirements 4.3**

- [x] 6. Enhance GarmentAdapter with variant selection UI
  - [x] 6.1 Update GarmentAdapter to include size spinner
    - Add Spinner widget to garment item layout
    - Populate spinner with available sizes (S, M, L, XL)
    - Add OnItemSelectedListener for size selection
    - _Requirements: 2.2_
  
  - [x] 6.2 Update GarmentAdapter to include color selection
    - Add color swatch buttons or RadioGroup to garment item layout
    - Create color resource IDs for available colors
    - Add click listeners for color selection
    - _Requirements: 2.3_
  
  - [x] 6.3 Add variant selection callback to GarmentAdapter
    - Create OnVariantSelectedListener interface
    - Trigger callback when size or color changes
    - Pass garment, size, and colorResId to listener
    - _Requirements: 2.4, 2.6_
  
  - [x] 6.4 Display variant confirmation feedback in MainActivity
    - Implement OnVariantSelectedListener in MainActivity
    - Show feedback with garment name and selected size
    - Store selectedVariant for try-on processing
    - _Requirements: 2.5_
  
  - [ ]* 6.5 Write property test for garment variant creation
    - **Property 3: Garment Variant Creation**
    - **Validates: Requirements 2.4, 2.6**
  
  - [ ]* 6.6 Write property test for variant consistency
    - **Property 4: Garment Variant Consistency**
    - **Validates: Requirements 2.4**

- [x] 7. Integrate visualization controls in MainActivity
  - [x] 7.1 Add SeekBar widgets for scale, position, and rotation
    - Add SeekBar for scale (range 0-100, maps to 0.5-2.0)
    - Add SeekBar for position (range 0-100, maps to -200 to +200 pixels)
    - Add SeekBar for rotation (range 0-180, maps to -90 to +90 degrees)
    - Add labels showing current values
    - _Requirements: 5.1, 5.2, 5.3_
  
  - [x] 7.2 Add OnSeekBarChangeListener to trigger recompositing
    - Implement OnSeekBarChangeListener for all three SeekBars
    - Extract current values and convert to appropriate ranges
    - Call recompositing method when user stops dragging
    - _Requirements: 5.4, 5.5_
  
  - [ ]* 7.3 Write property test for visualization control bounds
    - **Property 14: Visualization Control Bounds**
    - **Validates: Requirements 5.1, 5.3**
  
  - [ ]* 7.4 Write property test for control changes triggering recompositing
    - **Property 15: Control Changes Trigger Recompositing**
    - **Validates: Requirements 5.4, 5.5**

- [x] 8. Checkpoint - Ensure compositing and controls work
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 9. Implement enhanced try-on workflow in MainActivity
  - [x] 9.1 Update image upload handler with ImageValidator
    - Call ImageValidator.validateImage() when user selects photo
    - Display success feedback with image dimensions if valid
    - Display error feedback if validation fails
    - Store validated imageUri for try-on processing
    - _Requirements: 1.10, 1.11_
  
  - [x] 9.2 Create startEnhancedTryOnProcess() method
    - Call validateTryOnInputs() to check all required inputs
    - Display error feedback if validation fails
    - Disable try-on button and show progress indicator
    - Execute processing on background thread
    - _Requirements: 6.7, 7.1, 7.2_
  
  - [x] 9.3 Implement background processing workflow
    - Load bitmap from imageUri using MediaStore
    - Call PoseDetectionEngine.detectPose()
    - Check pose confidence threshold (>= 0.6)
    - Build TryOnParams with all parameters
    - Call GarmentCompositor.compositeGarment()
    - Handle exceptions with error feedback
    - _Requirements: 3.6, 3.7, 7.8_
  
  - [x] 9.4 Update UI on main thread after processing
    - Display result bitmap in ImageView
    - Show success feedback message
    - Make output section visible
    - Re-enable try-on button and hide progress indicator
    - _Requirements: 7.3, 7.4, 7.5_
  
  - [x] 9.5 Add error handling for processing failures
    - Display error feedback with descriptive message
    - Re-enable try-on button and hide progress indicator
    - _Requirements: 7.6, 7.7_
  
  - [ ]* 9.6 Write property test for processing state management
    - **Property 17: Processing State Management**
    - **Validates: Requirements 7.1, 7.5, 7.7**
  
  - [ ]* 9.7 Write property test for asynchronous processing
    - **Property 18: Asynchronous Processing**
    - **Validates: Requirements 7.8**

- [ ] 10. Implement result image save functionality
  - [x] 10.1 Add save button to output section layout
    - Add Button widget below result ImageView
    - Set text to "Save to Gallery"
    - Add click listener
    - _Requirements: 8.1_
  
  - [x] 10.2 Implement saveResultToGallery() method
    - Get result bitmap from ImageView
    - Use MediaStore.Images.Media.insertImage() to save
    - Handle storage permissions if needed
    - Display success feedback with save location
    - Display error feedback if save fails
    - _Requirements: 8.2, 8.3, 8.4_
  
  - [ ]* 10.3 Write property test for result display completeness
    - **Property 19: Result Display Completeness**
    - **Validates: Requirements 7.3, 7.4, 8.1**
  
  - [ ]* 10.4 Write property test for save operation feedback
    - **Property 20: Save Operation Feedback**
    - **Validates: Requirements 8.3, 8.4**

- [ ] 11. Update MainActivity layout XML with new UI components
  - [x] 11.1 Add visualization control SeekBars to activity_main.xml
    - Add LinearLayout section for controls
    - Add three SeekBars with labels for scale, position, rotation
    - Set appropriate IDs for findViewById()
    - _Requirements: 5.1, 5.2, 5.3_
  
  - [x] 11.2 Update output section with save button
    - Add Button for save functionality
    - Ensure output section is initially hidden
    - _Requirements: 8.1_
  
  - [x] 11.3 Add progress indicator for try-on processing
    - Add ProgressBar widget
    - Set visibility to GONE initially
    - _Requirements: 7.2_

- [ ] 12. Final checkpoint - Integration testing
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional property-based tests and can be skipped for faster MVP
- Each task references specific requirements for traceability
- TensorFlow Lite model file must be obtained separately (task 3.2)
- Checkpoints ensure incremental validation at key milestones
- All processing happens asynchronously to keep UI responsive
- Property tests validate universal correctness properties from the design document
