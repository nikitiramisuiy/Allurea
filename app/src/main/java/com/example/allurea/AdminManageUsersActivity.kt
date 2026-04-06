package com.example.allurea

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.allurea.R
import com.google.firebase.firestore.FirebaseFirestore

class AdminManageUsersActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var listView: ListView
    private val userDisplayList = mutableListOf<String>()
    private val userIdsMap = mutableMapOf<Int, String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_manage_users)

        listView = findViewById(R.id.lvUsers)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, userDisplayList)
        listView.adapter = adapter

        // Add Back Button Support
        findViewById<android.view.View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<android.view.View>(R.id.btnBottomBack).setOnClickListener { finish() }

        listView.setOnItemClickListener { _, _, position, _ ->
            val uId = userIdsMap[position]
            val displayInfo = userDisplayList[position]
            if (uId != null) {
                showDeleteConfirmationDialog(uId, displayInfo)
            }
        }

        loadUsers()
    }

    private fun loadUsers() {
        db.collection("users")
            .get()
            .addOnSuccessListener { documents ->
                userDisplayList.clear()
                userIdsMap.clear()
                var index = 0
                for (doc in documents) {
                    val name = doc.getString("name") ?: "Unknown User"
                    val email = doc.getString("email") ?: "No Email"
                    val uId = doc.id
                    
                    // Don't show the admin themselves
                    if (email != "admin@allurea.com") {
                        userDisplayList.add("$name \n($email)")
                        userIdsMap[index] = uId
                        index++
                    }
                }
                adapter.notifyDataSetChanged()
                
                if (userDisplayList.isEmpty()) {
                    Toast.makeText(this, "No users found in database", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showDeleteConfirmationDialog(userId: String, userInfo: String) {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Delete User?")
            .setMessage("Are you sure you want to delete this user's profile data safely from the system?\n\n$userInfo")
            .setPositiveButton("Delete User") { _, _ ->
                deleteUser(userId)
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
    }

    private fun deleteUser(userId: String) {
        db.collection("users").document(userId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "User deleted successfully", Toast.LENGTH_SHORT).show()
                loadUsers() // Refresh list
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to delete user", Toast.LENGTH_SHORT).show()
            }
    }
}
