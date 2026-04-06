package com.example.allurea

import com.example.allurea.models.*

class RecommendationEngine {

    fun getPersonalizedRecommendations(profile: UserProfile): List<Recommendation> {
        val recommendations = mutableListOf<Recommendation>()

        // Foundation recommendations based on skin type
        recommendations.addAll(getFoundationRecommendations(profile))

        // Contouring based on face shape
        recommendations.addAll(getContouringRecommendations(profile))

        // Lipstick shades based on skin tone
        recommendations.addAll(getLipstickRecommendations(profile))

        // Tutorials based on skill level
        recommendations.addAll(getTutorialRecommendations(profile))

        return recommendations
    }

    private fun getFoundationRecommendations(profile: UserProfile): List<Recommendation> {
        return when (profile.skinType) {
            SkinType.DRY -> listOf(
                Recommendation(
                    type = "Foundation",
                    name = "Hydrating Dewy Foundation",
                    description = "Perfect for dry skin, provides moisture and glow",
                    shade = matchShade(profile.skinTone, profile.undertone),
                    confidence = 0.95
                ),
                Recommendation(
                    type = "Foundation",
                    name = "Tinted Moisturizer",
                    description = "Light coverage with hydrating benefits",
                    shade = matchShade(profile.skinTone, profile.undertone),
                    confidence = 0.90
                )
            )
            SkinType.OILY -> listOf(
                Recommendation(
                    type = "Foundation",
                    name = "Matte Oil-Control Foundation",
                    description = "Long-lasting matte finish",
                    shade = matchShade(profile.skinTone, profile.undertone),
                    confidence = 0.95
                ),
                Recommendation(
                    type = "Primer",
                    name = "Pore-Minimizing Primer",
                    description = "Controls oil and smooths skin",
                    confidence = 0.88
                )
            )
            SkinType.COMBINATION -> listOf(
                Recommendation(
                    type = "Foundation",
                    name = "Balancing Foundation",
                    description = "Hydrates dry areas, controls shine in oily zones",
                    shade = matchShade(profile.skinTone, profile.undertone),
                    confidence = 0.92
                )
            )
            SkinType.NORMAL -> listOf(
                Recommendation(
                    type = "Foundation",
                    name = "Natural Finish Foundation",
                    description = "Buildable coverage for normal skin",
                    shade = matchShade(profile.skinTone, profile.undertone),
                    confidence = 0.93
                )
            )
            SkinType.SENSITIVE -> listOf(
                Recommendation(
                    type = "Foundation",
                    name = "Hypoallergenic Foundation",
                    description = "Gentle formula for sensitive skin",
                    shade = matchShade(profile.skinTone, profile.undertone),
                    confidence = 0.94
                )
            )
        }
    }

    private fun getContouringRecommendations(profile: UserProfile): List<Recommendation> {
        return when (profile.faceShape) {
            FaceShape.ROUND -> listOf(
                Recommendation(
                    type = "Contour Technique",
                    name = "Angular Contouring",
                    description = "Apply contour along temples and jawline to create angles",
                    tutorialId = "contour_round_face",
                    confidence = 0.92
                )
            )
            FaceShape.OVAL -> listOf(
                Recommendation(
                    type = "Contour Technique",
                    name = "Soft Definition",
                    description = "Light contour under cheekbones for natural definition",
                    tutorialId = "contour_oval_face",
                    confidence = 0.94
                )
            )
            FaceShape.SQUARE -> listOf(
                Recommendation(
                    type = "Contour Technique",
                    name = "Softening Contour",
                    description = "Soften angular jawline with blending",
                    tutorialId = "contour_square_face",
                    confidence = 0.93
                )
            )
            FaceShape.HEART -> listOf(
                Recommendation(
                    type = "Contour Technique",
                    name = "Balance Proportions",
                    description = "Contour temples and soften chin",
                    tutorialId = "contour_heart_face",
                    confidence = 0.91
                )
            )
            FaceShape.LONG -> listOf(
                Recommendation(
                    type = "Contour Technique",
                    name = "Horizontal Contouring",
                    description = "Create illusion of width with horizontal strokes",
                    tutorialId = "contour_long_face",
                    confidence = 0.90
                )
            )
        }
    }

