package com.example.allurea

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.allurea.R
import com.google.android.material.button.MaterialButton

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        // Setup back button
        findViewById<MaterialButton>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}