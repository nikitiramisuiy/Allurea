package com.example.allurea.models

import java.io.Serializable

data class UserProfile(
    val userId: String = "",
    val name: String = "Beautiful",
    val skinType: SkinType = SkinType.NORMAL,
    val faceShape: FaceShape = FaceShape.OVAL,
    val skinTone: SkinTone = SkinTone.MEDIUM,
    val undertone: Undertone = Undertone.NEUTRAL,
    val experienceLevel: ExperienceLevel = ExperienceLevel.BEGINNER,
    val concerns: List<String> = emptyList(),
    val preferredProducts: List<String> = emptyList(),
    val tutorialsCompleted: List<String> = emptyList(),
    val xp: Int = 0,
    val level: Int = 1
) : Serializable
