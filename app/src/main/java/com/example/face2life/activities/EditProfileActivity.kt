package com.example.face2life.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.content.edit
import com.bumptech.glide.Glide
import com.example.face2life.R
import com.example.face2life.network.ApiClient
import com.yalantis.ucrop.UCrop
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class EditProfileActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView
    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etBio: EditText
    private lateinit var btnSave: Button

    private var selectedImageUri: Uri? = null
    private var cameraImageUri: Uri? = null

    private val prefs by lazy {
        getSharedPreferences("face2life", MODE_PRIVATE)
    }

    // 📂 Gallery
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                startCrop(result.data!!.data!!)
            }
        }

    // 📸 Camera (FULL QUALITY)
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK && cameraImageUri != null) {
                startCrop(cameraImageUri!!)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        imgProfile = findViewById(R.id.imgProfile)
        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etBio = findViewById(R.id.etBio)
        btnSave = findViewById(R.id.btnSave)

        etFullName.setText(prefs.getString("username", ""))
        etEmail.setText(prefs.getString("email", ""))
        etPhone.setText(prefs.getString("phone", ""))
        etBio.setText(prefs.getString("bio", ""))

        etEmail.isEnabled = false

        imgProfile.setOnClickListener { showImagePicker() }
        btnSave.setOnClickListener { saveProfile() }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        loadProfileImage()
    }

    private fun loadProfileImage() {
        val imagePath = prefs.getString("profile_image", null)
        if (!imagePath.isNullOrEmpty()) {
            Glide.with(this)
                .load(ApiClient.IMAGE_BASE_URL + imagePath.replace("uploads/", ""))
                .circleCrop()
                .placeholder(R.drawable.profile_placeholder)
                .into(imgProfile)
        } else {
            imgProfile.setImageResource(R.drawable.profile_placeholder)
        }
    }

    private fun showImagePicker() {
        AlertDialog.Builder(this)
            .setTitle("Change Profile Photo")
            .setItems(arrayOf("Camera", "Gallery")) { _, which ->
                if (which == 0) openCamera() else openGallery()
            }
            .show()
    }

    private fun openGallery() {
        galleryLauncher.launch(
            Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        )
    }

    private fun openCamera() {
        val imageFile = File(cacheDir, "camera_${System.currentTimeMillis()}.jpg")

        cameraImageUri = FileProvider.getUriForFile(
            this,
            "$packageName.fileprovider",
            imageFile
        )

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri)
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)

        cameraLauncher.launch(intent)
    }

    // ✂ Square crop (Instagram style)
    private fun startCrop(sourceUri: Uri) {
        val destinationUri =
            Uri.fromFile(File(cacheDir, "profile_${System.currentTimeMillis()}.jpg"))

        UCrop.of(sourceUri, destinationUri)
            .withAspectRatio(1f, 1f)
            .withMaxResultSize(800, 800)
            .start(this)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK && requestCode == UCrop.REQUEST_CROP) {
            val resultUri = UCrop.getOutput(data!!)
            if (resultUri != null) {
                selectedImageUri = resultUri
                Glide.with(this)
                    .load(resultUri)
                    .circleCrop()
                    .placeholder(R.drawable.profile_placeholder)
                    .into(imgProfile)
            }
        }
    }

    private fun saveProfile() {
        val name = etFullName.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val bio = etBio.text.toString().trim()

        if (name.isEmpty()) {
            etFullName.error = "Name required"
            return
        }

        if (phone.length != 10) {
            etPhone.error = "Enter 10 digit mobile number"
            return
        }

        prefs.edit {
            putString("username", name)
            putString("phone", phone)
            putString("bio", bio)
        }

        if (selectedImageUri == null) {
            Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            uploadProfileImage()
        }
    }

    private fun uploadProfileImage() {
        val file = File(cacheDir, selectedImageUri!!.lastPathSegment!!)
        if (!file.exists()) {
            Toast.makeText(this, "Image file not found", Toast.LENGTH_SHORT).show()
            return
        }

        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("image", file.name, requestFile)

        val userId = prefs.getInt("user_id", 0)
        val userIdPart =
            userId.toString().toRequestBody("text/plain".toMediaTypeOrNull())

        ApiClient.api.uploadProfileImage(body, userIdPart)
            .enqueue(object : Callback<Map<String, String>> {

                override fun onResponse(
                    call: Call<Map<String, String>>,
                    response: Response<Map<String, String>>
                ) {
                    if (response.isSuccessful && response.body()?.get("status") == "success") {

                        prefs.edit()
                            .putString("profile_image", response.body()!!["image"])
                            .apply()

                        Toast.makeText(
                            this@EditProfileActivity,
                            "Profile updated",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()
                    } else {
                        Toast.makeText(
                            this@EditProfileActivity,
                            "Upload failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                    Toast.makeText(
                        this@EditProfileActivity,
                        "Image upload failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}
