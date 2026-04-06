package com.example.allurea

data class SkillLevel(
    val level: Int,
    val title: String,
    val icon: Int,
    val minXP: Int,
    val maxXP: Int,
    val benefits: List<String>,
    val unlockedFeatures: List<String>
)

object SkillLevels {
    val levels = listOf(
        SkillLevel(
            level = 1,
            title = "Beauty Beginner",
            icon = R.drawable.lv1,
            minXP = 0,
            maxXP = 499,
            benefits = listOf(
                "Basic tutorials unlocked",
                "Daily tips available",
                "Product recommendations"
            ),
            unlockedFeatures = listOf(
                "Tutorials: Basics",
                "AR Camera: Basic filters",
                "Profile customization"
            )
        ),
        SkillLevel(
            level = 2,
            title = "Growing Learner",
            icon = R.drawable.lv2,
            minXP = 500,
            maxXP = 1499,
            benefits = listOf(
                "Intermediate tutorials",
                "Personalized shade matching",
                "Progress tracking"
            ),
            unlockedFeatures = listOf(
                "Tutorials: Contouring",
                "AR Camera: Shade matching",
                "Weekly challenges"
            )
        ),
        SkillLevel(
            level = 3,
            title = "Skilled Enthusiast",
            icon = R.drawable.lv3,
            minXP = 1500,
            maxXP = 2999,
            benefits = listOf(
                "Advanced techniques",
                "AR real-time feedback",
                "Community access"
            ),
            unlockedFeatures = listOf(
                "Tutorials: Bridal looks",
                "AR Camera: Live correction",
                "Share looks with community"
            )
        )
    )

    fun getLevelForXP(xp: Int): SkillLevel {
        return levels.find { xp in it.minXP..it.maxXP } ?: levels.first()
    }
}