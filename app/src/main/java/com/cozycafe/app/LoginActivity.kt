package com.cozycafe.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// =====================================================
// PAGE 2: Login      (design: res/layout/activity_login.xml)
// Everything this page needs is inside this file.
// =====================================================
class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        // data vars
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        // ---- SharedPreferences: saved data on the phone ----
        val prefs = getSharedPreferences("cafe_prefs", Context.MODE_PRIVATE)

        // Show the last email that was used to log in
        etEmail.setText(prefs.getString("last_email", ""))

        btnLogin.setOnClickListener {
            // read data
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            //  Validation
            if (email.isEmpty()) {
                etEmail.error = "Email is required"
                Toast.makeText(this, "Email is required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Invalid Email Address"
                Toast.makeText(this, "Invalid Email Address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password.length < 8) {
                etPassword.error = "Password must be at least 8 characters"
                Toast.makeText(this, "Password must be at least 8 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            //  Compare with sign up data
            val savedEmail = prefs.getString("email", "") ?: ""
            val savedPassword = prefs.getString("password", "") ?: ""

            if (savedEmail.isEmpty()) {
                Toast.makeText(this, "No account found. Please sign up first.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (!email.equals(savedEmail, ignoreCase = true) || password != savedPassword) {
                Toast.makeText(this, "Wrong email or password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            //  Correct: remember the email and go to the Menu page
            prefs.edit().putString("last_email", email).apply()
            Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }

        //  Sign up" link
        findViewById<TextView>(R.id.tvGoSignUp).setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
            finish()
        }

        // ---- Tab bar buttons (each one opens a page) ----
        findViewById<TextView>(R.id.tabMenu).setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }
        findViewById<TextView>(R.id.tabOrder).setOnClickListener {
            startActivity(Intent(this, OrderActivity::class.java))
            finish()
        }
        findViewById<TextView>(R.id.tabSignUp).setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
            finish()
        }
    }
}
