package com.example.allurea

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseSyncManager {
    private val TAG = "FirebaseSyncManager"
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    /**
     * Uploads the user's local SharedPreferences ("allurea_prefs" and "allurea_progress")
     * to their Firestore document: users/{userId}
     */
    fun syncToFirebase(context: Context) {
        val user = auth.currentUser ?: return
        val userId = user.uid

        val prefs = context.getSharedPreferences("allurea_prefs", Context.MODE_PRIVATE)
        val progressPrefs = context.getSharedPreferences("allurea_progress", Context.MODE_PRIVATE)

        // Gather Profile Prefs
        val profileData = mutableMapOf<String, Any>()
        prefs.all.forEach { (key, value) ->
            if (value != null) {
                profileData[key] = value
            }
        }

        // Gather Progress Prefs
        val progressData = mutableMapOf<String, Any>()
        progressPrefs.all.forEach { (key, value) ->
            if (value != null) {
                progressData[key] = value
            }
        }

        // Construct master document map
        val documentData = hashMapOf(
            "email" to (user.email ?: ""),
            "lastSynced" to System.currentTimeMillis(),
            "prefs" to profileData,
            "progress" to progressData
        )

        db.collection("users").document(userId)
            .set(documentData, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {
                Log.d(TAG, "Successfully synced data to Firestore for user: $userId")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error syncing data to Firestore: ", e)
            }
    }

    /**
     * Downloads the user's data from Firestore and saves it into local SharedPreferences.
     */
    fun fetchFromFirebase(context: Context, onComplete: (Boolean) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onComplete(false)
            return
        }
        val userId = user.uid

        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val prefsEditor = context.getSharedPreferences("allurea_prefs", Context.MODE_PRIVATE).edit()
                    val progressEditor = context.getSharedPreferences("allurea_progress", Context.MODE_PRIVATE).edit()

                    // Restore Profile Prefs
                    val profileData = document.get("prefs") as? Map<String, Any>
                    profileData?.forEach { (key, value) ->
                        when (value) {
                            is String -> prefsEditor.putString(key, value)
                            is Int -> prefsEditor.putInt(key, value)
                            is Long -> prefsEditor.putInt(key, value.toInt())
                            is Boolean -> prefsEditor.putBoolean(key, value)
                            is Float -> prefsEditor.putFloat(key, value)
                            is Double -> prefsEditor.putFloat(key, value.toFloat())
                        }
                    }
                    prefsEditor.apply()

                    // Restore Progress Prefs
                    val progressData = document.get("progress") as? Map<String, Any>
                    progressData?.forEach { (key, value) ->
                        when (value) {
                            is String -> progressEditor.putString(key, value)
                            is Int -> progressEditor.putInt(key, value)
                            is Long -> progressEditor.putInt(key, value.toInt())
                            is Boolean -> progressEditor.putBoolean(key, value)
                            is Float -> progressEditor.putFloat(key, value)
                            is Double -> progressEditor.putFloat(key, value.toFloat())
                        }
                    }
                    progressEditor.apply()

                    Log.d(TAG, "Successfully fetched and restored data from Firestore")
                    onComplete(true)
                } else {
                    Log.d(TAG, "No data exists for user in Firestore yet")
                    onComplete(true) // Return true so login proceeds, just without restoring
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error fetching data from Firestore: ", e)
                onComplete(false)
            }
    }
}
