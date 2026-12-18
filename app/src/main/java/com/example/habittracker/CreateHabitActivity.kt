package com.example.habittracker

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.habittracker.network.ApiService
import com.example.habittracker.network.RetrofitClient
import kotlinx.coroutines.launch
import com.example.habittracker.network.CategoryDto
import com.example.habittracker.network.CreateCategoryRequest

class CreateHabitActivity : AppCompatActivity() {
    private var categories: List<CategoryDto> = emptyList()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_habit)

        val etName = findViewById<EditText>(R.id.etHabitName)
        val etDesc = findViewById<EditText>(R.id.etHabitDesc)
        val etTarget = findViewById<EditText>(R.id.etTargetCount)
        val rgFrequency = findViewById<RadioGroup>(R.id.rgFrequency)
        val btnSave = findViewById<Button>(R.id.btnSaveHabit)
        val spinner = findViewById<Spinner>(R.id.spinnerCategory)
        val etNewCategory = findViewById<EditText>(R.id.etNewCategory)

        loadCategories(spinner)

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
            val newCategoryName = etNewCategory.text.toString().trim()

            lifecycleScope.launch {
                try {
                    var categoryId: Long? = null

                    if (newCategoryName.isNotBlank()) {
                        val catResponse = RetrofitClient.apiService.createCategory(CreateCategoryRequest(newCategoryName))
                        if (catResponse.isSuccessful) {
                            categoryId = catResponse.body()?.id
                        }
                    } else if (spinner.selectedItemPosition > 0) {
                        categoryId = categories[spinner.selectedItemPosition - 1].id
                    }
                    val request = ApiService.CreateHabitRequest(name, desc, target, frequency, categoryId)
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

    private fun loadCategories(spinner: Spinner) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getCategories()
                if (response.isSuccessful && response.body() != null) {
                    categories = response.body()!!
                    val names = ArrayList<String>()
                    names.add("— Без категории —")
                    names.addAll(categories.map { it.name })
                    val adapter = ArrayAdapter(
                        this@CreateHabitActivity,
                        android.R.layout.simple_spinner_item,
                        names
                    )
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinner.adapter = adapter
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}