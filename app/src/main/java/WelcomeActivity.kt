package com.example.allurea

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth

class WelcomeActivity : AppCompatActivity() {

    private lateinit var getStartedButton: MaterialButton
    private lateinit var adminLoginLink: TextView
    private lateinit var welcomeIllustration: ImageView
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()

        // Initialize views
        getStartedButton = findViewById(R.id.getStartedButton)
        adminLoginLink = findViewById(R.id.adminLoginLink)
        welcomeIllustration = findViewById(R.id.welcomeIllustration)

        // Check if user is already logged in
        checkCurrentUser()

        // Add animations
        addAnimations()

        // Set click listeners
        setupClickListeners()
    }

    private fun checkCurrentUser() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            if (currentUser.email == "admin@allurea.com") {
                startActivity(Intent(this, AdminDashboardActivity::class.java))
            } else {
                startActivity(Intent(this, MainActivity::class.java))
            }
            finish()
        }
    }

    private fun addAnimations() {
        val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        welcomeIllustration.startAnimation(fadeIn)

        Handler(Looper.getMainLooper()).postDelayed({
            getStartedButton.visibility = View.VISIBLE
            getStartedButton.startAnimation(fadeIn)
        }, 300)

        Handler(Looper.getMainLooper()).postDelayed({
            adminLoginLink.visibility = View.VISIBLE
            adminLoginLink.startAnimation(fadeIn)
        }, 600)
    }

    private fun setupClickListeners() {
        getStartedButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }

        adminLoginLink.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("IS_ADMIN", true)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }
}