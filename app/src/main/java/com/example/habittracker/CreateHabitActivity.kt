package com.example.habittracker

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.habittracker.network.ApiService
import com.example.habittracker.network.RetrofitClient
import kotlinx.coroutines.launch

class CreateHabitActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_habit)

        val etName = findViewById<EditText>(R.id.etHabitName)
        val etDesc = findViewById<EditText>(R.id.etHabitDesc)
        val etTarget = findViewById<EditText>(R.id.etTargetCount)
        val rgFrequency = findViewById<RadioGroup>(R.id.rgFrequency)
        val btnSave = findViewById<Button>(R.id.btnSaveHabit)

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val desc = etDesc.text.toString()
            val targetStr = etTarget.text.toString()

            if (name.isBlank() || targetStr.isBlank()) {
                Toast.makeText(this, "Заполните название и цель", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val target = targetStr.toIntOrNull() ?: 1
            val frequency = if (rgFrequency.checkedRadioButtonId == R.id.rbDaily) "DAILY" else "WEEKLY"

            lifecycleScope.launch {
                try {
                    val request = ApiService.CreateHabitRequest(name, desc, target, frequency)
                    val response = RetrofitClient.apiService.createHabit(request)
                    if (response.isSuccessful) {
                        Toast.makeText(this@CreateHabitActivity, "Привычка создана", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@CreateHabitActivity, "Ошибка создания", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@CreateHabitActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}