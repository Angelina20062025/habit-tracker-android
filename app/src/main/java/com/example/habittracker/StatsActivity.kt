package com.example.habittracker

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.habittracker.network.DailyStat
import com.example.habittracker.network.RetrofitClient
import kotlinx.coroutines.launch

class StatsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)

        val progressId = intent.getLongExtra("progressId", 0)
        val tvTitle = findViewById<TextView>(R.id.tvStatsTitle)
        val tvSummary = findViewById<TextView>(R.id.tvStatsSummary)
        val gridCalendar = findViewById<GridLayout>(R.id.gridCalendar)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getProgressStats(progressId, 28)
                if (response.isSuccessful && response.body() != null) {
                    val stats = response.body()!!
                    
                    tvTitle.text = "Статистика: ${stats.habitName}"
                    tvSummary.text = "Всего выполнено: ${stats.totalCompletions} раз\n" +
                            "Текущая серия периодов: ${stats.currentPeriodStreak}\n" +
                            "Текущая серия отметок: ${stats.currentCountStreak}\n" +
                            "Максимальная серия периодов: ${stats.maxPeriodStreak}\n" +
                            "Максимальная серия отметок: ${stats.maxCountStreak}\n"

                    gridCalendar.removeAllViews()

                    for (day in stats.dailyStats) {
                        val textView = TextView(this@StatsActivity)
                        val params = GridLayout.LayoutParams()
                        params.width = 0
                        params.height = 100
                        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                        params.setMargins(4, 4, 4, 4)
                        textView.layoutParams = params
                        
                        textView.text = day.date.substring(8, 10)
                        textView.gravity = android.view.Gravity.CENTER
                        textView.setTextColor(Color.WHITE)
                        
                        if (day.isGoalReached) {
                            textView.setBackgroundColor(Color.parseColor("#4CAF50"))
                        } else if (day.completedCount > 0) {
                            textView.setBackgroundColor(Color.parseColor("#FFC107"))
                        } else {
                            textView.setBackgroundColor(Color.parseColor("#F44336"))
                        }
                        
                        gridCalendar.addView(textView)
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@StatsActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
            }
        }
    }
}