package com.example.allurea

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.allurea.models.*
import com.google.android.material.card.MaterialCardView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var userProfile: UserProfile
    private lateinit var welcomeText: TextView
    private lateinit var userNameText: TextView
    private lateinit var dailyTipText: TextView
    private lateinit var tvGlamPoints: TextView
    private lateinit var tvSkillTitle: TextView
    private lateinit var tvSkillTitleIcon: TextView
    private lateinit var auth: FirebaseAuth
    private lateinit var prefs: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        auth = FirebaseAuth.getInstance()
        prefs = UserPreferences(this)
        
        initializeViews()
    }

    override fun onResume() {
        super.onResume()
        // Refresh profile data every time we return to this screen
        loadUserProfile()
        setupClickListeners()
        showWelcomeBackMessage()
        loadGlamPoints()
    }

    private fun loadGlamPoints() {
        val currentXP = prefs.getXP()
        tvGlamPoints.text = "✨ Glam Points: $currentXP"
        
        when {
            currentXP < 450 -> {
                tvSkillTitle.text = "Beauty Novice"
                tvSkillTitleIcon.text = "🌱"
            }
            currentXP < 1000 -> {
                tvSkillTitle.text = "Glam Enthusiast"
                tvSkillTitleIcon.text = "✨"
            }
            else -> {
                tvSkillTitle.text = "Makeup Artist"
                tvSkillTitleIcon.text = "👑"
            }
        }
    }

    private fun initializeViews() {
        welcomeText = findViewById(R.id.welcomeText)
        userNameText = findViewById(R.id.userNameText)
        dailyTipText = findViewById(R.id.dailyTipText)
        tvGlamPoints = findViewById(R.id.tvGlamPoints)
        tvSkillTitle = findViewById(R.id.tvSkillTitle)
        tvSkillTitleIcon = findViewById(R.id.tvSkillTitleIcon)
    }

    private fun loadUserProfile() {
        // Load the saved profile from preferences
        userProfile = prefs.getUserProfile() ?: UserProfile(
            skinType = SkinType.NORMAL,
            faceShape = FaceShape.OVAL,
            skinTone = SkinTone.MEDIUM,
            undertone = Undertone.WARM,
            experienceLevel = ExperienceLevel.BEGINNER
        )
        
        // Get name from preferences or Firebase
        val email = auth.currentUser?.email
        val nameFromEmail = email?.substringBefore("@")?.capitalize() ?: "Gorgeous"
        
        if (userProfile.name.isNotEmpty() && userProfile.name != "Beautiful") {
            userNameText.text = "${userProfile.name}!"
        } else {
            userNameText.text = "$nameFromEmail!" // Fallback while loading
            val userId = auth.currentUser?.uid
            if (userId != null) {
                com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users").document(userId).get()
                    .addOnSuccessListener { doc ->
                        val firestoreName = doc.getString("name")
                        if (!firestoreName.isNullOrBlank()) {
                            userNameText.text = "$firestoreName!"
                            userProfile = userProfile.copy(name = firestoreName)
                            prefs.saveUserProfile(userProfile)
                        }
                    }
            }
        }
    }

    private fun setupClickListeners() {
        findViewById<android.view.View>(R.id.btnHelp)?.setOnClickListener {
            startActivity(Intent(this, HelpActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.btnTutorial)?.setOnClickListener {
            startActivity(Intent(this, TutorialListActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.btnARCamera)?.setOnClickListener {
            startActivity(Intent(this, com.example.allurea.ar.ARCameraActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.btnProfile)?.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("userProfile", userProfile)
            startActivity(intent)
        }

        findViewById<MaterialCardView>(R.id.btnAbout)?.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.logoutButton)?.setOnClickListener {
            auth.signOut()
            prefs.clearData()
            startActivity(Intent(this, WelcomeActivity::class.java))
            finish()
        }
    }

    private fun showWelcomeBackMessage() {
        welcomeText.text = "Good day,"
        dailyTipText.text = "💡 ${getPersonalizedDailyTip(userProfile)}"
    }

    private fun getPersonalizedDailyTip(profile: UserProfile): String {
        val tips = mutableListOf<String>()

        // General Tips
        tips.add("Always remove makeup before sleep!")
        tips.add("Clean your makeup brushes weekly to prevent breakouts.")
        tips.add("Apply sunscreen every day, even when it's cloudy!")
        tips.add("Blend your foundation down to your neck for a seamless look.")

        // Skin Type Tips
        when (profile.skinType) {
            SkinType.OILY -> {
                tips.add("Mattifying primer is your best friend for a shine-free T-zone.")
                tips.add("Use a translucent setting powder to lock your makeup in place.")
                tips.add("Blotting papers are great for touch-ups without adding cakey layers.")
            }
            SkinType.DRY -> {
                tips.add("Prepping with a hydrating serum helps your foundation glide on smoothly.")
                tips.add("Avoid heavy matte foundations; go for a dewy or luminous finish.")
                tips.add("A hydrating setting spray melts your makeup together beautifully.")
            }
            SkinType.COMBINATION -> {
                tips.add("Powder only the areas where you get oily, like your T-zone.")
                tips.add("Use a hydrating primer on your cheeks and a mattifying one on your nose.")
            }
            SkinType.SENSITIVE -> {
                tips.add("Always patch-test new products to avoid irritation.")
                tips.add("Look for fragrance-free and hypoallergenic makeup formulas.")
            }
            SkinType.NORMAL -> {
                tips.add("Your balanced skin can handle both dewy and matte finishes!")
            }
        }

        // Undertone Tips
        when (profile.undertone) {
            Undertone.WARM -> {
                tips.add("Gold highlighters and peach blushes look absolutely stunning on you.")
                tips.add("Earthy eyeshadow tones like terracotta and bronze complement your warm undertone.")
            }
            Undertone.COOL -> {
                tips.add("Silvery highlighters and true pink blushes make your skin pop.")
                tips.add("Jewel-toned eyeshadows like sapphire or amethyst flatter your cool undertones beautifully.")
            }
            Undertone.NEUTRAL -> {
                tips.add("You're lucky—you can pull off both silver and gold jewelry and highlighters!")
                tips.add("A classic berry lip color is universally flattering on neutral undertones.")
            }
        }

        // Face Shape Tips
        when (profile.faceShape) {
            FaceShape.ROUND -> tips.add("Apply blush slightly higher on your cheekbones to elongate your face.")
            FaceShape.OVAL -> tips.add("Your versatile face shape looks great with blush right on the apples of your cheeks.")
            FaceShape.SQUARE -> tips.add("Softening your jawline with a light contour beautifully complements your features.")
            FaceShape.HEART -> tips.add("Highlighting the center of your forehead balances your prominent cheekbones.")
            FaceShape.LONG -> tips.add("Apply blush horizontally across the apples of your cheeks to add width to your face.")
        }

        return tips.random()
    }
}
