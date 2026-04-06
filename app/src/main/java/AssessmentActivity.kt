package com.example.allurea

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AssessmentActivity : AppCompatActivity() {

    private lateinit var tutorialId: String
    private lateinit var tutorialName: String

    private val quizData = mapOf(
        "tut_beg_1" to Triple(
            "Which type of product is best to apply first for a smooth base?",
            listOf("Concealer", "Primer", "Setting Spray"),
            "Primer"
        ),
        "tut_int_1" to Triple(
            "Where should you primarily apply light concealer to brighten your face?",
            listOf("Under the eyes and center of forehead", "All over the cheeks", "Along the jawline"),
            "Under the eyes and center of forehead"
        ),
        "tut_adv_1" to Triple(
            "Why is a matte finish often preferred for a dramatic night look?",
            listOf("It washes off easier", "It photographs better without glare", "It requires less product"),
            "It photographs better without glare"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assessment)

        tutorialId = intent.getStringExtra("tutorial_id") ?: "tut_beg_1"
        tutorialName = intent.getStringExtra("tutorial_name") ?: "Tutorial"

        val tvTutorialNameTitle = findViewById<TextView>(R.id.tvTutorialNameTitle)
        tvTutorialNameTitle.text = "Testing your knowledge on: $tutorialName"

        val quizInfo = quizData[tutorialId] ?: quizData["tut_beg_1"]!!

        val tvQuizQuestion = findViewById<TextView>(R.id.tvQuizQuestion)
        val rbOption1 = findViewById<RadioButton>(R.id.rbOption1)
        val rbOption2 = findViewById<RadioButton>(R.id.rbOption2)
        val rbOption3 = findViewById<RadioButton>(R.id.rbOption3)
        
        tvQuizQuestion.text = quizInfo.first
        rbOption1.text = quizInfo.second[0]
        rbOption2.text = quizInfo.second[1]
        rbOption3.text = quizInfo.second[2]

        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)
        val rgAnswers = findViewById<RadioGroup>(R.id.rgAnswers)
        val ratingBar = findViewById<RatingBar>(R.id.ratingBar)

        btnSubmit.setOnClickListener {
            val selectedId = rgAnswers.checkedRadioButtonId
            if (selectedId == -1) {
                android.widget.Toast.makeText(this, "Please select an answer for the quiz!", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (ratingBar.rating == 0f) {
                android.widget.Toast.makeText(this, "Please rate your confidence!", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedRb = findViewById<RadioButton>(selectedId)
            val isCorrect = selectedRb.text == quizInfo.third

            if (isCorrect) {
                // Award points and save
                saveProgressAndAwardXP()
                saveFeedback()
                showSuccessDialog()
            } else {
                android.widget.Toast.makeText(this, "Incorrect answer, try again!", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveProgressAndAwardXP() {
        // Save Tutorial Completion
        getSharedPreferences("allurea_progress", Context.MODE_PRIVATE)
            .edit()
            .remove("${tutorialId}_step")
            .putBoolean("${tutorialId}_done", true)
            .apply()

        // Give fake XP for gamification impression 
        val prefs = getSharedPreferences("allurea_prefs", Context.MODE_PRIVATE)
        val currentXP = prefs.getInt("user_xp", 0)
        prefs.edit().putInt("user_xp", currentXP + 150).apply() // COMPLETE_QUIZ XP

        // Sync local changes to Firebase Firestore instantly
        FirebaseSyncManager.syncToFirebase(this)
    }

    private fun showSuccessDialog() {
        val dialog = AlertDialog.Builder(this)
            .setTitle("🎉 Brilliant!")
            .setMessage("You passed the assessment and earned +150 XP! Keep up the great practice.")
            .setCancelable(false)
            .setPositiveButton("Claim XP") { _, _ ->
                android.widget.Toast.makeText(this, "✨ +150 XP Added to your Profile! ✨", android.widget.Toast.LENGTH_LONG).show()
                val intent = Intent(this, TutorialListActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
                finish()
            }
            .create()
        dialog.show()
    }

    private fun saveFeedback() {
        val ratingBar = findViewById<RatingBar>(R.id.ratingBar)
        val rating = ratingBar.rating
        val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: "Unknown"
        val feedbackMap = hashMapOf(
            "userEmail" to userEmail,
            "tutorialId" to tutorialId,
            "tutorialName" to tutorialName,
            "rating" to rating,
            "timestamp" to System.currentTimeMillis()
        )
        FirebaseFirestore.getInstance().collection("feedback").add(feedbackMap)
    }
}
