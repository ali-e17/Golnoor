package com.example.myapplication

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var sharedPrefs: SharedPreferences
    private val sliderValues = IntArray(10) { 0 }

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPrefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)

        fun setupSlider(seekBarId: Int, labelId: Int, valueId: Int, sliderIndex: Int) {
            val seekBar = findViewById<SeekBar>(seekBarId)
            val labelTitle = findViewById<TextView>(labelId)
            val labelValue = findViewById<TextView>(valueId)

            val savedProgress = sharedPrefs.getInt("slider_${sliderIndex}", 0)
            seekBar.progress = savedProgress
            labelTitle.text = "Slider ${sliderIndex + 1}"
            labelValue.text = savedProgress.toString()
            sliderValues[sliderIndex] = savedProgress

            seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    labelValue.text = progress.toString()
                    sliderValues[sliderIndex] = progress
                    sharedPrefs.edit().putInt("slider_${sliderIndex}", progress).apply()
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        // راه‌اندازی 10 اسلایدر
        for (i in 0 until 10) {
            val seekBarId = resources.getIdentifier("seekBar${i + 1}", "id", packageName)
            val labelId = resources.getIdentifier("label${i + 1}_title", "id", packageName)
            val valueId = resources.getIdentifier("label${i + 1}_value", "id", packageName)
            setupSlider(seekBarId, labelId, valueId, i)
        }

        // دکمه رفتن به تنظیمات
        val goToSettingsBtn = findViewById<ImageButton>(R.id.btnGoToChangePassword)
        goToSettingsBtn.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // دکمه ارسال دستی
        val sendBtn = findViewById<Button>(R.id.btnSend)
        sendBtn.setOnClickListener {
            val ip = sharedPrefs.getString("ip", null)
            val path = sharedPrefs.getString("path", null)

            if (ip.isNullOrEmpty() || path.isNullOrEmpty()) {
                Toast.makeText(this, "لطفاً مسیر را در تنظیمات وارد کنید ❌", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val jsonString = buildJsonFromSliders()
            sendJsonToESP(ip, path, jsonString)
        }
    }

    private fun buildJsonFromSliders(): String {
        val json = JSONObject()
        for (i in sliderValues.indices) {
            json.put("slider${i + 1}", sliderValues[i])
        }
        return json.toString(4)
    }

    private fun sendJsonToESP(ip: String, path: String, jsonString: String, retryCount: Int = 0) {
        val maxRetries = 10
        val retryDelay = 3000L

        val url = "http://$ip$path"
        val client = OkHttpClient()
        val JSON = "application/json; charset=utf-8".toMediaType()
        val body = jsonString.toRequestBody(JSON)

        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    if (retryCount < maxRetries) {
                        Toast.makeText(this@MainActivity, "❌ ارسال ناموفق - تلاش مجدد...", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MainActivity, "❌ ارسال ناموفق - تلاش‌ها تمام شد", Toast.LENGTH_SHORT).show()
                    }
                }

                if (retryCount < maxRetries) {
                    android.os.Handler(mainLooper).postDelayed({
                        sendJsonToESP(ip, path, jsonString, retryCount + 1)
                    }, retryDelay)
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "✅ ارسال موفق!", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }
}
