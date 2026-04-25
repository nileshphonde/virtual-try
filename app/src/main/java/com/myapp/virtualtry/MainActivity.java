package com.myapp.virtualtry;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerationConfig;
import com.google.firebase.ai.type.GenerativeBackend;
import com.google.firebase.ai.type.ImagePart;
import com.google.firebase.ai.type.Part;
import com.google.firebase.ai.type.ResponseModality;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int PERMISSION_CODE = 1000;

    // TODO: Ensure this API Key is from Google AI Studio (AI Studio > Get API Key)
    private static final String GEMINI_API_KEY = "AIzaSyCBeoUSDRhyTDVNyzvTNNII5g56oE1aIt8";

    private ImageView ivUserPhoto, ivClothPhoto, ivResultPhoto;
    private MaterialButton btnUploadPhoto, btnTakePhoto, btnTryOn, btnSave, btnAiEdit;
    private MaterialButton btnUploadClothGallery, btnTakeClothPhoto;
    private LinearProgressIndicator progressAiEdit;
    private CircularProgressIndicator progressTryOn;
    private EditText etAiPrompt;
    private TextView tvStatus;

    private Uri imageUri;
    private Bitmap userBitmap, clothBitmap, resultBitmap, editedBitmap;
    private final Executor executor = Executors.newSingleThreadExecutor();
    private GenerativeModelFutures generativeModel;

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImage = result.getData().getData();
                    try {
                        userBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImage);
                        ivUserPhoto.setImageBitmap(userBitmap);
                        ivUserPhoto.setVisibility(View.VISIBLE);
                        findViewById(R.id.ll_upload_placeholder).setVisibility(View.GONE);
                        updateTryOnButtonState();
                    } catch (IOException e) {
                        Log.e(TAG, "Error loading gallery image", e);
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    try {
                        userBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                        ivUserPhoto.setImageBitmap(userBitmap);
                        ivUserPhoto.setVisibility(View.VISIBLE);
                        findViewById(R.id.ll_upload_placeholder).setVisibility(View.GONE);
                        updateTryOnButtonState();
                    } catch (IOException e) {
                        Log.e(TAG, "Error loading camera image", e);
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> clothGalleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImage = result.getData().getData();
                    try {
                        clothBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImage);
                        ivClothPhoto.setImageBitmap(clothBitmap);
                        ivClothPhoto.setVisibility(View.VISIBLE);
                        findViewById(R.id.ll_cloth_placeholder).setVisibility(View.GONE);
                        updateTryOnButtonState();
                    } catch (IOException e) {
                        Log.e(TAG, "Error loading cloth gallery image", e);
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> clothCameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    try {
                        clothBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                        ivClothPhoto.setImageBitmap(clothBitmap);
                        ivClothPhoto.setVisibility(View.VISIBLE);
                        findViewById(R.id.ll_cloth_placeholder).setVisibility(View.GONE);
                        updateTryOnButtonState();
                    } catch (IOException e) {
                        Log.e(TAG, "Error loading cloth camera image", e);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
        initAiModel();
    }

    private void initViews() {
        ivUserPhoto = findViewById(R.id.iv_user_photo);
        ivClothPhoto = findViewById(R.id.iv_cloth_photo);
        ivResultPhoto = findViewById(R.id.iv_output);
        btnUploadPhoto = findViewById(R.id.btn_upload_gallery);
        btnTakePhoto = findViewById(R.id.btn_take_photo);
        btnUploadClothGallery = findViewById(R.id.btn_upload_cloth_gallery);
        btnTakeClothPhoto = findViewById(R.id.btn_take_cloth_photo);
        btnTryOn = findViewById(R.id.btn_try_on);
        btnSave = findViewById(R.id.btn_save);
        btnAiEdit = findViewById(R.id.btn_ai_edit);
        progressAiEdit = findViewById(R.id.progress_ai_edit);
        progressTryOn = findViewById(R.id.progress_try_on);
        etAiPrompt = findViewById(R.id.et_ai_prompt);
        tvStatus = findViewById(R.id.tv_feedback_message);

        // Wiring the dismiss button
        findViewById(R.id.tv_feedback_dismiss).setOnClickListener(v -> 
            findViewById(R.id.ll_feedback_banner).setVisibility(View.GONE));
    }

    private void setupListeners() {
        btnUploadPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        });

        btnTakePhoto.setOnClickListener(v -> {
            if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED) {
                String[] permission = {Manifest.permission.CAMERA};
                requestPermissions(permission, PERMISSION_CODE);
            } else {
                openCamera(cameraLauncher);
            }
        });

        btnUploadClothGallery.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            clothGalleryLauncher.launch(intent);
        });

        btnTakeClothPhoto.setOnClickListener(v -> {
            if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_DENIED) {
                String[] permission = {Manifest.permission.CAMERA};
                requestPermissions(permission, PERMISSION_CODE);
            } else {
                openCamera(clothCameraLauncher);
            }
        });

        btnTryOn.setOnClickListener(v -> performTryOn());
        btnAiEdit.setOnClickListener(v -> performAiEdit());
        btnSave.setOnClickListener(v -> saveImageToGallery());
        
        // Try Another button
        findViewById(R.id.btn_retake).setOnClickListener(v -> {
            findViewById(R.id.ll_output_section).setVisibility(View.GONE);
            resultBitmap = null;
            editedBitmap = null;
            ivResultPhoto.setImageDrawable(null);
            showFeedback("Ready for next try!");
        });
    }

    private void initAiModel() {
        try {
            // Fix: Initialize Firebase with Google AI backend settings to bypass Vertex AI requirement errors
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseOptions options = new FirebaseOptions.Builder()
                        .setApiKey(GEMINI_API_KEY)
                        .setApplicationId("com.myapp.virtualtry")
                        .setProjectId("virtualtry-demo")
                        .build();
                FirebaseApp.initializeApp(this, options);
            }

            // Forced Backend: Using Google AI backend for "Nano Banana" image capabilities
            GenerativeModel aiModel = FirebaseAI.getInstance(GenerativeBackend.googleAI()).generativeModel(
                    "gemini-2.5-flash-image", // Nano Banana
                    new GenerationConfig.Builder()
                            .setResponseModalities(Arrays.asList(ResponseModality.TEXT, ResponseModality.IMAGE))
                            .build()
            );
            generativeModel = GenerativeModelFutures.from(aiModel);
        } catch (Exception e) {
            Log.e(TAG, "AI Model Init Failed", e);
            showFeedback("AI Init Error: " + e.getMessage());
        }
    }

    private void openCamera(ActivityResultLauncher<Intent> launcher) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "New Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From the Camera");
        imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
        launcher.launch(cameraIntent);
    }

    private void updateTryOnButtonState() {
        btnTryOn.setEnabled(userBitmap != null && clothBitmap != null);
    }

    private void performTryOn() {
        if (userBitmap == null || clothBitmap == null) {
            showFeedback("Please upload both photos");
            return;
        }

        progressTryOn.setVisibility(View.VISIBLE);
        btnTryOn.setEnabled(false);

        executor.execute(() -> {

            PoseDetectionEngine poseEngine = null;
            SelfieSegmentationEngine segmentEngine = null;

            try {
                poseEngine = new PoseDetectionEngine();
                segmentEngine = new SelfieSegmentationEngine();
                GarmentCompositor compositor = new GarmentCompositor(this);

                // 🔍 Step 1: Detect pose
                PoseKeypoints pose = poseEngine.detectPose(userBitmap);

                // 🔍 Step 2: Get mask
                Bitmap mask = segmentEngine.getPersonMask(userBitmap);

                // 🚨 Step 3: Validate
                if (pose == null || mask == null) {
                    runOnUiThread(() -> showFeedback("Pose or segmentation failed"));
                    return;
                }

                // 🔥 DEBUG LOGS (VERY IMPORTANT)
                Log.d(TAG, "LS: " + pose.getLeftShoulder());
                Log.d(TAG, "RS: " + pose.getRightShoulder());
                Log.d(TAG, "Neck: " + pose.getNeck());
                Log.d(TAG, "LH: " + pose.getLeftHip());
                Log.d(TAG, "RH: " + pose.getRightHip());
// 🚀 Step 4: Change shirt color instead of overlay
                resultBitmap = new ShirtColorChanger()
                        .changeColor(userBitmap, mask, Color.BLUE, pose);



                // 🚀 Step 4: Compose
//                resultBitmap = compositor.compose(
//                        userBitmap,
//                        clothBitmap,
//                        mask,
//                        pose,
//                        1.0f,   // scale
//                        0f,     // rotation
//                        0f,     // offsetX
//                        0f      // offsetY
//                );

                // 🖼 Step 5: Update UI
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    if (resultBitmap != null) {
                        ivResultPhoto.setImageBitmap(resultBitmap);
                        findViewById(R.id.ll_output_section).setVisibility(View.VISIBLE);
                        showFeedback("Try-on complete!");
                    } else {
                        showFeedback("Compositing failed");
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Try-on error", e);

                runOnUiThread(() ->
                        showFeedback("Error: " + e.getMessage())
                );

            } finally {
                if (poseEngine != null) poseEngine.close();
                if (segmentEngine != null) segmentEngine.close();

                runOnUiThread(() -> {
                    progressTryOn.setVisibility(View.GONE);
                    btnTryOn.setEnabled(true);
                });
            }
        });
    }

    private void performTryOnOld() {
        if (userBitmap == null || clothBitmap == null) {
            showFeedback("Please upload both photos");
            return;
        }

        progressTryOn.setVisibility(View.VISIBLE);
        btnTryOn.setEnabled(false);

        executor.execute(() -> {
            PoseDetectionEngine poseEngine = new PoseDetectionEngine();
            SelfieSegmentationEngine segmentEngine = new SelfieSegmentationEngine();
            GarmentCompositor compositor = new GarmentCompositor(this);

            try {
                PoseKeypoints pose = poseEngine.detectPose(userBitmap);
                Bitmap mask = segmentEngine.getPersonMask(userBitmap);

                if (pose != null) {
                    resultBitmap = compositor.compose(userBitmap, clothBitmap, mask, pose, 1.0f, 0f, 0f, 0f);

                    runOnUiThread(() -> {
                        if (resultBitmap != null) {
                            ivResultPhoto.setImageBitmap(resultBitmap);
                            findViewById(R.id.ll_output_section).setVisibility(View.VISIBLE);
                            showFeedback("Try-on complete!");
                        } else {
                            showFeedback("Failed to composite garment");
                        }
                    });
                } else {
                    runOnUiThread(() -> showFeedback("No person detected in photo"));
                }
            } catch (Exception e) {
                Log.e(TAG, "Try-on error", e);
                runOnUiThread(() -> showFeedback("Error: " + e.getMessage()));
            } finally {
                poseEngine.close();
                segmentEngine.close();
                runOnUiThread(() -> {
                    progressTryOn.setVisibility(View.GONE);
                    btnTryOn.setEnabled(true);
                });
            }
        });
    }

    private void performAiEdit() {
        String prompt = etAiPrompt.getText().toString();
        if (resultBitmap == null || prompt.isEmpty()) {
            showFeedback("Enter a prompt first");
            return;
        }

        if (generativeModel == null) {
            showFeedback("AI model not ready. Check your API key.");
            return;
        }

        progressAiEdit.setVisibility(View.VISIBLE);
        btnAiEdit.setEnabled(false);

        Content content = new Content.Builder()
                .addImage(resultBitmap)
                .addText("Edit this image based on: " + prompt)
                .build();

        ListenableFuture<GenerateContentResponse> response = generativeModel.generateContent(content);

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                runOnUiThread(() -> {
                    progressAiEdit.setVisibility(View.GONE);
                    btnAiEdit.setEnabled(true);
                    
                    boolean imageFound = false;
                    if (!result.getCandidates().isEmpty()) {
                        for (Part part : result.getCandidates().get(0).getContent().getParts()) {
                            if (part instanceof ImagePart) {
                                editedBitmap = ((ImagePart) part).getImage();
                                ivResultPhoto.setImageBitmap(editedBitmap);
                                showFeedback("AI Magic applied!");
                                imageFound = true;
                                break;
                            }
                        }
                    }
                    if (!imageFound) {
                        showFeedback("AI response received but no image was generated.");
                    }
                });
            }

            @Override
            public void onFailure(Throwable t) {
                runOnUiThread(() -> {
                    progressAiEdit.setVisibility(View.GONE);
                    btnAiEdit.setEnabled(true);
                    showFeedback("AI Edit failed: " + t.getMessage());
                });
            }
        }, executor);
    }

    private void showFeedback(String message) {
        runOnUiThread(() -> {
            findViewById(R.id.ll_feedback_banner).setVisibility(View.VISIBLE);
            if (tvStatus != null) {
                tvStatus.setText(message);
            }
        });
    }

    private void saveImageToGallery() {
        Bitmap bitmapToSave = editedBitmap != null ? editedBitmap : resultBitmap;
        if (bitmapToSave == null) return;

        try {
            OutputStream fos;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, "VirtualTry_" + System.currentTimeMillis() + ".jpg");
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES);
                Uri imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
                if (imageUri == null) {
                    showFeedback("Save failed");
                    return;
                }
                fos = getContentResolver().openOutputStream(imageUri);
            } else {
                String imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString();
                File image = new File(imagesDir, "VirtualTry_" + System.currentTimeMillis() + ".jpg");
                fos = new FileOutputStream(image);
            }
            if (fos != null) {
                bitmapToSave.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                fos.close();
                showFeedback("Image saved successfully");
            } else {
                showFeedback("Save failed");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving image", e);
            showFeedback("Save failed");
        }
    }
}
