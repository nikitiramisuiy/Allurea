package com.example.allurea.ar

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.example.allurea.R
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceContour
import com.google.mlkit.vision.face.FaceLandmark

class MakeupOverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var faces: List<Face> = emptyList()
    private var imageWidth = 1
    private var imageHeight = 1
    var activeFeatures: Set<MakeupFeature> = MakeupFeature.values().toSet()

    // the color makeup
    var lipColor: Int = Color.argb(120, 210, 40, 70)      // Softer lip
    var eyeShadowColor: Int = Color.argb(80, 120, 40, 140) // Plum
    var blushColor: Int = Color.argb(60, 240, 120, 140)    // Very soft pink
    var contourColor: Int = Color.argb(40, 120, 80, 60)    // Warm brown shadow
    var foundationColor: Int = Color.argb(15, 240, 200, 160) // Neutral sheer, lowered alpha so it doesn't look bad at edges

    fun applyUserSkinTone(skinTone: com.example.allurea.models.SkinTone, undertone: com.example.allurea.models.Undertone) {
        when (undertone) {
            com.example.allurea.models.Undertone.COOL -> {
                lipColor = Color.argb(120, 220, 40, 90)       // Cool berry/pink
                blushColor = Color.argb(60, 230, 90, 130)     // Cool pink
                eyeShadowColor = Color.argb(80, 150, 100, 170)// Plum/Lavender
            }
            com.example.allurea.models.Undertone.WARM -> {
                lipColor = Color.argb(120, 220, 80, 50)       // Warm brick/coral
                blushColor = Color.argb(60, 240, 120, 80)     // Warm peach
                eyeShadowColor = Color.argb(80, 160, 100, 50) // Bronze/Warm brown
            }
            com.example.allurea.models.Undertone.NEUTRAL -> {
                lipColor = Color.argb(120, 210, 40, 70)       // Neutral berry
                blushColor = Color.argb(60, 240, 120, 140)    // Neutral soft pink
                eyeShadowColor = Color.argb(80, 130, 90, 100) // Taupe
            }
        }
        
        when (skinTone) {
            com.example.allurea.models.SkinTone.FAIR -> foundationColor = Color.argb(15, 255, 230, 210)
            com.example.allurea.models.SkinTone.LIGHT -> foundationColor = Color.argb(15, 240, 210, 180)
            com.example.allurea.models.SkinTone.MEDIUM -> foundationColor = Color.argb(15, 210, 170, 130)
            com.example.allurea.models.SkinTone.TAN -> foundationColor = Color.argb(15, 180, 130, 90)
            com.example.allurea.models.SkinTone.DEEP -> foundationColor = Color.argb(20, 120, 70, 40)
            com.example.allurea.models.SkinTone.DARK -> foundationColor = Color.argb(25, 70, 30, 15)
        }
    }

    // makeup
    private val lipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        maskFilter = BlurMaskFilter(4f, BlurMaskFilter.Blur.NORMAL) // subtle blur
    }
    private val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        maskFilter = BlurMaskFilter(20f, BlurMaskFilter.Blur.NORMAL)
    }
    private val blushPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        maskFilter = BlurMaskFilter(60f, BlurMaskFilter.Blur.NORMAL) // More blended
    }
    private val contourPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        maskFilter = BlurMaskFilter(35f, BlurMaskFilter.Blur.NORMAL)
    }
    private val foundationPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        maskFilter = BlurMaskFilter(30f, BlurMaskFilter.Blur.INNER) // INNER blur prevents bleeding off the face edge
    }
    
    // feedback cam
    private val feedbackTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 42f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        setShadowLayer(8f, 0f, 4f, Color.parseColor("#80000000"))
    }
    private val feedbackBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(150, 194, 24, 91) // Dark pink translucent
        style = Paint.Style.FILL
    }
    
    // Scanning state UI
    private val scanningBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = Color.parseColor("#F48FB1")
        pathEffect = DashPathEffect(floatArrayOf(30f, 20f), 0f)
    }

    private val positiveComments = listOf(
        "✨ Looking gorgeous! ✨",
        "💖 Perfect lighting! 💖",
        "🌟 Flawless look! 🌟",
        "🌸 You're glowing! 🌸",
        "✨ Work that makeup! ✨"
    )
    private var currentComment = positiveComments.random()

    fun updateFaces(faces: List<Face>, imgWidth: Int, imgHeight: Int) {
        if (this.faces.isEmpty() && faces.isNotEmpty()) {
            currentComment = positiveComments.random()
        }
        this.faces = faces
        this.imageWidth = imgWidth
        this.imageHeight = imgHeight
        postInvalidate()
    }

    private var drawScale = 1f
    private var offsetX = 0f
    private var offsetY = 0f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (faces.isEmpty()) {
            drawScanningUI(canvas)
            return
        }
        
        // Draw success feedback
        drawSuccessUI(canvas)

        drawScale = Math.max(width.toFloat() / imageWidth, height.toFloat() / imageHeight)
        offsetX = (width - imageWidth * drawScale) / 2f
        offsetY = (height - imageHeight * drawScale) / 2f

        for (face in faces) {
            if (MakeupFeature.FOUNDATION in activeFeatures)   drawFoundation(canvas, face)
            if (MakeupFeature.BLUSH_CONTOUR in activeFeatures) drawBlushContour(canvas, face)
            if (MakeupFeature.EYE_SHADOW in activeFeatures)   drawEyeShadow(canvas, face)
            if (MakeupFeature.LIP_COLOR in activeFeatures)    drawLipColor(canvas, face)
            
            drawPositiveComment(canvas, face)
        }
    }

    private fun drawPositiveComment(canvas: Canvas, face: Face) {
        val bounds = face.boundingBox
        val cx = translateX(bounds.exactCenterX())
        // Position below the face bounding box
        val bottomY = translateY(bounds.bottom.toFloat()) + 40f 

        val tempTextSize = feedbackTextPaint.textSize
        feedbackTextPaint.textSize = 36f
        
        val textWidth = feedbackTextPaint.measureText(currentComment)
        val pillTop = bottomY
        val pillRect = RectF(cx - textWidth/2 - 40f, pillTop, cx + textWidth/2 + 40f, pillTop + 90f)
        
        canvas.drawRoundRect(pillRect, 45f, 45f, feedbackBgPaint)
        canvas.drawText(currentComment, cx, pillTop + 62f, feedbackTextPaint)
        
        feedbackTextPaint.textSize = tempTextSize // restore
    }

    private fun drawScanningUI(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        
        // Animated scanning box or soft oval
        val boxW = width * 0.35f
        val boxH = height * 0.45f
        canvas.drawRoundRect(cx - boxW, cy - boxH, cx + boxW, cy + boxH, 40f, 40f, scanningBoxPaint)
        
        // Feedback Pill
        val text = "Align Face Here"
        val textWidth = feedbackTextPaint.measureText(text)
        val pillRect = RectF(cx - textWidth/2 - 40f, cy + boxH + 60f, cx + textWidth/2 + 40f, cy + boxH + 130f)
        canvas.drawRoundRect(pillRect, 35f, 35f, feedbackBgPaint)
        canvas.drawText(text, cx, cy + boxH + 105f, feedbackTextPaint)
    }
    
    private fun drawSuccessUI(canvas: Canvas) {
        val cx = width / 2f
        val text = "✨ Face Detected: Applying Makeup ✨"
        val textWidth = feedbackTextPaint.measureText(text)
        
        val pillTop = 80f
        val pillRect = RectF(cx - textWidth/2 - 40f, pillTop, cx + textWidth/2 + 40f, pillTop + 90f)
        
        // Draw pill background
        canvas.drawRoundRect(pillRect, 45f, 45f, feedbackBgPaint)
        // Draw text
        feedbackTextPaint.textSize = 36f
        canvas.drawText(text, cx, pillTop + 62f, feedbackTextPaint)
        feedbackTextPaint.textSize = 42f // reset for down below
    }

    private fun drawFoundation(canvas: Canvas, face: Face) {
        val faceContour = face.getContour(FaceContour.FACE)?.points
        if (faceContour != null && faceContour.isNotEmpty()) {
            val path = Path()
            var start = false
            for (pt in faceContour) {
                if (!start) { path.moveTo(translateX(pt.x), translateY(pt.y)); start = true }
                else path.lineTo(translateX(pt.x), translateY(pt.y))
            }
            path.close()
            foundationPaint.color = foundationColor
            canvas.drawPath(path, foundationPaint)
        }
    }

    private fun drawBlushContour(canvas: Canvas, face: Face) {
        val leftCheek = face.getContour(FaceContour.LEFT_CHEEK)?.points
        val rightCheek = face.getContour(FaceContour.RIGHT_CHEEK)?.points
        val faceBounds = face.boundingBox

        blushPaint.color = blushColor
        val blushRadius = faceBounds.width() * drawScale * 0.10f // Smaller radius

        leftCheek?.firstOrNull()?.let { pt ->
            val cx = translateX(pt.x)
            val cy = translateY(pt.y)
            canvas.drawOval(RectF(cx - blushRadius, cy - blushRadius * 0.8f, cx + blushRadius, cy + blushRadius * 0.8f), blushPaint)
        }
        
        rightCheek?.firstOrNull()?.let { pt ->
            val cx = translateX(pt.x)
            val cy = translateY(pt.y)
            canvas.drawOval(RectF(cx - blushRadius, cy - blushRadius * 0.8f, cx + blushRadius, cy + blushRadius * 0.8f), blushPaint)
        }
    }

    private fun drawEyeShadow(canvas: Canvas, face: Face) {
        val leftEye = face.getContour(FaceContour.LEFT_EYE)?.points
        val rightEye = face.getContour(FaceContour.RIGHT_EYE)?.points
        eyePaint.color = eyeShadowColor

        leftEye?.let {
            if (it.isNotEmpty()) {
                val cx = it.sumOf { pt -> translateX(pt.x).toDouble() }.toFloat() / it.size
                val cy = it.sumOf { pt -> translateY(pt.y).toDouble() }.toFloat() / it.size
                val w = face.boundingBox.width() * drawScale * 0.08f // Smaller width
                canvas.drawOval(RectF(cx - w, cy - w*0.5f, cx + w, cy + w*0.1f), eyePaint) // Kept off the eyebrow
            }
        }
        
        rightEye?.let {
            if (it.isNotEmpty()) {
                val cx = it.sumOf { pt -> translateX(pt.x).toDouble() }.toFloat() / it.size
                val cy = it.sumOf { pt -> translateY(pt.y).toDouble() }.toFloat() / it.size
                val w = face.boundingBox.width() * drawScale * 0.08f // Smaller width
                canvas.drawOval(RectF(cx - w, cy - w*0.5f, cx + w, cy + w*0.1f), eyePaint) // Kept off the eyebrow
            }
        }
    }

    private fun drawLipColor(canvas: Canvas, face: Face) {
        val upperLipTop = face.getContour(FaceContour.UPPER_LIP_TOP)?.points ?: return
        val upperLipBottom = face.getContour(FaceContour.UPPER_LIP_BOTTOM)?.points ?: return
        val lowerLipTop = face.getContour(FaceContour.LOWER_LIP_TOP)?.points ?: return
        val lowerLipBottom = face.getContour(FaceContour.LOWER_LIP_BOTTOM)?.points ?: return

        lipPaint.color = lipColor

        // Draw upper lip precisely
        var path = Path()
        if (upperLipTop.isNotEmpty() && upperLipBottom.isNotEmpty()) {
            path.moveTo(translateX(upperLipTop[0].x), translateY(upperLipTop[0].y))
            for (i in 1 until upperLipTop.size) path.lineTo(translateX(upperLipTop[i].x), translateY(upperLipTop[i].y))
            for (i in upperLipBottom.size - 1 downTo 0) path.lineTo(translateX(upperLipBottom[i].x), translateY(upperLipBottom[i].y))
            path.close()
            canvas.drawPath(path, lipPaint)
        }

        // Draw lower lip precisely
        path = Path()
        if (lowerLipTop.isNotEmpty() && lowerLipBottom.isNotEmpty()) {
            path.moveTo(translateX(lowerLipTop[0].x), translateY(lowerLipTop[0].y))
            for (i in 1 until lowerLipTop.size) path.lineTo(translateX(lowerLipTop[i].x), translateY(lowerLipTop[i].y))
            for (i in lowerLipBottom.size - 1 downTo 0) path.lineTo(translateX(lowerLipBottom[i].x), translateY(lowerLipBottom[i].y))
            path.close()
            canvas.drawPath(path, lipPaint)
        }
    }

    var isMirrored = true
    
    private fun translateX(x: Float): Float {
        val scaled = x * drawScale + offsetX
        return if (isMirrored) width - scaled else scaled
    }

    private fun translateY(y: Float): Float {
        return y * drawScale + offsetY
    }
}