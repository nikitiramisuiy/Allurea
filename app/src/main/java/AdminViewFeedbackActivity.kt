package com.example.allurea

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.allurea.R
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AdminViewFeedbackActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var listView: ListView
    private val feedbackList = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_view_feedback)

        listView = findViewById(R.id.lvFeedback)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, feedbackList)
        listView.adapter = adapter

        // Add Back Button Support
        findViewById<android.view.View>(R.id.btnBack).setOnClickListener { finish() }

        loadFeedback()
    }

    private fun loadFeedback() {
        db.collection("feedback")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                feedbackList.clear()
                for (doc in documents) {
                    val email = doc.getString("userEmail") ?: "Unknown User"
                    val tutorial = doc.getString("tutorialName") ?: "Unknown Tutorial"
                    val rating = doc.getDouble("rating")?.toFloat() ?: 0f
                    
                    feedbackList.add("$email\nRated: ⭐ $rating on $tutorial")
                }
                adapter.notifyDataSetChanged()
                
                if (feedbackList.isEmpty()) {
                    Toast.makeText(this, "No feedback found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load feedback", Toast.LENGTH_SHORT).show()
            }
    }
}