    private fun getLipstickRecommendations(profile: UserProfile): List<Recommendation> {
        return when (Pair(profile.skinTone, profile.undertone)) {
            Pair(SkinTone.FAIR, Undertone.COOL) -> listOf(
                Recommendation(
                    type = "Lipstick",
                    name = "Rose Pink",
                    description = "Complementary cool-toned pink",
                    shade = "Rose Petal",
                    confidence = 0.96
                )
            )
            Pair(SkinTone.FAIR, Undertone.WARM) -> listOf(
                Recommendation(
                    type = "Lipstick",
                    name = "Coral",
                    description = "Warm coral for fair skin",
                    shade = "Sunset Coral",
                    confidence = 0.95
                )
            )
            Pair(SkinTone.MEDIUM, Undertone.COOL) -> listOf(
                Recommendation(
                    type = "Lipstick",
                    name = "Mauve",
                    description = "Cool mauve for medium skin",
                    shade = "Dusty Mauve",
                    confidence = 0.94
                )
            )
            Pair(SkinTone.MEDIUM, Undertone.WARM) -> listOf(
                Recommendation(
                    type = "Lipstick",
                    name = "Peachy Nude",
                    description = "Warm nude that enhances natural lip color",
                    shade = "Peach Glow",
                    confidence = 0.95
                )
            )
            Pair(SkinTone.TAN, Undertone.COOL) -> listOf(
                Recommendation(
                    type = "Lipstick",
                    name = "Berry",
                    description = "Rich berry for tan skin",
                    shade = "Deep Berry",
                    confidence = 0.94
                )
            )
            Pair(SkinTone.TAN, Undertone.WARM) -> listOf(
                Recommendation(
                    type = "Lipstick",
                    name = "Terracotta",
                    description = "Warm terracotta shade",
                    shade = "Clay Terracotta",
                    confidence = 0.96
                )
            )
            Pair(SkinTone.DEEP, Undertone.COOL) -> listOf(
                Recommendation(
                    type = "Lipstick",
                    name = "Plum",
                    description = "Deep plum for rich skin tones",
                    shade = "Midnight Plum",
                    confidence = 0.95
                )
            )
            Pair(SkinTone.DEEP, Undertone.WARM) -> listOf(
                Recommendation(
                    type = "Lipstick",
                    name = "Brick Red",
                    description = "Warm brick red",
                    shade = "Terracotta Brick",
                    confidence = 0.96
                )
            )
            Pair(SkinTone.DARK, Undertone.COOL) -> listOf(
                Recommendation(
                    type = "Lipstick",
                    name = "Wine",
                    description = "Rich wine shade",
                    shade = "Burgundy Wine",
                    confidence = 0.95
                )
            )
            Pair(SkinTone.DARK, Undertone.WARM) -> listOf(
                Recommendation(
                    type = "Lipstick",
                    name = "Copper",
                    description = "Warm metallic copper",
                    shade = "Copper Bronze",
                    confidence = 0.94
                )
            )
            else -> emptyList()
        }
    }

