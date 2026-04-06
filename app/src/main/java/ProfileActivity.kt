package com.example.allurea

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.allurea.models.UserProfile
import com.example.allurea.models.ExperienceLevel
import com.example.allurea.models.UserPreferences
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.EditText
import android.widget.LinearLayout
import java.util.Locale

class ProfileActivity : AppCompatActivity() {

    private lateinit var userProfile: UserProfile
    private lateinit var tvName: TextView
    private lateinit var tvSkinType: TextView
    private lateinit var tvFaceShape: TextView
    private lateinit var tvSkinTone: TextView
    private lateinit var tvUndertone: TextView
    private lateinit var tvLevel: TextView
    private lateinit var tvTutorials: TextView
    private lateinit var btnBack: MaterialButton
    private lateinit var btnEditProfile: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        initViews()

        userProfile = intent.getSerializableExtra("userProfile") as? UserProfile ?: run {
            Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupViews()
    }

    private fun initViews() {
        tvName = findViewById(R.id.tvName)
        tvSkinType = findViewById(R.id.tvSkinType)
        tvFaceShape = findViewById(R.id.tvFaceShape)
        tvSkinTone = findViewById(R.id.tvSkinTone)
        tvUndertone = findViewById(R.id.tvUndertone)
        tvLevel = findViewById(R.id.tvLevel)
        tvTutorials = findViewById(R.id.tvTutorials)
        btnBack = findViewById(R.id.btnBack)
        btnEditProfile = findViewById(R.id.btnEditProfile)
    }

    private fun setupViews() {
        val level = when (userProfile.experienceLevel) {
            ExperienceLevel.BEGINNER -> 1
            ExperienceLevel.INTERMEDIATE -> 2
            ExperienceLevel.ADVANCED -> 3
        }

        val levelName = when (userProfile.experienceLevel) {
            ExperienceLevel.BEGINNER -> "Beginner"
            ExperienceLevel.INTERMEDIATE -> "Intermediate"
            ExperienceLevel.ADVANCED -> "Advanced"
        }

        fun String.capitalizeFirst(): String {
            return if (this.isNotEmpty()) {
                this.substring(0, 1).uppercase(Locale.getDefault()) +
                        this.substring(1).lowercase(Locale.getDefault())
            } else {
                this
            }
        }

        val nameFromEmail = FirebaseAuth.getInstance().currentUser?.email?.substringBefore("@")?.capitalizeFirst() ?: "Gorgeous"
        val displayName = userProfile.name.takeIf { it.isNotEmpty() && it != "Beautiful" } ?: nameFromEmail
        
        tvName.text = displayName
        
        // Add click listener to edit name
        tvName.setOnClickListener {
            val input = EditText(this)
            input.setText(tvName.text)
            input.setSelection(input.text.length)
            
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            input.layoutParams = lp

            MaterialAlertDialogBuilder(this)
                .setTitle("Edit Your Name")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val newName = input.text.toString().trim()
                    if (newName.isNotEmpty()) {
                        tvName.text = newName
                        userProfile = userProfile.copy(name = newName)
                        
                        // Save locally and sync prefs to Firebase
                        UserPreferences(this).saveUserProfile(userProfile)
                        
                        // Also explicitly update the root name field in Firestore
                        val auth = FirebaseAuth.getInstance()
                        val db = FirebaseFirestore.getInstance()
                        auth.currentUser?.uid?.let { uid ->
                            db.collection("users").document(uid).update("name", newName)
                        }
                        
                        Toast.makeText(this, "Name updated!", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        tvSkinType.text = userProfile.skinType.name.capitalizeFirst()
        tvFaceShape.text = userProfile.faceShape.name.capitalizeFirst()
        tvSkinTone.text = userProfile.skinTone.name.capitalizeFirst()
        tvUndertone.text = userProfile.undertone.name.capitalizeFirst()
        tvLevel.text = levelName

        val sharedPref = getSharedPreferences("allurea_progress", MODE_PRIVATE)
        var tutorialsDone = 0
        for ((key, value) in sharedPref.all) {
            if (key.endsWith("_done") && value == true) {
                tutorialsDone++
            }
        }
        tvTutorials.text = tutorialsDone.toString()

        btnBack.setOnClickListener {
            finish()
        }

        btnEditProfile.setOnClickListener {
            val intent = Intent(this, QuestionnaireActivity::class.java)
            intent.putExtra("userProfile", userProfile)
            intent.putExtra("isEditing", true)
            startActivity(intent)
            finish()
        }
    }

    companion object {
        private const val REQUEST_QUESTIONNAIRE = 1001
    }
}