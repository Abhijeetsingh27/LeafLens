package com.example.androidproject

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class Upload : AppCompatActivity() {

    private lateinit var uploadBox: FrameLayout
    private lateinit var uploadText: TextView
    private lateinit var btnGallery: Button
    private lateinit var btnCamera: Button
    private lateinit var analyzeButton: Button
    private lateinit var previewImage: ImageView

    private var imageUri: Uri? = null
    private var cameraImageUri: Uri? = null

    private val client = OkHttpClient()

    private val API_KEY = "AIzaSyArbZZ4zm-0JIjeSYnFHmN0zBhwTXRwaDg"

    // --------------------- PERMISSIONS ------------------------
    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            if (it) openCamera() else showToast("Camera permission denied")
        }

    private val galleryPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            if (it) openGallery() else showToast("Storage permission required")
        }

    // --------------------- RESULT HANDLERS ------------------------
    private val pickVisualMediaLauncher =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {
            if (it != null) {
                setImage(it, "Image selected from gallery ✅")
            }
        }

    private val getContentLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) {
            if (it != null) {
                setImage(it, "Image selected from gallery ✅")
            }
        }

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && cameraImageUri != null) {
                setImage(cameraImageUri!!, "Photo captured successfully ✅")
            }
        }

    // --------------------- ON CREATE ------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload)

        uploadBox = findViewById(R.id.uploadBox)
        uploadText = findViewById(R.id.uploadText)
        btnGallery = findViewById(R.id.btnGallery)
        btnCamera = findViewById(R.id.btnCamera)
        analyzeButton = findViewById(R.id.analyzeButton)
        previewImage = findViewById(R.id.previewImage)

        btnGallery.setOnClickListener { requestOrOpenGallery() }
        btnCamera.setOnClickListener { requestOrOpenCamera() }
        uploadBox.setOnClickListener { requestOrOpenGallery() }

        analyzeButton.setOnClickListener {
            if (imageUri == null) showToast("Select an image first!")
            else analyzeImageWithGemini(imageUri!!)
        }
    }

    // --------------------- HELPERS ------------------------
    private fun requestOrOpenGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) openGallery()
        else if (checkGalleryPermission()) openGallery()
        else requestGalleryPermission()
    }

    private fun requestOrOpenCamera() {
        if (!isCameraAvailable()) return showToast("Camera not available")
        if (checkCameraPermission()) openCamera()
        else requestCameraPermission()
    }

    private fun setImage(uri: Uri, msg: String) {
        imageUri = uri
        previewImage.setImageURI(uri)
        previewImage.visibility = ImageView.VISIBLE
        uploadText.text = msg
    }

    private fun showToast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun checkCameraPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED

    private fun checkGalleryPermission() =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED

    private fun requestCameraPermission() =
        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)

    private fun requestGalleryPermission() =
        galleryPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)

    private fun isCameraAvailable() =
        packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)

    private fun openGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pickVisualMediaLauncher.launch(
                androidx.activity.result.PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        } else {
            getContentLauncher.launch("image/*")
        }
    }

    private fun openCamera() {
        val file = createImageFile() ?: return
        val uri = FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            file
        )
        cameraImageUri = uri
        cameraLauncher.launch(uri)
    }

    private fun createImageFile(): File? {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        return File.createTempFile("IMG_$timeStamp", ".jpg", getExternalFilesDir(Environment.DIRECTORY_PICTURES))
    }

    // --------------------- BASE64 ------------------------
    private fun uriToBase64(uri: Uri) = contentResolver.openInputStream(uri)!!.readBytes()
        .let { android.util.Base64.encodeToString(it, android.util.Base64.NO_WRAP) }

    // --------------------- GEMINI ------------------------
    private fun analyzeImageWithGemini(uri: Uri) {
        val base64Image = uriToBase64(uri)

        CoroutineScope(Dispatchers.IO).launch {

            val prompt = """
                You are an agricultural plant disease expert.
                Analyze the provided leaf image and respond with ONLY valid JSON:
                {
                  "disease": "",
                  "severity": "",
                  "description": "",
                  "treatment": ""
                }
                Do not include backticks, explanations or code fencing.
            """.trimIndent()

            val json = JSONObject().apply {
                put("contents", JSONArray().put(
                    JSONObject().put("parts", JSONArray()
                        .put(
                            JSONObject().put(
                                "inline_data", JSONObject()
                                    .put("mime_type", "image/jpeg")
                                    .put("data", base64Image)
                            )
                        )
                        .put(JSONObject().put("text", prompt))
                    )
                ))
            }

            val response = client.newCall(
                Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1/models/gemini-2.0-flash:generateContent?key=$API_KEY")
                    .post(json.toString().toRequestBody("application/json".toMediaType()))
                    .build()
            ).execute()

            val output = response.body?.string()

            if (!response.isSuccessful || output == null) {
                withContext(Dispatchers.Main) { showToast("AI Error: $output") }
                return@launch
            }

            val result = JSONObject(output)
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim()

            withContext(Dispatchers.Main) {
                val intent = Intent(this@Upload, LeafAnalysisActivity::class.java)
                intent.putExtra("analysis", result)
                intent.putExtra("image_uri", uri.toString())
                startActivity(intent)
            }
        }
    }
}