    private fun getTutorialRecommendations(profile: UserProfile): List<Recommendation> {
        val baseTutorials = when (profile.experienceLevel) {
            ExperienceLevel.BEGINNER -> listOf(
                Recommendation(
                    type = "Tutorial",
                    name = "5-Minute Everyday Look",
                    description = "Perfect for beginners",
                    tutorialId = "beginner_everyday",
                    confidence = 0.98
                ),
                Recommendation(
                    type = "Tutorial",
                    name = "How to Find Your Foundation Shade",
                    description = "Step-by-step guide",
                    tutorialId = "foundation_shade",
                    confidence = 0.97
                )
            )
            ExperienceLevel.INTERMEDIATE -> listOf(
                Recommendation(
                    type = "Tutorial",
                    name = "Contouring for Your Face Shape",
                    description = "Advanced techniques",
                    tutorialId = "face_shape_contour",
                    confidence = 0.94
                ),
                Recommendation(
                    type = "Tutorial",
                    name = "Evening Glam Look",
                    description = "Step up your makeup game",
                    tutorialId = "evening_glam",
                    confidence = 0.92
                )
            )
            ExperienceLevel.ADVANCED -> listOf(
                Recommendation(
                    type = "Tutorial",
                    name = "Editorial Makeup Techniques",
                    description = "Professional level tips",
                    tutorialId = "editorial_makeup",
                    confidence = 0.90
                ),
                Recommendation(
                    type = "Tutorial",
                    name = "Special Effects Makeup",
                    description = "Advanced creative techniques",
                    tutorialId = "sfx_makeup",
                    confidence = 0.88
                )
            )
        }

        // Add personalized tutorials based on concerns
        val concernTutorials = profile.concerns.mapNotNull { concern ->
            when (concern) {
                "acne" -> Recommendation(
                    type = "Tutorial",
                    name = "Makeup for Acne-Prone Skin",
                    description = "Coverage without irritation",
                    tutorialId = "acne_safe_makeup",
                    confidence = 0.89
                )
                "aging" -> Recommendation(
                    type = "Tutorial",
                    name = "Anti-Aging Makeup Tips",
                    description = "Techniques to minimize fine lines",
                    tutorialId = "aging_makeup",
                    confidence = 0.91
                )
                "dark circles" -> Recommendation(
                    type = "Tutorial",
                    name = "Concealing Dark Circles",
                    description = "Brighten your under-eye area",
                    tutorialId = "dark_circles",
                    confidence = 0.92
                )
                "large pores" -> Recommendation(
                    type = "Tutorial",
                    name = "Minimizing Pores",
                    description = "Techniques for smooth finish",
                    tutorialId = "large_pores",
                    confidence = 0.90
                )
                "hyperpigmentation" -> Recommendation(
                    type = "Tutorial",
                    name = "Color Correcting Guide",
                    description = "Even out skin tone",
                    tutorialId = "color_correcting",
                    confidence = 0.93
                )
                else -> null
            }
        }

        return baseTutorials + concernTutorials
    }

    private fun matchShade(skinTone: SkinTone, undertone: Undertone): String {
        return when (skinTone) {
            SkinTone.FAIR -> when (undertone) {
                Undertone.COOL -> "Ivory"
                Undertone.WARM -> "Warm Ivory"
                Undertone.NEUTRAL -> "Natural Ivory"
            }
            SkinTone.LIGHT -> when (undertone) {
                Undertone.COOL -> "Porcelain"
                Undertone.WARM -> "Golden Light"
                Undertone.NEUTRAL -> "Natural Light"
            }
            SkinTone.MEDIUM -> when (undertone) {
                Undertone.COOL -> "Rose Beige"
                Undertone.WARM -> "Golden Medium"
                Undertone.NEUTRAL -> "Natural Medium"
            }
            SkinTone.TAN -> when (undertone) {
                Undertone.COOL -> "Honey"
                Undertone.WARM -> "Caramel"
                Undertone.NEUTRAL -> "Toffee"
            }
            SkinTone.DEEP -> when (undertone) {
                Undertone.COOL -> "Espresso"
                Undertone.WARM -> "Mocha"
                Undertone.NEUTRAL -> "Rich Brown"
            }
            SkinTone.DARK -> when (undertone) {
                Undertone.COOL -> "Ebony"
                Undertone.WARM -> "Mahogany"
                Undertone.NEUTRAL -> "Deep Walnut"
            }
        }
    }
}

data class Recommendation(
    val type: String,
    val name: String,
    val description: String,
    val shade: String? = null,
    val tutorialId: String? = null,
    val confidence: Double
)