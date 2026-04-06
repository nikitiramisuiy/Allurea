package com.example.allurea

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class LearningPathActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_learning_path)

            val cardBeginner     = findViewById<CardView>(R.id.cardBeginner)
        val cardIntermediate = findViewById<CardView>(R.id.cardIntermediate)
        val cardAdvanced     = findViewById<CardView>(R.id.cardAdvanced)


        cardBeginner.setOnClickListener {
            val intent = Intent(this, TutorialListByLevelActivity::class.java)
            intent.putExtra("level", "Beginner")
            startActivity(intent)
        }

        cardIntermediate.setOnClickListener {
            val intent = Intent(this, TutorialListByLevelActivity::class.java)
            intent.putExtra("level", "Intermediate")
            startActivity(intent)
        }

        cardAdvanced.setOnClickListener {
            val intent = Intent(this, TutorialListByLevelActivity::class.java)
            intent.putExtra("level", "Advanced")
            startActivity(intent)
        }



            findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
        } catch (e: Exception) {
            android.widget.Toast.makeText(this, "Crash: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }
}