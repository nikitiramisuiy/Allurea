package com.example.allurea

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class SelectTutorialActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_select_tutorial)

            val tutorialId   = intent.getStringExtra("tutorial_id") ?: "tutorial_1"
            val tutorialName = intent.getStringExtra("tutorial_name") ?: "Tutorial"
            val totalSteps   = intent.getIntExtra("total_steps", 6)

            val prefs     = getSharedPreferences("allurea_progress", Context.MODE_PRIVATE)
            val savedStep = prefs.getInt("${tutorialId}_step", 0)
            val hasSaved  = savedStep > 0

            val btnStartTutorial = findViewById<Button>(R.id.btnStartTutorial)
            val btnBack          = findViewById<Button>(R.id.btnBack)

            val tvTutorialIcon = findViewById<TextView>(R.id.tvTutorialIcon)
            val tvTutorialName = findViewById<TextView>(R.id.tvTutorialName)
            val tvTutorialDesc = findViewById<TextView>(R.id.tvTutorialDesc)
            val tvAboutDesc    = findViewById<TextView>(R.id.tvAboutDesc)
            val tvProducts     = findViewById<TextView>(R.id.tvProducts)

            val iconText = intent.getStringExtra("tutorial_icon") ?: "✨"
            val descText = intent.getStringExtra("tutorial_desc") ?: "$totalSteps Steps"

            tvTutorialIcon?.text = iconText
            tvTutorialName?.text = tutorialName
            tvTutorialDesc?.text = descText

            tvAboutDesc?.text = "Get ready to master $tutorialName! Follow these step-by-step instructions to achieve the perfect look for your skill level."
            tvProducts?.text = "• Basic Makeup Kit\n• Skin Prep Essentials\n• Desired Palette"

            btnStartTutorial?.setOnClickListener {
                val currentSavedStep = prefs.getInt("${tutorialId}_step", 0)
                if (currentSavedStep > 0) {
                    showContinueDialog(tutorialId, tutorialName, totalSteps, currentSavedStep)
                } else {
                    startTutorial(tutorialId, tutorialName, totalSteps, startStep = 1)
                }
            }

            btnBack?.setOnClickListener { finish() }
        } catch (e: Exception) {
            android.widget.Toast.makeText(this, "Crash in SelectTutorial: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            e.printStackTrace()
            finish()
        }
    }

    private fun showContinueDialog(id: String, name: String, total: Int, savedStep: Int) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_continue, null)
        val tvMessage      = dialogView.findViewById<TextView>(R.id.tvContinueMessage)
        val btnYesContinue = dialogView.findViewById<Button>(R.id.btnYesContinue)
        val btnStartOver   = dialogView.findViewById<Button>(R.id.btnStartOver)

        tvMessage.text = "You left off on Step $savedStep of $name. Want to continue where you stopped?"

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnYesContinue.setOnClickListener {
            dialog.dismiss()
            startTutorial(id, name, total, startStep = savedStep)
        }

        btnStartOver.setOnClickListener {
            getSharedPreferences("allurea_progress", Context.MODE_PRIVATE)
                .edit().remove("${id}_step").apply()
            FirebaseSyncManager.syncToFirebase(this)
            dialog.dismiss()
            startTutorial(id, name, total, startStep = 1)
        }

        dialog.show()
    }

    private fun startTutorial(id: String, name: String, total: Int, startStep: Int) {
        val intent = Intent(this, TutorialStepsActivity::class.java)
        intent.putExtra("tutorial_id", id)
        intent.putExtra("tutorial_name", name)
        intent.putExtra("total_steps", total)
        intent.putExtra("start_step", startStep)
        startActivity(intent)
    }
}