package com.example.allurea

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.allurea.models.*
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.firebase.firestore.FirebaseFirestore

class QuestionnaireActivity : AppCompatActivity() {

    private lateinit var progressIndicator: LinearProgressIndicator
    private lateinit var btnPrevious: MaterialButton
    private lateinit var btnNext: MaterialButton

    private lateinit var question1Card: View
    private lateinit var question2Card: View
    private lateinit var question3Card: View
    private lateinit var question4Card: View
    private lateinit var question5Card: View

    private var experienceGroup: RadioGroup? = null
    private var skinTypeGroup: RadioGroup? = null
    private var faceShapeGroup: RadioGroup? = null
    private var skinToneGroup: RadioGroup? = null
    private var undertoneGroup: RadioGroup? = null

    private lateinit var prefs: UserPreferences
    private var currentQuestionIndex = 0
    private val totalQuestions = 5

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_questionnaire)

        prefs = UserPreferences(this)
        
        initializeViews()
        loadQuestionsFromFirestore()
        updateProgressBar()
        showQuestion(0)
        setupClickListeners()
    }

    private fun loadQuestionsFromFirestore() {
        FirebaseFirestore.getInstance().collection("system").document("questionnaire").get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    findViewById<TextView>(R.id.tvQ1)?.text = doc.getString("q1") ?: "What's your makeup experience level?"
                    findViewById<TextView>(R.id.tvQ2)?.text = doc.getString("q2") ?: "What's your skin type?"
                    findViewById<TextView>(R.id.tvQ3)?.text = doc.getString("q3") ?: "What's your face shape?"
                    findViewById<TextView>(R.id.tvQ4)?.text = doc.getString("q4") ?: "What's your skin tone?"
                    findViewById<TextView>(R.id.tvQ5)?.text = doc.getString("q5") ?: "What's your undertone?"
                }
            }
    }

    private fun initializeViews() {
        val btnExit = findViewById<android.widget.ImageButton>(R.id.btnExit)
        btnExit.setOnClickListener { finish() }

        progressIndicator = findViewById(R.id.progressIndicator)
        btnPrevious = findViewById(R.id.btnPrevious)
        btnNext = findViewById(R.id.btnNext)

        question1Card = findViewById(R.id.question1Card)
        question2Card = findViewById(R.id.question2Card)
        question3Card = findViewById(R.id.question3Card)
        question4Card = findViewById(R.id.question4Card)
        question5Card = findViewById(R.id.question5Card)

        experienceGroup = findViewById(R.id.experienceGroup)
        skinTypeGroup = findViewById(R.id.skinTypeGroup)
        faceShapeGroup = findViewById(R.id.faceShapeGroup)
        skinToneGroup = findViewById(R.id.skinToneGroup)
        undertoneGroup = findViewById(R.id.undertoneGroup)
    }

    private fun showQuestion(index: Int) {
        question1Card.visibility = View.GONE
        question2Card.visibility = View.GONE
        question3Card.visibility = View.GONE
        question4Card.visibility = View.GONE
        question5Card.visibility = View.GONE

        val currentCard = when (index) {
            0 -> question1Card
            1 -> question2Card
            2 -> question3Card
            3 -> question4Card
            4 -> question5Card
            else -> question1Card
        }

        currentCard.visibility = View.VISIBLE
        btnPrevious.isEnabled = index > 0
        btnNext.text = if (index == totalQuestions - 1) "Finish" else "Next"
    }

    private fun updateProgressBar() {
        val progress = ((currentQuestionIndex + 1) * 100) / totalQuestions
        ObjectAnimator.ofInt(progressIndicator, "progress", progress).apply {
            duration = 300
            start()
        }
    }

    private fun setupClickListeners() {
        btnPrevious.setOnClickListener {
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--
                showQuestion(currentQuestionIndex)
                updateProgressBar()
            }
        }

        btnNext.setOnClickListener {
            if (validateCurrentQuestion()) {
                if (currentQuestionIndex < totalQuestions - 1) {
                    currentQuestionIndex++
                    showQuestion(currentQuestionIndex)
                    updateProgressBar()
                } else {
                    saveAndFinish()
                }
            } else {
                Toast.makeText(this, "Please select an option", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun validateCurrentQuestion(): Boolean {
        return when (currentQuestionIndex) {
            0 -> experienceGroup?.checkedRadioButtonId != -1
            1 -> skinTypeGroup?.checkedRadioButtonId != -1
            2 -> faceShapeGroup?.checkedRadioButtonId != -1
            3 -> skinToneGroup?.checkedRadioButtonId != -1
            4 -> undertoneGroup?.checkedRadioButtonId != -1
            else -> true
        }
    }

    private fun saveAndFinish() {
        // Collect all data and save it
        val experience = when (experienceGroup?.checkedRadioButtonId) {
            R.id.expBeginner -> ExperienceLevel.BEGINNER
            R.id.expIntermediate -> ExperienceLevel.INTERMEDIATE
            R.id.expAdvanced -> ExperienceLevel.ADVANCED
            else -> ExperienceLevel.BEGINNER
        }

        val skinType = when (skinTypeGroup?.checkedRadioButtonId) {
            R.id.skinDry -> SkinType.DRY
            R.id.skinOily -> SkinType.OILY
            R.id.skinCombination -> SkinType.COMBINATION
            R.id.skinNormal -> SkinType.NORMAL
            R.id.skinSensitive -> SkinType.SENSITIVE
            else -> SkinType.NORMAL
        }

        val faceShape = when (faceShapeGroup?.checkedRadioButtonId) {
            R.id.faceRound -> FaceShape.ROUND
            R.id.faceOval -> FaceShape.OVAL
            R.id.faceSquare -> FaceShape.SQUARE
            R.id.faceHeart -> FaceShape.HEART
            R.id.faceLong -> FaceShape.LONG
            else -> FaceShape.OVAL
        }

        val skinTone = when (skinToneGroup?.checkedRadioButtonId) {
            R.id.toneFair -> SkinTone.FAIR
            R.id.toneLight -> SkinTone.LIGHT
            R.id.toneMedium -> SkinTone.MEDIUM
            R.id.toneTan -> SkinTone.TAN
            R.id.toneDeep -> SkinTone.DEEP
            R.id.toneDark -> SkinTone.DARK
            else -> SkinTone.MEDIUM
        }

        val undertone = when (undertoneGroup?.checkedRadioButtonId) {
            R.id.undertoneCool -> Undertone.COOL
            R.id.undertoneWarm -> Undertone.WARM
            R.id.undertoneNeutral -> Undertone.NEUTRAL
            else -> Undertone.NEUTRAL
        }

        val profile = prefs.getUserProfile() ?: UserProfile()
        val updatedProfile = profile.copy(
            experienceLevel = experience,
            skinType = skinType,
            faceShape = faceShape,
            skinTone = skinTone,
            undertone = undertone,
            userId = "current_user" // Ensuring it's saved
        )

        prefs.saveUserProfile(updatedProfile)

        MaterialAlertDialogBuilder(this)
            .setTitle("All Set! ✨")
            .setMessage("Your profile has been updated with your choices.")
            .setPositiveButton("Awesome") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }
}
