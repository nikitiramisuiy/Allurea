package com.example.allurea

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

// Note: If you don't have this class yet, you may need to create it or comment out the sync lines
// import com.example.allurea.utils.FirebaseSyncManager 

class TutorialStepsActivity : AppCompatActivity() {

    private lateinit var tutorialId: String
    private lateinit var tutorialName: String
    private var totalSteps: Int = 0
    private var currentStep: Int = 1

    data class TutorialStepData(
        val title: String,
        val instruction: String,
        val proTip: String,
        val imageResId: Int? = null
    )


    private val stepData = mapOf(

        // beginner steps
        "tut_beg_1" to listOf(
            TutorialStepData("Apply Concealer","Apply small dots and blend gently.","Use lighter shade for under-eyes.",null),
            TutorialStepData("Define Your Brows","Fill sparse areas with light strokes.","Keep front soft for natural look.",null),
            TutorialStepData("Add a Lip Tint","Apply from center and blend outward.","Layer for more color.",null)
        ),

        "tut_beg_2" to listOf(
            TutorialStepData("Moisturizer","Hydrate skin before makeup.","Gel for oily, cream for dry.",null),
            TutorialStepData("BB Cream","Apply light coverage base.","Blend evenly.",null),
            TutorialStepData("Mascara","Define lashes.","Avoid clumping.",null)
        ),

        "tut_beg_3" to listOf(
            TutorialStepData("Clean Face","Wash face before makeup.","Use gentle cleanser.",null),
            TutorialStepData("Lip Balm","Prep lips with balm.","Prevents dryness.",null),
            TutorialStepData("Light Blush","Add soft blush to cheeks.","Blend upward.",null)
        ),

        "tut_beg_4" to listOf(
            TutorialStepData("Sunscreen","Apply SPF before makeup.","Use SPF 30+.",null),
            TutorialStepData("Compact Powder","Lightly set face.","Focus on T-zone.",null),
            TutorialStepData("Natural Brows","Brush brows into shape.","Use clear gel.",null)
        ),

        // intermediate steps
        "tut_int_1" to listOf(
            TutorialStepData("Primer","Smooth base before makeup.","Choose based on skin type."),
            TutorialStepData("Foundation","Apply evenly.","Build gradually."),
            TutorialStepData("Conceal","Brighten key areas.","Tap to blend."),
            TutorialStepData("Contour","Define face shape.","Blend upward."),
            TutorialStepData("Powder","Set makeup.","Focus oily areas."),
            TutorialStepData("Setting Spray","Lock makeup.","Mist evenly.")
        ),

        "tut_int_2" to listOf(
            TutorialStepData("Eyeshadow","Apply crease + lid shades.","Blend well."),
            TutorialStepData("Eyeliner","Line lash line.","Optional wing."),
            TutorialStepData("Bronzer","Warm up face.","Blend evenly.")
        ),

        "tut_int_3" to listOf(
            TutorialStepData("Blush","Apply to cheeks.","Lift upwards."),
            TutorialStepData("Highlighter","Highlight high points.","Use lightly."),
            TutorialStepData("Lipstick","Apply evenly.","Blot for long wear.")
        ),

        "tut_int_4" to listOf(
            TutorialStepData("Brow Gel","Set brows in place.","Use upward strokes."),
            TutorialStepData("Inner Corner Highlight","Brighten eyes.","Use shimmer."),
            TutorialStepData("Setting Touch-Up","Fix makeup areas.","Blend edges.")
        ),

        // advance steps
        "tut_adv_1" to listOf(
            TutorialStepData("Flawless Base","Full coverage base.","Blend to neck."),
            TutorialStepData("Smokey Eye","Layer dark shades.","Blend smoothly."),
            TutorialStepData("Wing Liner","Create sharp wing.","Follow eye shape."),
            TutorialStepData("False Lashes","Apply lashes.","Wait for glue tacky."),
            TutorialStepData("Contour","Strong sculpt.","Blend well."),
            TutorialStepData("Highlight","Glow high points.","Avoid glitter chunks."),
            TutorialStepData("Bold Lips","Define and fill lips.","Clean edges.")
        ),

        "tut_adv_2" to listOf(
            TutorialStepData("Halo Eye","Dark corners + light center.","Blend gradient."),
            TutorialStepData("Graphic Liner","Creative liner styles.","Use precision tip."),
            TutorialStepData("Ombre Lips","Dark outer + light center.","Blend softly.")
        ),

        "tut_adv_3" to listOf(
            TutorialStepData("Cut Crease","Define eyelid with concealer.","Use flat brush."),
            TutorialStepData("Baking","Set under-eyes heavily.","Brush off later."),
            TutorialStepData("Full Glam Blush","Apply strong blush.","Blend upward.")
        ),

        "tut_adv_4" to listOf(
            TutorialStepData("Glitter Eyes","Apply shimmer/glitter.","Use glue base."),
            TutorialStepData("Sharp Contour","Enhance cheekbones.","Keep definition."),
            TutorialStepData("Final Set","Lock everything.","Use long-lasting spray.")
        )
    )

