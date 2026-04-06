package com.example.allurea.ar

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.util.Size
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.allurea.R
import com.example.allurea.models.UserProfile
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import android.net.Uri
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

class ARCameraActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var overlayView: MakeupOverlayView
    private lateinit var chipGroup: ChipGroup
    private lateinit var cameraExecutor: ExecutorService
    private var userProfile: UserProfile? = null
    
    private lateinit var staticImageView: ImageView
    private lateinit var btnGallery: FloatingActionButton

    companion object {
        private const val CAMERA_PERMISSION_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ar_camera)

        userProfile = intent.getSerializableExtra("userProfile") as? UserProfile
        previewView = findViewById(R.id.cameraPreview)
        overlayView = findViewById(R.id.makeupOverlay)
        
        userProfile?.let { profile ->
            overlayView.applyUserSkinTone(profile.skinTone, profile.undertone)
        }
        
        chipGroup = findViewById(R.id.chipGroup)
        cameraExecutor = Executors.newSingleThreadExecutor()

        staticImageView = findViewById(R.id.staticImageView)
        btnGallery = findViewById(R.id.btnGallery)
        
        btnGallery.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        setupFeatureChips()

        findViewById<MaterialButton>(R.id.btnBack).setOnClickListener { finish() }

        if (hasCameraPermission()) startCamera()
        else requestCameraPermission()
    }

    private fun setupFeatureChips() {
        val features = mapOf(
            "💄 Lips"      to MakeupFeature.LIP_COLOR,
            "👁 Eyes"      to MakeupFeature.EYE_SHADOW,
            "✨ Foundation" to MakeupFeature.FOUNDATION,
            "🌸 Blush"     to MakeupFeature.BLUSH_CONTOUR
        )

        features.forEach { (label, feature) ->
            val chip = Chip(this).apply {
                text = label
                isCheckable = true
                isChecked = true
                setOnCheckedChangeListener { _, checked ->
                    val current = overlayView.activeFeatures.toMutableSet()
                    if (checked) current.add(feature) else current.remove(feature)
                    overlayView.activeFeatures = current
                }
            }
            chipGroup.addView(chip)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val analysis = ImageAnalysis.Builder()
                .setTargetResolution(Size(640, 480))
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor, FaceAnalyzer { faces, w, h ->
                        overlayView.updateFaces(faces, w, h)
                    })
                }
            try {
                cameraProvider.unbindAll()
                if (cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    cameraProvider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis)
                } else if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                    cameraProvider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                    Toast.makeText(this, "Front camera missing, using back camera.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "No cameras found. Auto-launching Gallery fallback.", Toast.LENGTH_LONG).show()
                    pickImageLauncher.launch("image/*")
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Camera failed to start. Auto-launching Gallery fallback.", Toast.LENGTH_LONG).show()
                pickImageLauncher.launch("image/*")
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { processStaticImage(it) }
    }

    private fun processStaticImage(uri: Uri) {
        try {
            ProcessCameraProvider.getInstance(this).get().unbindAll()

            previewView.visibility = android.view.View.GONE
            staticImageView.visibility = android.view.View.VISIBLE
            staticImageView.setImageURI(uri)
            
            overlayView.isMirrored = false

            val image = InputImage.fromFilePath(this, uri)
            val detector = FaceDetection.getClient(
                FaceDetectorOptions.Builder()
                    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                    .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                    .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
                    .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
                    .build()
            )

            detector.process(image)
                .addOnSuccessListener { faces ->
                    if (faces.isEmpty()) {
                        Toast.makeText(this, "No faces detected in this photo", Toast.LENGTH_SHORT).show()
                    }
                    staticImageView.post {
                        val drawable = staticImageView.drawable
                        if (drawable != null) {
                            val imgW = drawable.intrinsicWidth
                            val imgH = drawable.intrinsicHeight
                            overlayView.updateFaces(faces, imgW, imgH)
                        }
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Face analysis failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
        }
    }

    private fun hasCameraPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    private fun requestCameraPermission() =
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_CODE)

    override fun onRequestPermissionsResult(code: Int, perms: Array<String>, results: IntArray) {
        super.onRequestPermissionsResult(code, perms, results)
        if (code == CAMERA_PERMISSION_CODE && results.firstOrNull() == PackageManager.PERMISSION_GRANTED)
            startCamera()
        else
            Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}