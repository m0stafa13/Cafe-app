
package com.cozycafe.app

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import androidx.appcompat.app.AppCompatActivity


class SplashActivity : AppCompatActivity() {

    private var timer: CountDownTimer? = null
    private var opened = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // timer
        timer = object : CountDownTimer(3000, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                // Nothing
            }

            override fun onFinish() {
                openLogin()
            }

        }.start()
    }

    // Opens the Login page and closes the splash
    private fun openLogin() {
        if (opened) return
        opened = true
        timer?.cancel()

        // go to login page
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
