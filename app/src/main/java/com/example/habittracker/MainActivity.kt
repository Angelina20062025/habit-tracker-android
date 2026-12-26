package com.example.habittracker
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.network.CategoryDto
import com.example.habittracker.network.ProgressDto
import com.example.habittracker.network.RetrofitClient
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: ProgressAdapter
    private lateinit var recyclerView: RecyclerView

    private var selectedFrequency: String? = null
    private var selectedCategoryId: Long? = null
    private var filterCategories: List<CategoryDto> = emptyList()
    private lateinit var cache: CacheManager

    private var selectedCompletion: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cache = CacheManager(this)
        recyclerView = findViewById(R.id.rvHabits)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Трекер привычек"

        findViewById<Button>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        findViewById<Button>(R.id.btnStats).setOnClickListener {
            startActivity(Intent(this, OverallStatsActivity::class.java))
        }
        findViewById<Button>(R.id.btnAddHabit).setOnClickListener {
            startActivity(Intent(this, AllHabitsActivity::class.java))
        }
        findViewById<Button>(R.id.btnArchive).setOnClickListener {
            startActivity(Intent(this, ArchiveActivity::class.java))
        }

        recyclerView = findViewById(R.id.rvHabits)
        recyclerView.layoutManager = LinearLayoutManager(this)

        setupFilters()
    }

    override fun onResume() {
        super.onResume()
        loadMyProgresses()
    }

    private fun loadMyProgresses() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getMyProgresses(
                    selectedFrequency,
                    selectedCategoryId,
                    selectedCompletion
                )
                if (response.isSuccessful && response.body() != null) {
                    val progresses = response.body()!!
                    val activeOnly = progresses.filter { it.status == "ACTIVE" }

                    if (selectedFrequency == null && selectedCategoryId == null && selectedCompletion == null) {
                        cache.save("progress", activeOnly)
                    }

                    showProgresses(activeOnly)
                } else {
                    fallbackFromCache()
                }
            } catch (e: Exception) {
                fallbackFromCache()
            }
        }
    }

    private fun fallbackFromCache() {
        val cached: List<ProgressDto>? = cache.load("progress")
        if (cached != null) {
            showProgresses(cached)
            Toast.makeText(this, "Нет сети, показаны сохранённые данные", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Ошибка сети", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showProgresses(list: List<ProgressDto>) {
        adapter = ProgressAdapter(list) { progress ->
            val intent = Intent(this@MainActivity, ProgressDetailActivity::class.java)
            intent.putExtra("progressId", progress.id)
            intent.putExtra("habitName", progress.habitName)
            startActivity(intent)
        }
        recyclerView.adapter = adapter
    }

//    private fun loadMyProgresses() {
//        lifecycleScope.launch {
//            try {
//                val response = RetrofitClient.apiService.getMyProgresses(
//                    selectedFrequency,
//                    selectedCategoryId,
//                    selectedCompletion
//                )
//                if (response.isSuccessful && response.body() != null) {
//                    val progresses = response.body()!!
//                    val activeOnly = progresses.filter { it.status == "ACTIVE" }
//                    adapter = ProgressAdapter(activeOnly) { progress ->
//                        val intent = Intent(this@MainActivity, ProgressDetailActivity::class.java)
//                        intent.putExtra("progressId", progress.id)
//                        intent.putExtra("habitName", progress.habitName)
//                        startActivity(intent)
//                    }
//                    recyclerView.adapter = adapter
//                }
//            } catch (e: Exception) {
//                Toast.makeText(this@MainActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }

    private fun setupFilters() {
        val spinnerFrequency = findViewById<Spinner>(R.id.spinnerFrequency)
        val spinnerCategory = findViewById<Spinner>(R.id.spinnerFilterCategory)
        val spinnerCompletion = findViewById<Spinner>(R.id.spinnerMainCompletion)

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
                loadMyProgresses()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getCategories()
                if (response.isSuccessful && response.body() != null) {
                    filterCategories = response.body()!!
                    val names = ArrayList<String>()
                    names.add("Все категории")
                    names.addAll(filterCategories.map { it.name })

                    val categoryAdapter = ArrayAdapter(
                        this@MainActivity,
                        android.R.layout.simple_spinner_item,
                        names
                    )
                    categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinnerCategory.adapter = categoryAdapter

                    spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                            selectedCategoryId = if (position > 0) filterCategories[position - 1].id else null
                            loadMyProgresses()
                        }

                        override fun onNothingSelected(parent: AdapterView<*>?) {}
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val compAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listOf("Все", "Выполненные", "Невыполненные")
        )
        compAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCompletion.adapter = compAdapter

        spinnerCompletion.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedCompletion = when (position) {
                    1 -> "DONE"
                    2 -> "NOT_DONE"
                    else -> null
                }
                loadMyProgresses()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
}