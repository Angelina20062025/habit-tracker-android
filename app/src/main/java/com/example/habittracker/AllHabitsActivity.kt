package com.example.habittracker

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.network.ApiService
import com.example.habittracker.network.HabitDto
import com.example.habittracker.network.ProgressDto
import com.example.habittracker.network.RetrofitClient
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import com.example.habittracker.network.CategoryDto
import kotlinx.coroutines.launch

class AllHabitsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private var selectedFrequency: String? = null
    private var selectedCategoryId: Long? = null
    private var filterCategories: List<CategoryDto> = emptyList()
    private lateinit var cache: CacheManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_all_habits)
        cache = CacheManager(this)
        recyclerView = findViewById(R.id.rvAllHabits)
        recyclerView.layoutManager = LinearLayoutManager(this)
        setupFilters()

        recyclerView = findViewById(R.id.rvAllHabits)
        recyclerView.layoutManager = LinearLayoutManager(this)

        findViewById<FloatingActionButton>(R.id.fabCreateHabit).setOnClickListener {
            startActivity(Intent(this, CreateHabitActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadAllHabits()
    }

    private fun loadAllHabits() {
        lifecycleScope.launch {
            try {
                val habitsResponse = RetrofitClient.apiService.getHabits(selectedFrequency, selectedCategoryId)
                val progressResponse = RetrofitClient.apiService.getMyProgresses()
//                if (habitsResponse.isSuccessful && habitsResponse.body() != null) {
//                    val habits = habitsResponse.body()!!
//                    val progresses: List<ProgressDto> =
//                        if (progressResponse.isSuccessful && progressResponse.body() != null)
//                            progressResponse.body()!! else emptyList()
//
//                    val startedIds = progresses.filter { it.status == "ACTIVE" }.map { it.habitId }.toSet()
//
//                    val adapter = HabitAdapter(
//                        habits = habits,
//                        startedHabitIds = startedIds,
//                        onStartClick = { habit -> startHabit(habit) },
//                        onDetailsClick = { habit ->
//                            val activeProgress = progresses.find {
//                                it.habitId == habit.id && it.status == "ACTIVE"
//                            }
//                            if (activeProgress != null) {
//                                val intent = Intent(this@AllHabitsActivity, ProgressDetailActivity::class.java)
//                                intent.putExtra("progressId", activeProgress.id)
//                                intent.putExtra("habitName", activeProgress.habitName)
//                                startActivity(intent)
//                            }
//                        }
//                    )
//                    recyclerView.adapter = adapter
//                }
                if (habitsResponse.isSuccessful && habitsResponse.body() != null) {
                    val habits = habitsResponse.body()!!

                    val progresses: List<ProgressDto> =
                        if (progressResponse.isSuccessful && progressResponse.body() != null)
                            progressResponse.body()!! else (cache.load("progress") ?: emptyList())

                    if (selectedFrequency == null && selectedCategoryId == null) {
                        cache.save("habits", habits)
                    }

                    showHabits(habits, progresses)
                } else {
                    fallbackHabitsFromCache()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AllHabitsActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fallbackHabitsFromCache() {
        val cachedHabits: List<HabitDto>? = cache.load("habits")
        if (cachedHabits != null) {
            val cachedProgresses: List<ProgressDto> = cache.load("progress") ?: emptyList()
            showHabits(cachedHabits, cachedProgresses)
            Toast.makeText(this, "Нет сети, показаны сохранённые привычки", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Ошибка сети", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showHabits(habits: List<HabitDto>, progresses: List<ProgressDto>) {
        val startedIds = progresses.filter { it.status == "ACTIVE" }.map { it.habitId }.toSet()

        val adapter = HabitAdapter(
            habits = habits,
            startedHabitIds = startedIds,
            onStartClick = { habit -> startHabit(habit) },
            onDetailsClick = { habit ->
                val activeProgress = progresses.find {
                    it.habitId == habit.id && it.status == "ACTIVE"
                }
                if (activeProgress != null) {
                    val intent = Intent(this@AllHabitsActivity, ProgressDetailActivity::class.java)
                    intent.putExtra("progressId", activeProgress.id)
                    intent.putExtra("habitName", activeProgress.habitName)
                    startActivity(intent)
                }
            }
        )
        recyclerView.adapter = adapter
    }

    private fun startHabit(habit: HabitDto) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.startHabit(
                    ApiService.StartHabitRequest(habit.id)
                )
                if (response.isSuccessful) {
                    Toast.makeText(this@AllHabitsActivity, "Привычка начата", Toast.LENGTH_SHORT).show()
                    loadAllHabits()
                } else {
                    Toast.makeText(this@AllHabitsActivity, "Ошибка", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AllHabitsActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupFilters() {
        val spinnerFrequency = findViewById<Spinner>(R.id.spinnerFrequency)
        val spinnerCategory = findViewById<Spinner>(R.id.spinnerFilterCategory)

        val freqAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listOf("Все", "Ежедневно", "Еженедельно")
        )
        freqAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFrequency.adapter = freqAdapter

        spinnerFrequency.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedFrequency = when (position) {
                    1 -> "DAILY"
                    2 -> "WEEKLY"
                    else -> null
                }
                loadAllHabits()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getCategories()
                if (response.isSuccessful && response.body() != null) {
                    val categories = response.body()!!
                    cache.save("categories", categories)
                    setupCategorySpinner(spinnerCategory, categories)
                } else {
                    fallbackCategoriesFromCache(spinnerCategory)
                }
            } catch (e: Exception) {
                fallbackCategoriesFromCache(spinnerCategory)
            }
        }
    }

    private fun fallbackCategoriesFromCache(spinnerCategory: Spinner) {
        val cachedCategories: List<CategoryDto>? = cache.load("categories")
        if (cachedCategories != null) {
            setupCategorySpinner(spinnerCategory, cachedCategories)
        }
    }

    private fun setupCategorySpinner(spinnerCategory: Spinner, categories: List<CategoryDto>) {
        filterCategories = categories
        val names = ArrayList<String>()
        names.add("Все категории")
        names.addAll(filterCategories.map { it.name })

        val adapter = ArrayAdapter(
            this@AllHabitsActivity,
            android.R.layout.simple_spinner_item,
            names
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedCategoryId = if (position > 0) filterCategories[position - 1].id else null
                loadAllHabits()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

//        lifecycleScope.launch {
//            try {
//                val response = RetrofitClient.apiService.getCategories()
//                if (response.isSuccessful && response.body() != null) {
//                    filterCategories = response.body()!!
//                    val names = ArrayList<String>()
//                    names.add("Все категории")
//                    names.addAll(filterCategories.map { it.name })
//
//                    val adapter = ArrayAdapter(
//                        this@AllHabitsActivity,
//                        android.R.layout.simple_spinner_item,
//                        names
//                    )
//                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//                    spinnerCategory.adapter = adapter
//
//                    spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
//                        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
//                            selectedCategoryId = if (position > 0) filterCategories[position - 1].id else null
//                            loadAllHabits()
//                        }
//
//                        override fun onNothingSelected(parent: AdapterView<*>?) {}
//                    }
//                }
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
    }
}