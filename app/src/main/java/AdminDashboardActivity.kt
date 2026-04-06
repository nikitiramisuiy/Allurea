package com.example.allurea

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.allurea.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        auth = FirebaseAuth.getInstance()

        findViewById<MaterialCardView>(R.id.btnManageTutorials).setOnClickListener {
            startActivity(Intent(this, AdminManageTutorialsActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.btnManageQuestionnaire).setOnClickListener {
            startActivity(Intent(this, AdminManageQuestionnaireActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.btnViewFeedback).setOnClickListener {
            startActivity(Intent(this, AdminViewFeedbackActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.btnManageUsers).setOnClickListener {
            startActivity(Intent(this, AdminManageUsersActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.adminLogoutButton).setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, WelcomeActivity::class.java))
            finish()
        }
    }
}