    private lateinit var tvStepCount: TextView
    private lateinit var tvStepBadge: TextView
    private lateinit var tvStepTitle: TextView
    private lateinit var tvStepInstruction: TextView
    private lateinit var progressFill: View
    private lateinit var xpBarBg: FrameLayout
    private lateinit var btnNext: MaterialButton
    private lateinit var btnPrev: MaterialButton
    private lateinit var btnSaveProgress: MaterialButton
    
    // Pro Tip Views
    private lateinit var cvProTip: MaterialCardView
    private lateinit var tvProTip: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_tutorial_steps)

            tutorialId = intent.getStringExtra("tutorial_id") ?: "tut_beg_1"
            tutorialName = intent.getStringExtra("tutorial_name") ?: "Tutorial"
            totalSteps = intent.getIntExtra("total_steps", 3)
            currentStep = intent.getIntExtra("start_step", 1)

            tvStepCount = findViewById(R.id.tvStepCount)
            tvStepBadge = findViewById(R.id.tvStepBadge)
            tvStepTitle = findViewById(R.id.tvStepTitle)
            tvStepInstruction = findViewById(R.id.tvStepInstruction)
            val ivStepImage = findViewById<ImageView>(R.id.ivStepImage)
            progressFill = findViewById(R.id.progressFill)
            xpBarBg = findViewById(R.id.xpBarBg)
            btnNext = findViewById(R.id.btnNext)
            btnPrev = findViewById(R.id.btnPrev)
            btnSaveProgress = findViewById(R.id.btnSaveProgress)
            
            // Initialize Pro Tip Views
            cvProTip = findViewById(R.id.cvProTip)
            tvProTip = findViewById(R.id.tvProTip)

            showStep(currentStep)

            btnNext.setOnClickListener {
                if (currentStep < totalSteps) {
                    currentStep++
                    showStep(currentStep)
                } else {
                    markComplete()
                }
            }

            btnPrev.setOnClickListener {
                if (currentStep > 1) {
                    currentStep--
                    showStep(currentStep)
                }
            }

            btnSaveProgress.setOnClickListener {
                saveProgress()
                showSaveDialog()
            }
        } catch (e: Exception) {
            android.widget.Toast.makeText(this, "Crash in TutorialSteps: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            e.printStackTrace()
            finish()
        }
    }

    private fun showStep(step: Int) {
        val steps = stepData[tutorialId] ?: stepData["tut_beg_1"]!!
        val actualStep = if (step > steps.size) steps.size else step
        val stepInfo = steps[actualStep - 1]
        
        tvStepCount.text = "Step $actualStep of ${steps.size}"
        tvStepBadge.text = "Step $actualStep"
        tvStepTitle.text = stepInfo.title
        tvStepInstruction.text = stepInfo.instruction
        
        val ivStepImage = findViewById<ImageView>(R.id.ivStepImage)
        if (stepInfo.imageResId != null) {
            ivStepImage.visibility = View.VISIBLE
            ivStepImage.setImageResource(stepInfo.imageResId)
        } else {
            ivStepImage.visibility = View.GONE
        }
        
        // Show Pro Tip
        if (stepInfo.proTip.isNotEmpty()) {
            cvProTip.visibility = View.VISIBLE
            tvProTip.text = stepInfo.proTip
        } else {
            cvProTip.visibility = View.GONE
        }

        btnPrev.isEnabled = actualStep > 1
        btnPrev.alpha = if (actualStep > 1) 1f else 0.4f
        btnNext.text = if (actualStep == steps.size) "Finish ✨" else "Next →"

        updateProgressBar(actualStep, steps.size)
    }

    private fun updateProgressBar(step: Int, total: Int) {
        xpBarBg.post {
            val fillWidth = (step.toFloat() / total * xpBarBg.width).toInt()
            val params = progressFill.layoutParams
            params.width = fillWidth
            progressFill.layoutParams = params
        }
    }

    private fun saveProgress() {
        getSharedPreferences("allurea_progress", Context.MODE_PRIVATE)
            .edit()
            .putInt("${tutorialId}_step", currentStep)
            .apply()
        
        // FirebaseSyncManager.syncToFirebase(this)
    }

    private fun markComplete() {
        // Launch Assessment Activity to test skills improvement
        val intent = Intent(this, AssessmentActivity::class.java)
        intent.putExtra("tutorial_id", tutorialId)
        intent.putExtra("tutorial_name", tutorialName)
        startActivity(intent)
        finish()
    }

    private fun showSaveDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_save_progress, null)
        val tvMessage = dialogView.findViewById<TextView>(R.id.tvSaveMessage)
        val btnContinue = dialogView.findViewById<Button>(R.id.btnContinue)
        val btnExitHome = dialogView.findViewById<Button>(R.id.btnExitToHome)

        tvMessage.text = "Progress saved! You can come back and continue anytime."

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnContinue.setOnClickListener { dialog.dismiss() }
        btnExitHome.setOnClickListener { 
            dialog.dismiss()
            val intent = Intent(this, TutorialListActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish() 
        }

        dialog.show()
    }
}
