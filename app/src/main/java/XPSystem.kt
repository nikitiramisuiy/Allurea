package com.example.allurea

import com.example.allurea.models.UserProfile

class XPSystem {

    fun calculateXPEarned(action: UserAction, quality: Double = 1.0): Int {
        return (action.baseXP * quality * action.multiplier).toInt()
    }

    fun updateUserProgress(profile: UserProfile, action: UserAction): UserProfile {
        val xpEarned = calculateXPEarned(action)
        
        // Calculate total tutorials completed
        val newTutorials = if (action == UserAction.COMPLETE_TUTORIAL) {
            // Since we don't have the specific ID here, we just represent the action
            profile.tutorialsCompleted + "tutorial_action"
        } else profile.tutorialsCompleted

        val updatedProfile = profile.copy(
            xp = profile.xp + xpEarned,
            tutorialsCompleted = newTutorials
        )

        // Check for level up logic
        val newLevel = (updatedProfile.xp / 1000) + 1
        return if (newLevel > profile.level) {
            updatedProfile.copy(level = newLevel)
        } else {
            updatedProfile
        }
    }
}

enum class UserAction(val baseXP: Int, val multiplier: Double) {
    COMPLETE_TUTORIAL(100, 1.0),
    WATCH_VIDEO(50, 0.8),
    PRACTICE_SESSION(75, 1.2),
    COMPLETE_QUIZ(150, 1.5),
    DAILY_LOGIN(25, 1.0),
    SHARE_LOOK(200, 2.0),
    GET_RECOMMENDATION(30, 0.5),
    PERFECT_BLEND(300, 2.5)
}
