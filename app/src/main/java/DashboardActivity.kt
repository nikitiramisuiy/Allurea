package com.example.allurea

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.allurea.models.UserProfile
import com.example.allurea.models.SkinType
import com.example.allurea.models.FaceShape
import com.example.allurea.models.SkinTone
import com.example.allurea.models.Undertone
import com.example.allurea.models.ExperienceLevel
import com.google.android.material.card.MaterialCardView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class DashboardActivity : AppCompatActivity() {

    // User profile data
    private lateinit var userProfile: UserProfile

    // UI Elements
    private lateinit var profileImage: ImageView
    private lateinit var welcomeText: TextView
    private lateinit var userNameText: TextView
    private lateinit var levelIcon: ImageView
    private lateinit var levelNumber: TextView
    private lateinit var levelTitle: TextView
    private lateinit var xpProgress: View
    private lateinit var xpText: TextView
    private lateinit var dailyTipText: TextView



    private lateinit var tvGlamPoints: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        initializeViews()
        loadUserProfile()
        setupClickListeners()
        showWelcomeBackMessage()
    }

    override fun onResume() {
        super.onResume()
        loadGlamPoints()
    }

    private fun loadGlamPoints() {
        val prefs = getSharedPreferences("allurea_prefs", android.content.Context.MODE_PRIVATE)
        val currentXP = prefs.getInt("user_xp", 0)
        tvGlamPoints.text = "✨ Glam Points: $currentXP"
    }

    private fun initializeViews() {
        // Header views
        profileImage = findViewById(R.id.profileImage)
        welcomeText = findViewById(R.id.welcomeText)
        userNameText = findViewById(R.id.userNameText)
        tvGlamPoints = findViewById(R.id.tvGlamPoints)

        // Daily tip
        dailyTipText = findViewById(R.id.dailyTipText)

        // Daily tip
        dailyTipText = findViewById(R.id.dailyTipText)
    }

    private fun loadUserProfile() {
        val prefs = getSharedPreferences("allurea_prefs", android.content.Context.MODE_PRIVATE)
        
        val skinTypeStr = prefs.getString("skinType", "NORMAL") ?: "NORMAL"
        val faceShapeStr = prefs.getString("faceShape", "OVAL") ?: "OVAL"
        val skinToneStr = prefs.getString("skinTone", "MEDIUM") ?: "MEDIUM"
        val undertoneStr = prefs.getString("undertone", "NEUTRAL") ?: "NEUTRAL"
        val name = prefs.getString("user_name", "Beautiful") ?: "Beautiful"
        
        userProfile = UserProfile(
            skinType = try { SkinType.valueOf(skinTypeStr) } catch (e: Exception) { SkinType.NORMAL },
            faceShape = try { FaceShape.valueOf(faceShapeStr) } catch (e: Exception) { FaceShape.OVAL },
            skinTone = try { SkinTone.valueOf(skinToneStr) } catch (e: Exception) { SkinTone.MEDIUM },
            undertone = try { Undertone.valueOf(undertoneStr) } catch (e: Exception) { Undertone.NEUTRAL },
            experienceLevel = ExperienceLevel.BEGINNER,
            name = name,
            concerns = emptyList()
        )

        userNameText.text = "$name!"
    }



    private fun setupClickListeners() {
        findViewById<android.view.View>(R.id.btnHelp)?.setOnClickListener {
            startActivity(Intent(this, HelpActivity::class.java))
        }
        // Tutorials Card
        findViewById<MaterialCardView>(R.id.btnTutorial)?.setOnClickListener {
            openTutorials()
        }

        // AR Camera Card
        findViewById<MaterialCardView>(R.id.btnARCamera)?.setOnClickListener {
            openARCamera()
        }

        // Profile Card
        findViewById<MaterialCardView>(R.id.btnProfile)?.setOnClickListener {
            openProfile()
        }

        // About Card
        findViewById<MaterialCardView>(R.id.btnAbout)?.setOnClickListener {
            openAbout()
        }

        // Daily Tip Card (the pink banner)
        findViewById<MaterialCardView>(R.id.dailyTipCard)?.setOnClickListener {
            showDailyTipDialog()
        }

        // Logout Button
        findViewById<MaterialButton>(R.id.logoutButton)?.setOnClickListener {
            showLogoutConfirmation()
        }



        // Profile image click
        profileImage.setOnClickListener {
            openProfile()
        }
    }

    private fun openQuestionnaire() {
        Toast.makeText(this, "Opening Questionnaire...", Toast.LENGTH_SHORT).show()
        // Uncomment when QuestionnaireActivity exists:
        // val intent = Intent(this, QuestionnaireActivity::class.java)
        // intent.putExtra("isEditing", true)
        // intent.putExtra("userProfile", userProfile)
        // startActivityForResult(intent, REQUEST_QUESTIONNAIRE)
    }

    private fun openTutorials() {
        try {
            val intent = Intent(this, LearningPathActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Crash: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun openARCamera() {
        val intent = Intent(this, com.example.allurea.ar.ARCameraActivity::class.java)
        intent.putExtra("userProfile", userProfile)
        startActivity(intent)
    }

    private fun openProfile() {
        Toast.makeText(this, "Opening Profile...", Toast.LENGTH_SHORT).show()
        // Uncomment when ProfileActivity exists:
        // val intent = Intent(this, ProfileActivity::class.java)
        // intent.putExtra("userProfile", userProfile)
        // startActivity(intent)
    }

    private fun openAbout() {
        Toast.makeText(this, "Opening About...", Toast.LENGTH_SHORT).show()
        // Uncomment when AboutActivity exists:
        // val intent = Intent(this, AboutActivity::class.java)
        // startActivity(intent)
    }

    private fun showDailyTipDialog() {
        val tips = listOf(
            "Blend your foundation downward for a natural finish",
            "Use primer before foundation for longer-lasting makeup",
            "Curl lashes before applying mascara for better lift",
            "Apply concealer in a triangle shape under eyes",
            "Set makeup with setting spray for all-day wear",
            "Use a damp beauty sponge for streak-free foundation",
            "Exfoliate lips before applying lipstick",
            "Always remove makeup before bed",
            "Store makeup in a cool, dry place"
        )

        val randomTip = tips.random()

        MaterialAlertDialogBuilder(this)
            .setTitle("💡 Daily Beauty Tip")
            .setMessage(randomTip)
            .setPositiveButton("Thanks!") { dialog, _ -> dialog.dismiss() }
            .show()
    }



    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun showWelcomeBackMessage() {
        // Update welcome text based on time of day
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 0..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
        welcomeText.text = "$greeting,"
    }

    companion object {
        private const val REQUEST_QUESTIONNAIRE = 1001
    }
}

