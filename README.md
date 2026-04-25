# VirtualTry - Modules 2, 3, 4

This project now includes baseline implementations for:

- Module 2: cloth image intake validation and preprocessing hooks
- Module 3: AI try-on processing pipeline (ML Kit pose detection + person segmentation + garment compositing)
- Module 4: fit scoring/recommendation feedback + result save/share

## Key Files

- `app/src/main/java/com/myapp/virtualtry/MainActivity.java`
- `app/src/main/java/com/myapp/virtualtry/PoseDetectionEngine.java`
- `app/src/main/java/com/myapp/virtualtry/GarmentCompositor.java`
- `app/src/main/java/com/myapp/virtualtry/RecommendationEngine.java`
- `app/src/main/java/com/myapp/virtualtry/GarmentItem.java`
- `app/src/main/java/com/myapp/virtualtry/GarmentVariant.java`
- `app/src/main/java/com/myapp/virtualtry/PoseKeypoints.java`
- `app/src/main/java/com/myapp/virtualtry/TryOnParams.java`
- `app/src/main/java/com/myapp/virtualtry/GarmentAdapter.java`

## Run Unit Tests

```powershell
Set-Location "C:\Users\Lenovo\AndroidStudioProjects\Other\virtualtry"
.\gradlew.bat testDebugUnitTest --no-daemon
```

## Notes

- Pose detection now uses free on-device ML Kit Accurate Pose Detection.
- Person segmentation now uses free on-device ML Kit Selfie Segmentation to keep garments on body pixels.
- The compositor warps the garment to shoulder/hip landmarks and masks it to the detected person.
- Sharing now uses the generated result image from app cache through `FileProvider`.

