package com.example.face2life.activities

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R
import com.example.face2life.model.AnalyzeResponse
import com.example.face2life.network.ApiClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class AnalyzeActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private var isAnalyzing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analyze)

        progressBar = findViewById(R.id.progressBar)
        progressBar.visibility = View.VISIBLE

        val imagePath = intent.getStringExtra("imagePath")

        if (imagePath.isNullOrEmpty()) {
            Toast.makeText(this, "Image not received", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val originalFile = File(imagePath)

        if (!originalFile.exists() || originalFile.length() < 1000) {
            Toast.makeText(this, "Invalid image file", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 🔥 COMPRESS IMAGE (VERY IMPORTANT)
        val imageFile = compressImage(originalFile)

        val requestBody = imageFile.asRequestBody("image/*".toMediaType())
        val imagePart = MultipartBody.Part.createFormData(
            "image",
            imageFile.name,
            requestBody
        )

        analyzeImage(imagePart)
    }

    private fun analyzeImage(imagePart: MultipartBody.Part) {

        if (isAnalyzing) return
        isAnalyzing = true

        ApiClient.api.analyzeFace(imagePart)
            .enqueue(object : Callback<AnalyzeResponse> {

                override fun onResponse(
                    call: Call<AnalyzeResponse>,
                    response: Response<AnalyzeResponse>
                ) {
                    progressBar.visibility = View.GONE
                    isAnalyzing = false

                    if (!response.isSuccessful) {
                        Toast.makeText(
                            this@AnalyzeActivity,
                            "Server error: ${response.code()}",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                        return
                    }

                    val data = response.body()

                    if (data == null) {
                        Toast.makeText(
                            this@AnalyzeActivity,
                            "Invalid server response format.",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                        return
                    }

                    if (data.status != true) {
                        Toast.makeText(
                            this@AnalyzeActivity,
                            "Analysis failed on server.",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                        return
                    }

                    val intent = Intent(
                        this@AnalyzeActivity,
                        ResultActivity::class.java
                    )

                    intent.putExtra("pimples", data.pimples ?: "")
                    intent.putExtra("darkCircles", data.darkCircles ?: "")
                    intent.putExtra("skinTone", data.skinTone ?: "")

                    intent.putStringArrayListExtra(
                        "remedies",
                        ArrayList(data.remedies ?: emptyList())
                    )

                    startActivity(intent)
                    finish()
                }

                override fun onFailure(call: Call<AnalyzeResponse>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    isAnalyzing = false

                    Toast.makeText(
                        this@AnalyzeActivity,
                        "Request failed: ${t.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }
            })
    }

    // 🔥 IMAGE COMPRESSION HELPER
    private fun compressImage(file: File): File {
        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
        val compressedFile = File(cacheDir, "compressed_face.jpg")

        FileOutputStream(compressedFile).use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, out)
        }

        return compressedFile
    }
}
