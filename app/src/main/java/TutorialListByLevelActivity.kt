package com.example.allurea

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.firestore.FirebaseFirestore

data class TutorialInfo(
    val id: String,
    val icon: String,
    val title: String,
    val desc: String,
    val steps: Int
)

class TutorialListByLevelActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_tutorial_list)

            val level = intent.getStringExtra("level") ?: "beginner"
            val displayLevel = level.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            val tvCategoryTitle = findViewById<TextView>(R.id.tvCategoryTitle)
            tvCategoryTitle.text = "$displayLevel Tutorials 💄"

            val cards = listOfNotNull(
                findViewById<CardView>(R.id.cardTutorial1),
                findViewById<CardView>(R.id.cardTutorial2),
                findViewById<CardView>(R.id.cardTutorial3),
                findViewById<CardView>(R.id.cardTutorial4),
                findViewById<CardView>(R.id.cardTutorial5)
            )

            val btnBack = findViewById<Button>(R.id.btnBack)

            val db = FirebaseFirestore.getInstance()
            db.collection("tutorials").get()
                .addOnSuccessListener { documents ->
                    val allTutorials = mutableListOf<TutorialInfo>()
                    for (doc in documents) {
                        val id = doc.getString("id") ?: continue
                        val icon = doc.getString("icon") ?: ""
                        val title = doc.getString("title") ?: ""
                        val desc = doc.getString("desc") ?: ""
                        val steps = doc.getLong("steps")?.toInt() ?: 5
                        allTutorials.add(TutorialInfo(id, icon, title, desc, steps))
                    }

                    // Filter tutorials by checking if their ID contains the expected level prefix
                    val levelPrefix = when(level.lowercase()) {
                        "beginner" -> "beg"
                        "intermediate" -> "int"
                        "advanced" -> "adv"
                        else -> level.lowercase()
                    }
                    val tutorials = allTutorials.filter { it.id.lowercase().contains(levelPrefix) }

                    for (i in cards.indices) {
                        val card = cards[i]

                        if (i < tutorials.size) {
                            val data = tutorials[i]
                            bindCard(card, data)
                        } else {
                            card.visibility = View.GONE
                        }
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to load tutorials from server", Toast.LENGTH_SHORT).show()
                }

            btnBack.setOnClickListener { finish() }
        } catch (e: Exception) {
            e.printStackTrace()
            finish()
        }
    }

    private fun bindCard(card: CardView, data: TutorialInfo) {
        card.visibility = View.VISIBLE

        try {
            val rootLayout = card.getChildAt(0) as? android.widget.LinearLayout ?: return
            val iconTv = rootLayout.getChildAt(0) as? TextView
            val textLayout = rootLayout.getChildAt(1) as? android.widget.LinearLayout
            val titleTv = textLayout?.getChildAt(0) as? TextView
            val descTv = textLayout?.getChildAt(1) as? TextView

            iconTv?.text = data.icon
            titleTv?.text = data.title
            descTv?.text = data.desc

            card.setOnClickListener {
                val intent = Intent(this, SelectTutorialActivity::class.java)
                intent.putExtra("tutorial_id", data.id)
                intent.putExtra("tutorial_name", data.title)
                intent.putExtra("total_steps", data.steps)
                intent.putExtra("tutorial_icon", data.icon)
                intent.putExtra("tutorial_desc", data.desc)
                startActivity(intent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Hardcoded list removed since we use Firestore now
}
