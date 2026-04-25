# TensorFlow Lite Pose Detection Model

## Required Model File

This directory requires the PoseNet TensorFlow Lite model file for pose detection functionality.

**Required file:** `posenet_mobilenet_v1_100_257x257_multi_kpt_stripped.tflite`

## How to Obtain the Model

### Option 1: Download from TensorFlow Hub
1. Visit: https://tfhub.dev/tensorflow/lite-model/posenet/mobilenet/float/075/1/default/1
2. Download the TFLite model file
3. Rename it to: `posenet_mobilenet_v1_100_257x257_multi_kpt_stripped.tflite`
4. Place it in this directory (`app/src/main/assets/`)

### Option 2: Use TensorFlow Lite Model Maker
If you need to customize the model, you can use TensorFlow Lite Model Maker to create your own pose detection model.

### Option 3: Alternative PoseNet Models
You can also use other PoseNet variants from TensorFlow Hub:
- https://www.tensorflow.org/lite/examples/pose_estimation/overview
- Look for MobileNet-based PoseNet models with multi-keypoint detection

## Model Specifications

The model should:
- Input size: 257x257 pixels
- Output: 17 keypoints with (y, x, confidence) values
- Keypoint indices used by the app:
  - Index 5: Left shoulder
  - Index 6: Right shoulder
  - Index 11: Left hip
  - Index 12: Right hip

## Verification

After placing the model file, verify:
1. File name matches exactly: `posenet_mobilenet_v1_100_257x257_multi_kpt_stripped.tflite`
2. File is in the correct directory: `app/src/main/assets/`
3. File size is reasonable (typically 5-15 MB for this model)
4. Build the project to ensure the model is packaged correctly

## Next Steps

Once you've placed the model file:
1. Delete this instruction file (optional)
2. Build and run the app
3. Test the pose detection functionality with a clear frontal photo
