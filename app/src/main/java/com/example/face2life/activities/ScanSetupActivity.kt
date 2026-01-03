package com.example.face2life.activities

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.face2life.R
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.io.File
import java.io.FileOutputStream

class ScanSetupActivity : AppCompatActivity() {

    private lateinit var imgFacePreview: ImageView
    private lateinit var btnCamera: Button
    private lateinit var btnGallery: Button
    private lateinit var btnAnalyze: Button

    private var imageFile: File? = null
    private var faceDetected = false
    private lateinit var cameraImageUri: Uri

    // ---------------- CAMERA LAUNCHER ----------------
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && imageFile != null) {
                val bitmap = BitmapFactory.decodeFile(imageFile!!.absolutePath)

                // Stop idle zoom animation
                imgFacePreview.clearAnimation()
                imgFacePreview.setImageBitmap(bitmap)

                detectFace(bitmap)
            }
        }

    // ---------------- GALLERY LAUNCHER ----------------
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                imageFile = copyUriToFile(uri)
                val bitmap = BitmapFactory.decodeFile(imageFile!!.absolutePath)

                // Stop idle zoom animation
                imgFacePreview.clearAnimation()
                imgFacePreview.setImageBitmap(bitmap)

                detectFace(bitmap)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan_setup)

        // Bind views
        imgFacePreview = findViewById(R.id.imgFacePreview)
        btnCamera = findViewById(R.id.btnCamera)
        btnGallery = findViewById(R.id.btnGallery)
        btnAnalyze = findViewById(R.id.btnAnalyze)

        btnAnalyze.isEnabled = false

        // 🔍 Idle zoom animation for placeholder
        imgFacePreview.startAnimation(
            AnimationUtils.loadAnimation(this, R.anim.zoom_in_out)
        )

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        btnCamera.setOnClickListener {
            if (hasCameraPermission()) openCamera()
        }

        btnGallery.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        btnAnalyze.setOnClickListener {
            if (!faceDetected || imageFile == null) {
                Toast.makeText(
                    this,
                    "Please select a clear face image.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val intent = Intent(this, AnalyzeActivity::class.java)
            intent.putExtra("imagePath", imageFile!!.absolutePath)
            startActivity(intent)
        }
    }

    // ---------------- FACE DETECTION ----------------
    private fun detectFace(bitmap: android.graphics.Bitmap) {

        faceDetected = false
        btnAnalyze.isEnabled = false

        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .build()

        val detector = FaceDetection.getClient(options)
        val image = InputImage.fromBitmap(bitmap, 0)

        detector.process(image)
            .addOnSuccessListener { faces ->
                detector.close()

                if (faces.isNotEmpty()) {
                    faceDetected = true
                    btnAnalyze.isEnabled = true
                    Toast.makeText(this, "Face detected", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "No face detected", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                detector.close()
                Toast.makeText(this, "Face detection failed", Toast.LENGTH_SHORT).show()
            }
    }

    // ---------------- CAMERA ----------------
    private fun openCamera() {
        imageFile = File(cacheDir, "camera_full.jpg")
        cameraImageUri = FileProvider.getUriForFile(
            this,
            "$packageName.provider",
            imageFile!!
        )

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri)
        cameraLauncher.launch(intent)
    }

    private fun hasCameraPermission(): Boolean {
        return if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            true
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                101
            )
            false
        }
    }

    // ---------------- FILE HELPERS ----------------
    private fun copyUriToFile(uri: Uri): File {
        val file = File(cacheDir, "gallery_image.jpg")
        contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }
        return file
    }
}
