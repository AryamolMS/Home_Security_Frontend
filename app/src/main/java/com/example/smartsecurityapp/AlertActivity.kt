package com.example.smartsecurityapp

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class AlertActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_alert)

        val imageView = findViewById<ImageView>(R.id.alertImage)
        val textView = findViewById<TextView>(R.id.alertText)

        val imageUrl = intent.getStringExtra("image_url")
        val time = intent.getStringExtra("time")
        val type = intent.getStringExtra("type")

        val displayText = "${type ?: "No Type"}\n${time ?: "No Time"}"
        textView.text = displayText

        if (!imageUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(imageUrl)
                .into(imageView)
        } else {
            imageView.setImageResource(android.R.drawable.ic_menu_report_image)
        }
    }
}