package com.cozycafe.app

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.CountDownTimer
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity


class OrderActivity : AppCompatActivity() {


    private val prices = listOf(40, 55, 60, 25, 80, 45)

    private lateinit var prefs: SharedPreferences
    private var timer: CountDownTimer? = null
    private var total = 0.0    // the total of the bill

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order)
            // get data stored
        prefs = getSharedPreferences("cafe_prefs", Context.MODE_PRIVATE)

        //   Remove buttons  ids
        findViewById<Button>(R.id.btnRemove1).setOnClickListener { askRemove(1) }
        findViewById<Button>(R.id.btnRemove2).setOnClickListener { askRemove(2) }
        findViewById<Button>(R.id.btnRemove3).setOnClickListener { askRemove(3) }
        findViewById<Button>(R.id.btnRemove4).setOnClickListener { askRemove(4) }
        findViewById<Button>(R.id.btnRemove5).setOnClickListener { askRemove(5) }
        findViewById<Button>(R.id.btnRemove6).setOnClickListener { askRemove(6) }

        //   confirm
        findViewById<Button>(R.id.btnConfirm).setOnClickListener { askTableNumber() }

        // ---- Back to Menu button ----
        findViewById<Button>(R.id.btnGoMenu).setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }

        // ---- Tab bar buttons (each one opens a page) ----
        findViewById<TextView>(R.id.tabMenu).setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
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

        refresh()
    }

    // Writes a number as money, for example 12.5 -> "12.50 EGP"
    private fun money(value: Double): String {
        return String.format("%.2f EGP", value)
    }

    // Shows or hides ONE row of the order. Returns the price of the row.
    private fun showRow(rowId: Int, qtyId: Int, priceId: Int, number: Int): Int {
        val quantity = prefs.getInt("qty$number", 0)
        val row = findViewById<View>(rowId)

        // Not ordered: hide the row
        if (quantity == 0) {
            row.visibility = View.GONE
            return 0
        }

        row.visibility = View.VISIBLE
        val rowPrice = quantity * prices[number - 1]
        findViewById<TextView>(qtyId).text = "x$quantity"
        findViewById<TextView>(priceId).text = "$rowPrice EGP"
        return rowPrice
    }

    // Shows the rows and calculates the bill
    private fun refresh() {
        var subtotal = 0
        subtotal += showRow(R.id.rowOrder1, R.id.tvOrderQty1, R.id.tvOrderPrice1, 1)
        subtotal += showRow(R.id.rowOrder2, R.id.tvOrderQty2, R.id.tvOrderPrice2, 2)
        subtotal += showRow(R.id.rowOrder3, R.id.tvOrderQty3, R.id.tvOrderPrice3, 3)
        subtotal += showRow(R.id.rowOrder4, R.id.tvOrderQty4, R.id.tvOrderPrice4, 4)
        subtotal += showRow(R.id.rowOrder5, R.id.tvOrderQty5, R.id.tvOrderPrice5, 5)
        subtotal += showRow(R.id.rowOrder6, R.id.tvOrderQty6, R.id.tvOrderPrice6, 6)

        // Arithmetic: service is 10% of the subtotal
        val service = subtotal * 0.10

        // Conditional logic: 10% discount if the subtotal is 200 or more
        var discount = 0.0
        if (subtotal >= 200) {
            discount = subtotal * 0.10
            findViewById<TextView>(R.id.tvDiscountNote).text = "You got a 10% discount!"
        } else {
            findViewById<TextView>(R.id.tvDiscountNote).text = "Spend 200 EGP or more to get 10% off"
        }

        // Arithmetic: total = subtotal + service - discount
        total = subtotal + service - discount

        findViewById<TextView>(R.id.tvSubtotal).text = money(subtotal.toDouble())
        findViewById<TextView>(R.id.tvService).text = money(service)
        findViewById<TextView>(R.id.tvDiscount).text = "- " + money(discount)
        findViewById<TextView>(R.id.tvTotal).text = money(total)

        // Conditional logic: the order is empty or not
        if (subtotal == 0) {
            findViewById<View>(R.id.tvEmpty).visibility = View.VISIBLE
            findViewById<View>(R.id.layoutBill).visibility = View.GONE
            findViewById<View>(R.id.btnConfirm).visibility = View.GONE
        } else {
            findViewById<View>(R.id.tvEmpty).visibility = View.GONE
            findViewById<View>(R.id.layoutBill).visibility = View.VISIBLE
            findViewById<View>(R.id.btnConfirm).visibility = View.VISIBLE
        }
    }

    // "Are you sure?" dialog before removing an item
    private fun askRemove(number: Int) {
        AlertDialog.Builder(this)
            .setTitle("Remove item?")
            .setMessage("Do you want to remove this item from your order?")
            .setPositiveButton("Remove") { _, _ ->
                prefs.edit().putInt("qty$number", 0).apply()
                refresh()
                Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // Input dialog: asks for the table number (1 to 20)
    private fun askTableNumber() {
        val etTable = EditText(this)
        etTable.hint = "Table number (1 - 20)"
        etTable.inputType = InputType.TYPE_CLASS_NUMBER

        val dialog = AlertDialog.Builder(this)
            .setTitle("Confirm order")
            .setMessage("Total: " + money(total))
            .setView(etTable)
            .setPositiveButton("Confirm", null)   // clicked below, so the dialog stays open on errors
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            // Validation of the table number
            val table = etTable.text.toString().trim().toIntOrNull()
            if (table == null) {
                etTable.error = "Table number is required"
                Toast.makeText(this, "Table number is required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (table < 1 || table > 20) {
                etTable.error = "Choose a table from 1 to 20"
                Toast.makeText(this, "Choose a table from 1 to 20", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            dialog.dismiss()
            confirmOrder(table)
        }
    }

    // The order is confirmed: clear it, show a message and start the timer
    private fun confirmOrder(table: Int) {
        val paid = total

        // Clear the saved quantities
        for (i in 1..6) {
            prefs.edit().putInt("qty$i", 0).apply()
        }
        refresh()

        // Confirmation dialog
        AlertDialog.Builder(this)
            .setTitle("Order confirmed!")
            .setMessage("Table $table\nTotal: ${money(paid)}\n\nYour order will be ready soon.")
            .setPositiveButton("OK", null)
            .show()

    }

    // Timer


}
