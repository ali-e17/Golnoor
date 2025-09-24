package com.example.myapplication

import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ChangePasswordActivity : AppCompatActivity() {

    lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)

        val oldPasswordInput = findViewById<EditText>(R.id.oldPasswordInput)
        val newPasswordInput = findViewById<EditText>(R.id.newPasswordInput)
        val submitButton = findViewById<Button>(R.id.btnSubmitPasswordChange)

        // حالت پیش‌فرض دکمه: غیرفعال
        submitButton.isEnabled = false

        // TextWatcher برای کنترل فعال بودن دکمه
        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val oldPass = oldPasswordInput.text.toString().trim()
                val newPass = newPasswordInput.text.toString().trim()

                submitButton.isEnabled = oldPass.isNotEmpty() && newPass.isNotEmpty()
                // تغییر رنگ رو نمی‌نویسیم، چون در drawable/rounded_button.xml با selector کنترل میشه ✅
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        oldPasswordInput.addTextChangedListener(watcher)
        newPasswordInput.addTextChangedListener(watcher)

        // کلیک روی دکمه
        submitButton.setOnClickListener {
            val oldPass = oldPasswordInput.text.toString().trim()
            val newPass = newPasswordInput.text.toString().trim()
            val savedPass = prefs.getString("password", "1234")

            if (oldPass == savedPass) {
                prefs.edit().putString("password", newPass).apply()
                Toast.makeText(this, "رمز با موفقیت تغییر کرد ✅", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "رمز فعلی نادرست است ❌", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
