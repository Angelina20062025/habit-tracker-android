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
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter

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
                val response = RetrofitClient.apiService.getProgressStats(progressId, 30)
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

                    drawChart(stats.dailyStats, stats.targetCount)
                }
            } catch (e: Exception) {
                Toast.makeText(this@StatsActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun drawChart(dailyStats: List<DailyStat>, targetCount: Int) {
        val barChart = findViewById<BarChart>(R.id.barChart)

        val lastDays = dailyStats.takeLast(10)

        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()

        lastDays.forEachIndexed { index, day ->
            entries.add(BarEntry(index.toFloat(), day.completedCount.toFloat()))
            labels.add(day.date.substring(5))
        }

        val dataSet = BarDataSet(entries, "")
        dataSet.colors = lastDays.map { day ->
            when {
                day.isGoalReached -> android.graphics.Color.parseColor("#4CAF50")
                day.completedCount > 0 -> android.graphics.Color.parseColor("#FFC107")
                else -> android.graphics.Color.parseColor("#F44336")
            }
        }
        dataSet.setDrawValues(false)

        val barData = BarData(dataSet)
        barData.barWidth = 0.5f

        barChart.data = barData

        val xAxis = barChart.xAxis
        xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)
        xAxis.labelRotationAngle = -90f
        xAxis.labelCount = labels.size
        xAxis.textSize = 10f

        val yAxis = barChart.axisLeft
        yAxis.granularity = 1f
        yAxis.axisMinimum = 0f
        yAxis.setDrawGridLines(true)
        yAxis.textSize = 11f

        barChart.axisRight.isEnabled = false
        barChart.description.isEnabled = false
        barChart.legend.isEnabled = false
        barChart.setFitBars(true)
        barChart.setScaleEnabled(false)
        barChart.setTouchEnabled(false)
        barChart.invalidate()
    }
}