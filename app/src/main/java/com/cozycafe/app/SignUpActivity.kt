package com.cozycafe.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity


class SignUpActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        //  connection with ids
        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirm = findViewById<EditText>(R.id.etConfirm)
        val btnSignUp = findViewById<Button>(R.id.btnSignUp)

        //Sign Up button
        btnSignUp.setOnClickListener {
            //   Read what the user typed
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val confirm = etConfirm.text.toString()

            //  Validation
            if (name.length < 3) {
                etName.error = "Name must be at least 3 characters"
                Toast.makeText(this, "Name must be at least 3 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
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
            if (confirm != password) {
                etConfirm.error = "Passwords do not match"
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 3) Everything is correct: save the account with SharedPreferences
            val prefs = getSharedPreferences("cafe_prefs", Context.MODE_PRIVATE)
            prefs.edit()
                .putString("name", name)
                .putString("email", email)
                .putString("password", password)
                .putString("last_email", email)
                .apply()
                 Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show()

                 startActivity(Intent(this, LoginActivity::class.java))
                 finish()


        }

        findViewById<TextView>(R.id.tvGoLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

         findViewById<TextView>(R.id.tabMenu).setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }
        findViewById<TextView>(R.id.tabOrder).setOnClickListener {
            startActivity(Intent(this, OrderActivity::class.java))
            finish()
        }
        findViewById<TextView>(R.id.tabLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
