package com.example.allurea

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.allurea.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore

class AdminManageQuestionnaireActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var etQ1: TextInputEditText
    private lateinit var etQ2: TextInputEditText
    private lateinit var etQ3: TextInputEditText
    private lateinit var etQ4: TextInputEditText
    private lateinit var etQ5: TextInputEditText
    private lateinit var btnSave: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_manage_questionnaire)

        etQ1 = findViewById(R.id.etQ1)
        etQ2 = findViewById(R.id.etQ2)
        etQ3 = findViewById(R.id.etQ3)
        etQ4 = findViewById(R.id.etQ4)
        etQ5 = findViewById(R.id.etQ5)
        btnSave = findViewById(R.id.btnSaveQuestionnaire)

        // Add Back Button Support
        findViewById<android.view.View>(R.id.btnBack).setOnClickListener { finish() }

        loadQuestions()

        btnSave.setOnClickListener { saveQuestions() }
    }

    private fun loadQuestions() {
        db.collection("system").document("questionnaire").get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    etQ1.setText(doc.getString("q1") ?: "What's your makeup experience level?")
                    etQ2.setText(doc.getString("q2") ?: "What's your skin type?")
                    etQ3.setText(doc.getString("q3") ?: "What's your face shape?")
                    etQ4.setText(doc.getString("q4") ?: "What's your skin tone?")
                    etQ5.setText(doc.getString("q5") ?: "What's your undertone?")
                } else {
                    etQ1.setText("What's your makeup experience level?")
                    etQ2.setText("What's your skin type?")
                    etQ3.setText("What's your face shape?")
                    etQ4.setText("What's your skin tone?")
                    etQ5.setText("What's your undertone?")
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load questions", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveQuestions() {
        val qMap = hashMapOf(
            "q1" to etQ1.text.toString().trim(),
            "q2" to etQ2.text.toString().trim(),
            "q3" to etQ3.text.toString().trim(),
            "q4" to etQ4.text.toString().trim(),
            "q5" to etQ5.text.toString().trim()
        )

        db.collection("system").document("questionnaire")
            .set(qMap)
            .addOnSuccessListener {
                Toast.makeText(this, "Questions saved successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save questions", Toast.LENGTH_SHORT).show()
            }
    }
}
