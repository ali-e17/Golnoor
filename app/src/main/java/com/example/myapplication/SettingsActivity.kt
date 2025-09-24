package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val btnChangePass = findViewById<Button>(R.id.btnGoToChangePassword)
        val btnConfigPath = findViewById<Button>(R.id.btnGoToPathSettings)

        btnChangePass.setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }

        btnConfigPath.setOnClickListener {
            startActivity(Intent(this, RouteSettingsActivity::class.java))
        }
    }
}
