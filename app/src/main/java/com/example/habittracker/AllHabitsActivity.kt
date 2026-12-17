package com.example.habittracker

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.network.ApiService
import com.example.habittracker.network.HabitDto
import com.example.habittracker.network.RetrofitClient
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class AllHabitsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: HabitAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_all_habits)

        recyclerView = findViewById(R.id.rvAllHabits)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val fabCreateHabit = findViewById<FloatingActionButton>(R.id.fabCreateHabit)

        fabCreateHabit.setOnClickListener {
            startActivity(android.content.Intent(this, CreateHabitActivity::class.java))
        }

        loadAllHabits()
    }

    private fun loadAllHabits() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getHabits()
                if (response.isSuccessful && response.body() != null) {
                    val habits = response.body()!!
                    adapter = HabitAdapter(habits) { habit ->
                        startHabit(habit)
                    }
                    recyclerView.adapter = adapter
                } else {
                    Toast.makeText(this@AllHabitsActivity, "Ошибка загрузки", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AllHabitsActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startHabit(habit: HabitDto) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.startHabit(ApiService.StartHabitRequest(habit.id))
                if (response.isSuccessful) {
                    Toast.makeText(this@AllHabitsActivity, "Привычка начата", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@AllHabitsActivity, "Ошибка", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AllHabitsActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
            }
        }
    }
}