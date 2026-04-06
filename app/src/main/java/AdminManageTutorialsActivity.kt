package com.example.allurea

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore

class AdminManageTutorialsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var etId: TextInputEditText
    private lateinit var etIcon: TextInputEditText
    private lateinit var etTitle: TextInputEditText
    private lateinit var etDesc: TextInputEditText
    private lateinit var etSteps: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private lateinit var btnDelete: MaterialButton
    private lateinit var listView: ListView

    private val tutorialList = mutableListOf<String>()
    private val tutorialIds = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_manage_tutorials)

        etId = findViewById(R.id.etTutorialId)
        etIcon = findViewById(R.id.etTutorialIcon)
        etTitle = findViewById(R.id.etTutorialTitle)
        etDesc = findViewById(R.id.etTutorialDesc)
        etSteps = findViewById(R.id.etTutorialSteps)
        btnSave = findViewById(R.id.btnSaveTutorial)
        btnDelete = findViewById(R.id.btnDeleteTutorial)
        listView = findViewById(R.id.lvTutorials)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, tutorialList)
        listView.adapter = adapter

        // Add Back Button Support
        findViewById<android.view.View>(R.id.btnBack).setOnClickListener { finish() }

        btnSave.setOnClickListener { saveTutorial() }
        btnDelete.setOnClickListener { deleteTutorial() }

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedId = tutorialIds[position]
            loadTutorialForEditing(selectedId)
        }

        loadTutorials()
    }

    private fun saveTutorial() {
        val id = etId.text.toString().trim()
        val icon = etIcon.text.toString().trim()
        val title = etTitle.text.toString().trim()
        val desc = etDesc.text.toString().trim()
        val stepsStr = etSteps.text.toString().trim()

        if (id.isEmpty() || title.isEmpty()) {
            Toast.makeText(this, "ID and Title are required", Toast.LENGTH_SHORT).show()
            return
        }

        val steps = stepsStr.toIntOrNull() ?: 5

        val tutorialMap = hashMapOf(
            "id" to id,
            "icon" to icon,
            "title" to title,
            "desc" to desc,
            "steps" to steps
        )

        db.collection("tutorials").document(id)
            .set(tutorialMap)
            .addOnSuccessListener {
                Toast.makeText(this, "Tutorial saved successfully", Toast.LENGTH_SHORT).show()
                clearForm()
                loadTutorials()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save tutorial", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteTutorial() {
        val id = etId.text.toString().trim()
        if (id.isEmpty()) {
            Toast.makeText(this, "Select a tutorial to delete", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("tutorials").document(id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Tutorial deleted", Toast.LENGTH_SHORT).show()
                clearForm()
                loadTutorials()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to delete tutorial", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadTutorials() {
        db.collection("tutorials").get()
            .addOnSuccessListener { documents ->
                tutorialList.clear()
                tutorialIds.clear()
                for (doc in documents) {
                    val title = doc.getString("title") ?: "No Title"
                    val id = doc.getString("id") ?: doc.id
                    tutorialList.add("$title ($id)")
                    tutorialIds.add(id)
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun loadTutorialForEditing(id: String) {
        db.collection("tutorials").document(id).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    etId.setText(doc.getString("id"))
                    etIcon.setText(doc.getString("icon"))
                    etTitle.setText(doc.getString("title"))
                    etDesc.setText(doc.getString("desc"))
                    etSteps.setText(doc.getLong("steps")?.toString() ?: "5")
                }
            }
    }

    private fun clearForm() {
        etId.text?.clear()
        etIcon.text?.clear()
        etTitle.text?.clear()
        etDesc.text?.clear()
        etSteps.text?.clear()
    }
}
