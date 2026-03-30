package com.example.androidproject

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.Html
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class LeafAnalysisActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaf_analysis)

        val raw = intent.getStringExtra("analysis") ?: "{}"
        val imageUri = intent.getStringExtra("image_uri")

        val image = findViewById<ImageView>(R.id.analysisImageView)
        val diseaseView = findViewById<TextView>(R.id.diseaseView)
        val severityView = findViewById<TextView>(R.id.severityView)
        val descriptionView = findViewById<TextView>(R.id.descriptionView)
        val treatmentView = findViewById<TextView>(R.id.treatmentView)

        imageUri?.let { image.setImageURI(Uri.parse(it)) }

        val clean = raw.replace("```json", "").replace("```", "").trim()
        val json = JSONObject(clean)

        val disease = json.optString("disease", "Unknown")
        val severity = json.optString("severity", "Unknown")
        val description = json.optString("description", "No description available")
        val treatment = json.optString("treatment", "No treatment info")

        val diseaseColor = when (disease.lowercase()) {
            "healthy", "none" -> "#008A25"  // green
            else -> "#E53935"               // red
        }

        diseaseView.text = Html.fromHtml("<b>Disease:</b> <font color='$diseaseColor'>$disease</font>")
        severityView.text = Html.fromHtml("<b>Severity:</b> $severity")
        descriptionView.text = Html.fromHtml("<b>Description:</b><br>$description")
        treatmentView.text = Html.fromHtml("<b>Treatment:</b><br>$treatment")
    }
}
