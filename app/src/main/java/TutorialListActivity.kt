package com.example.allurea

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

data class LevelInfo(
    val level: String,
    val icon: String,
    val title: String,
    val desc: String
)

class TutorialListActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutorial_list)

        val tvCategoryTitle = findViewById<TextView>(R.id.tvCategoryTitle)
        tvCategoryTitle.text = "Choose Your Level 💄"

        val cards = listOf(
            findViewById<CardView>(R.id.cardTutorial1),
            findViewById<CardView>(R.id.cardTutorial2),
            findViewById<CardView>(R.id.cardTutorial3),
            findViewById<CardView>(R.id.cardTutorial4),
            findViewById<CardView>(R.id.cardTutorial5)
        )

        val btnBack = findViewById<Button>(R.id.btnBack)

        val levels = getLevels()

        for (i in cards.indices) {
            val card = cards[i]
            if (i < levels.size) {
                val data = levels[i]
                bindCard(card, data)
            } else {
                card.visibility = android.view.View.GONE
            }
        }

        btnBack.setOnClickListener { finish() }
    }

    private fun bindCard(card: CardView, data: LevelInfo) {

        val rootLayout = card.getChildAt(0) as android.widget.LinearLayout
        val iconTv = rootLayout.getChildAt(0) as TextView
        val textLayout = rootLayout.getChildAt(1) as android.widget.LinearLayout
        val titleTv = textLayout.getChildAt(0) as TextView
        val descTv = textLayout.getChildAt(1) as TextView

        iconTv.text = data.icon
        titleTv.text = data.title
        descTv.text = data.desc

        card.setOnClickListener {
            val intent = Intent(this, TutorialListByLevelActivity::class.java)
            intent.putExtra("level", data.level)
            startActivity(intent)
        }
    }

    private fun getLevels(): List<LevelInfo> {
        return listOf(
            LevelInfo("beginner", "🌸", "Beginner", "Start with basic makeup skills"),
            LevelInfo("intermediate", "✨", "Intermediate", "Enhance your everyday look"),
            LevelInfo("advanced", "🌙", "Advanced", "Create bold and defined looks")
        )
    }
}