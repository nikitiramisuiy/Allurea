package com.example.allurea

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.example.allurea.FirebaseSyncManager

class LoginActivity : AppCompatActivity() {

    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var loginButton: MaterialButton
    private lateinit var registerLink: TextView
    private lateinit var forgotPasswordLink: TextView
    private lateinit var auth: FirebaseAuth

    override fun onStart() {
        super.onStart()
        // Check if user is already signed in (auto-login)
        val currentUser = auth.currentUser
        if (currentUser != null) {
            if (currentUser.email == "admin@allurea.com") {
                startActivity(Intent(this, AdminDashboardActivity::class.java))
            } else {
                startActivity(Intent(this, MainActivity::class.java))
            }
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()

        // Initialize views
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        loginButton = findViewById(R.id.loginButton)
        registerLink = findViewById(R.id.registerLink)
        forgotPasswordLink = findViewById(R.id.forgotPasswordLink)

        // Set overall click listeners
        setupClickListeners()

        val isAdmin = intent.getBooleanExtra("IS_ADMIN", false)
        if (isAdmin) {
            loginButton.text = "Admin Login"
            forgotPasswordLink.visibility = android.view.View.GONE
            (forgotPasswordLink.parent as? android.view.View)?.visibility = android.view.View.GONE
            
            // Repurpose the register link as a "Return to Welcome Page" button
            val regParent = registerLink.parent as? android.view.ViewGroup
            regParent?.visibility = android.view.View.VISIBLE
            val label = regParent?.getChildAt(0) as? android.widget.TextView
            label?.text = "Wrong place? "
            registerLink.visibility = android.view.View.VISIBLE
            registerLink.text = "Return to Welcome"
            registerLink.setOnClickListener {
                startActivity(Intent(this, WelcomeActivity::class.java))
                finish()
            }
            
            Toast.makeText(this, "Admin Login Mode", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupClickListeners() {
        loginButton.setOnClickListener { loginUser() }

        registerLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        forgotPasswordLink.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }

    private fun loginUser() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (TextUtils.isEmpty(email)) {
            emailEditText.error = "Email required"
            return
        }
        if (TextUtils.isEmpty(password)) {
            passwordEditText.error = "Password required"
            return
        }

        loginButton.isEnabled = false
        loginButton.text = "Logging in..."

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                loginButton.isEnabled = true
                loginButton.text = "Login"

                if (task.isSuccessful) {
                    val isAdmin = intent.getBooleanExtra("IS_ADMIN", false)
                    
                    if (email == "admin@allurea.com") {
                        Toast.makeText(this@LoginActivity, "Admin login successful!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@LoginActivity, AdminDashboardActivity::class.java))
                        finish()
                    } else {
                        if (isAdmin) {
                            // Trying to login as admin but not admin email
                            auth.signOut()
                            Toast.makeText(this@LoginActivity, "Not an admin account", Toast.LENGTH_SHORT).show()
                            return@addOnCompleteListener
                        }
                        loginButton.text = "Syncing..."
                        FirebaseSyncManager.fetchFromFirebase(this@LoginActivity) {
                            Toast.makeText(this@LoginActivity, "Login successful!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                            finish()
                        }
                    }
                } else {
                    Toast.makeText(
                        this,
                        "Login failed: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}
