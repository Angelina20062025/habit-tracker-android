package com.example.habittracker

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.habittracker.network.RetrofitClient
import kotlinx.coroutines.launch

class OverallStatsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_overall_stats)

        val tvTotalHabits = findViewById<TextView>(R.id.tvTotalHabits)
        val tvActive = findViewById<TextView>(R.id.tvActive)
        val tvCompleted = findViewById<TextView>(R.id.tvCompleted)
        val tvAbandoned = findViewById<TextView>(R.id.tvAbandoned)
        val tvTotalCompletions = findViewById<TextView>(R.id.tvTotalCompletions)
        val tvMaxCountStreak = findViewById<TextView>(R.id.tvMaxCountStreak)
        val tvMaxPeriodStreak = findViewById<TextView>(R.id.tvMaxPeriodStreak)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getOverallStats()
                if (response.isSuccessful && response.body() != null) {
                    val stats = response.body()!!
                    tvTotalHabits.text = "Всего привычек: ${stats.totalHabits}"
                    tvActive.text = "В процессе: ${stats.activeCount}"
                    tvCompleted.text = "Освоено: ${stats.completedCount}"
                    tvAbandoned.text = "Забыто: ${stats.abandonedCount}"
                    tvTotalCompletions.text = "Всего выполнено отметок: ${stats.totalCompletions}"

                    tvMaxCountStreak.text = "Максимальная серия по отметкам: ${stats.maxCountStreak} (${stats.maxCountStreakHabitName})"
                    tvMaxPeriodStreak.text = "Максимальная серия по периодам: ${stats.maxPeriodStreak} (${stats.maxPeriodStreakHabitName})"
                }
            } catch (e: Exception) {
                Toast.makeText(this@OverallStatsActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
            }
        }
    }
}