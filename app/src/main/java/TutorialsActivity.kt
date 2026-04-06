package com.example.allurea

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class TutorialsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutorial)

        val cardBeginner     = findViewById<androidx.cardview.widget.CardView>(R.id.cardBeginner)
        val cardIntermediate = findViewById<androidx.cardview.widget.CardView>(R.id.cardIntermediate)
        val cardAdvanced     = findViewById<androidx.cardview.widget.CardView>(R.id.cardAdvanced)

        val btnBack          = findViewById<Button>(R.id.btnBack)
        val tvCompletedCount = findViewById<TextView>(R.id.tvCompletedCount)
        val tvInProgressCount= findViewById<TextView>(R.id.tvInProgressCount)

        // Load progress stats from SharedPreferences
        val prefs = getSharedPreferences("allurea_progress", Context.MODE_PRIVATE)

        val tutorialIds = listOf(
            "tut_beg_1", "tut_int_1", "tut_adv_1"
        )

        val completed  = tutorialIds.count { prefs.getBoolean("${it}_done", false) }
        val inProgress = tutorialIds.count {
            prefs.getInt("${it}_step", 0) > 0 && !prefs.getBoolean("${it}_done", false)
        }

        tvCompletedCount.text  = completed.toString()
        tvInProgressCount.text = inProgress.toString()

        cardBeginner.setOnClickListener {
            val intent = Intent(this, TutorialListActivity::class.java)
            intent.putExtra("category", "Beginner")
            startActivity(intent)
        }

        cardIntermediate.setOnClickListener {
            val intent = Intent(this, TutorialListActivity::class.java)
            intent.putExtra("category", "Intermediate")
            startActivity(intent)
        }

        cardAdvanced.setOnClickListener {
            val intent = Intent(this, TutorialListActivity::class.java)
            intent.putExtra("category", "Advanced")
            startActivity(intent)
        }



        btnBack.setOnClickListener { finish() }
    }
}
