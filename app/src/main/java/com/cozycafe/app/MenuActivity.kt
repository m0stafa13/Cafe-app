package com.cozycafe.app

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity


class MenuActivity : AppCompatActivity() {


    private val prices = listOf(40, 55, 60, 25, 80, 45)

    private lateinit var prefs: SharedPreferences
    private lateinit var tvSummary: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)
// data from memory
        prefs = getSharedPreferences("cafe_prefs", Context.MODE_PRIVATE)
        tvSummary = findViewById(R.id.tvSummary)


        val name = prefs.getString("name", "") ?: ""
        if (name.isEmpty()) {
            findViewById<TextView>(R.id.tvGreeting).text = "Hi, friend"
        } else {
            findViewById<TextView>(R.id.tvGreeting).text = "Hi, $name"
        }


        setupItem(1, R.id.btnMinus1, R.id.btnPlus1, R.id.tvQty1)
        setupItem(2, R.id.btnMinus2, R.id.btnPlus2, R.id.tvQty2)
        setupItem(3, R.id.btnMinus3, R.id.btnPlus3, R.id.tvQty3)
        setupItem(4, R.id.btnMinus4, R.id.btnPlus4, R.id.tvQty4)
        setupItem(5, R.id.btnMinus5, R.id.btnPlus5, R.id.tvQty5)
        setupItem(6, R.id.btnMinus6, R.id.btnPlus6, R.id.tvQty6)

        updateSummary()

        //  View Order
        findViewById<Button>(R.id.btnViewOrder).setOnClickListener {
            startActivity(Intent(this, OrderActivity::class.java))
            finish()
        }

     // nav bar
        findViewById<TextView>(R.id.tabOrder).setOnClickListener {
            startActivity(Intent(this, OrderActivity::class.java))
            finish()
        }
        findViewById<TextView>(R.id.tabLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
        findViewById<TextView>(R.id.tabSignUp).setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
            finish()
        }
    }


        private fun setupItem(number: Int, minusId: Int, plusId: Int, qtyId: Int) {
            val tvQty = findViewById<TextView>(qtyId)

            // Show the saved quantity
            tvQty.text = prefs.getInt("qty$number", 0).toString()

            // + button
            findViewById<Button>(plusId).setOnClickListener {
                val quantity = prefs.getInt("qty$number", 0)
                if (quantity >= 10) {
                    Toast.makeText(this, "Maximum 10 for each item", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                prefs.edit().putInt("qty$number", quantity + 1).apply()
                tvQty.text = (quantity + 1).toString()
                updateSummary()
            }

            // - button
            findViewById<Button>(minusId).setOnClickListener {
                val quantity = prefs.getInt("qty$number", 0)
                if (quantity > 0) {
                    prefs.edit().putInt("qty$number", quantity - 1).apply()
                    tvQty.text = (quantity - 1).toString()
                    updateSummary()
                }
            }
        }

     private fun updateSummary() {
        var totalItems = 0
        var totalPrice = 0

        for (i in 1..6) {
            val quantity = prefs.getInt("qty$i", 0)
            totalItems += quantity
            totalPrice += quantity * prices[i - 1]
        }

        tvSummary.text = "Items: $totalItems  |  Total: $totalPrice EGP"
    }
}
