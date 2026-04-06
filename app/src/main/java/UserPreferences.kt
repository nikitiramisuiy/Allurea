package com.example.allurea.models

import android.content.Context
import android.content.SharedPreferences
import com.example.allurea.models.UserProfile  // Changed from com.allurea.models.*
import com.example.allurea.models.SkinType
import com.example.allurea.models.FaceShape
import com.example.allurea.models.SkinTone
import com.example.allurea.models.Undertone
import com.example.allurea.models.ExperienceLevel

import com.example.allurea.FirebaseSyncManager

class UserPreferences(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("allurea_prefs", Context.MODE_PRIVATE)

    fun saveUserProfile(profile: UserProfile) {

        with(prefs.edit()) {
            putString("user_id", profile.userId)
            putString("user_name", profile.name)
            putString("skin_type", profile.skinType.name)
            putString("face_shape", profile.faceShape.name)
            putString("skin_tone", profile.skinTone.name)
            putString("undertone", profile.undertone.name)
            putString("experience_level", profile.experienceLevel.name)
            putString("concerns", profile.concerns.joinToString(","))
            putString("preferred_products", profile.preferredProducts.joinToString(","))
            putString("tutorials_completed", profile.tutorialsCompleted.joinToString(","))
            putInt("user_xp", profile.xp)
            putInt("user_level", profile.level)
            apply()
        }
        FirebaseSyncManager.syncToFirebase(context)
    }

    fun getUserProfile(): UserProfile? {
        // Return null if no user data exists
        if (!prefs.contains("user_id")) return null

        return UserProfile(
            userId = prefs.getString("user_id", "") ?: "",
            name = prefs.getString("user_name", "Beautiful") ?: "Beautiful",
            skinType = getSkinType(prefs.getString("skin_type", "NORMAL") ?: "NORMAL"),
            faceShape = getFaceShape(prefs.getString("face_shape", "OVAL") ?: "OVAL"),
            skinTone = getSkinTone(prefs.getString("skin_tone", "MEDIUM") ?: "MEDIUM"),
            undertone = getUndertone(prefs.getString("undertone", "NEUTRAL") ?: "NEUTRAL"),
            experienceLevel = getExperienceLevel(prefs.getString("experience_level", "BEGINNER") ?: "BEGINNER"),
            concerns = prefs.getString("concerns", "")?.split(",")?.filter { it.isNotEmpty() } ?: emptyList(),
            preferredProducts = prefs.getString("preferred_products", "")?.split(",")?.filter { it.isNotEmpty() } ?: emptyList(),
            xp = prefs.getInt("user_xp", 0),
            level = prefs.getInt("user_level", 1),
            tutorialsCompleted = prefs.getString("tutorials_completed", "")?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
        )
    }

    // Helper functions to convert strings back to enums
    private fun getSkinType(value: String): SkinType {
        return try { SkinType.valueOf(value) } catch (e: Exception) { SkinType.NORMAL }
    }

    private fun getFaceShape(value: String): FaceShape {
        return try { FaceShape.valueOf(value) } catch (e: Exception) { FaceShape.OVAL }
    }

    private fun getSkinTone(value: String): SkinTone {
        return try { SkinTone.valueOf(value) } catch (e: Exception) { SkinTone.MEDIUM }
    }

    private fun getUndertone(value: String): Undertone {
        return try { Undertone.valueOf(value) } catch (e: Exception) { Undertone.NEUTRAL }
    }

    private fun getExperienceLevel(value: String): ExperienceLevel {
        return try { ExperienceLevel.valueOf(value) } catch (e: Exception) { ExperienceLevel.BEGINNER }
    }

    fun saveXP(xp: Int) {
        prefs.edit().putInt("user_xp", xp).apply()
        FirebaseSyncManager.syncToFirebase(context)
    }

    fun getXP(): Int = prefs.getInt("user_xp", 0)

    fun saveLevel(level: Int) {
        prefs.edit().putInt("user_level", level).apply()
        FirebaseSyncManager.syncToFirebase(context)
    }

    fun getLevel(): Int = prefs.getInt("user_level", 1)

    fun isFirstTime(): Boolean {
        val firstTime = prefs.getBoolean("first_time", true)
        if (firstTime) {
            prefs.edit().putBoolean("first_time", false).apply()
        }
        return firstTime
    }

    fun clearData() {
        prefs.edit().clear().apply()
        // We usually don't want to clear Firebase data here, just local
    }
}