package com.example.myapplication

import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RouteSettingsActivity : AppCompatActivity() {

    lateinit var ipInput: EditText
    lateinit var pathInput: EditText
    lateinit var saveButton: Button
    lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_route_settings)

        ipInput = findViewById(R.id.ipInput)
        pathInput = findViewById(R.id.pathInput)
        saveButton = findViewById(R.id.btnSaveRoute)
        prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)

        // بارگذاری مقادیر قبلی
        ipInput.setText(prefs.getString("ip", ""))
        pathInput.setText(prefs.getString("path", ""))

        // حالت اولیه دکمه
        saveButton.isEnabled = ipInput.text.isNotEmpty() && pathInput.text.isNotEmpty()

        // مانیتور کردن تغییرات فیلدها
        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val ip = ipInput.text.toString().trim()
                val path = pathInput.text.toString().trim()
                saveButton.isEnabled = ip.isNotEmpty() && path.isNotEmpty()
                // رنگ دکمه با selector توی drawable/rounded_button کنترل میشه
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        ipInput.addTextChangedListener(watcher)
        pathInput.addTextChangedListener(watcher)

        saveButton.setOnClickListener {
            val ip = ipInput.text.toString().trim()
            val path = pathInput.text.toString().trim()

            prefs.edit().putString("ip", ip).putString("path", path).apply()
            Toast.makeText(this, "✅ مسیر با موفقیت ذخیره شد", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
