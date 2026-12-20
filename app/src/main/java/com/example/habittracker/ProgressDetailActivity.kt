package com.example.habittracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.habittracker.network.CreateCompletionRequest
import com.example.habittracker.network.RetrofitClient
import kotlinx.coroutines.launch

class ProgressDetailActivity : AppCompatActivity() {

    private var progressId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_progress_detail)

        progressId = intent.getLongExtra("progressId", 0)
        val habitName = intent.getStringExtra("habitName")

        findViewById<TextView>(R.id.tvDetailHabitName).text = habitName
        val tvStatus = findViewById<TextView>(R.id.tvDetailStatus)
        val tvCurrentStreak = findViewById<TextView>(R.id.tvCurrentStreak)
        val tvMissedCount = findViewById<TextView>(R.id.tvMissedCount)
        val btnMarkDone = findViewById<Button>(R.id.btnMarkDone)
        val tvCurrentPeriodStreak = findViewById<TextView>(R.id.tvCurrentPeriodStreak)
        val btnViewStats = findViewById<Button>(R.id.btnViewStats)
        val btnMarkCompleted = findViewById<Button>(R.id.btnMarkCompleted)
        val btnAbandon = findViewById<Button>(R.id.btnAbandon)
        val tvPeriodProgress = findViewById<TextView>(R.id.tvPeriodProgress)

        loadProgressData(tvStatus, tvCurrentStreak, tvCurrentPeriodStreak, tvMissedCount, tvPeriodProgress)

        btnMarkCompleted.setOnClickListener {
            updateProgressStatus("COMPLETED")
        }

        btnAbandon.setOnClickListener {
            updateProgressStatus("ABANDONED")
        }

        btnViewStats.setOnClickListener {
            val intent = Intent(this, StatsActivity::class.java)
            intent.putExtra("progressId", progressId)
            startActivity(intent)
        }

        btnMarkDone.setOnClickListener {
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.apiService.addCompletion(
                        CreateCompletionRequest(progressId, "Выполнено из приложения")
                    )
                    if (response.isSuccessful) {
                        Toast.makeText(this@ProgressDetailActivity, "Успешно отмечено", Toast.LENGTH_SHORT).show()
                        loadProgressData(tvStatus, tvCurrentStreak, tvCurrentPeriodStreak, tvMissedCount, tvPeriodProgress)
                    } else {
                        Toast.makeText(this@ProgressDetailActivity, "Цель на сегодня достигнута", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@ProgressDetailActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateProgressStatus(newStatus: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.updateProgressStatus(
                    progressId,
                    com.example.habittracker.network.UpdateProgressStatusRequest(newStatus)
                )
                if (response.isSuccessful) {
                    Toast.makeText(this@ProgressDetailActivity,
                        if (newStatus == "COMPLETED") "Привычка освоена" else "Привычка брошена",
                        Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@ProgressDetailActivity, "Ошибка: ${response.errorBody()?.string()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProgressDetailActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadProgressData(tvStatus: TextView, tvCurrentStreak: TextView, tvCurrentPeriodStreak: TextView, tvMissedCount: TextView, tvPeriodProgress: TextView) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getMyProgresses()
                if (response.isSuccessful) {
                    val progress = response.body()?.find { it.id == progressId }
                    if (progress != null) {
                        tvStatus.text = "Статус: ${translateStatus(progress.status)}"
                        tvCurrentStreak.text = progress.currentCountStreak.toString()
                        tvCurrentPeriodStreak.text = progress.currentPeriodStreak.toString()
                        tvMissedCount.text = progress.missedCount.toString()
                        val periodLabel = if (progress.frequency == "WEEKLY") "За неделю" else "Сегодня"
                        tvPeriodProgress.text = "$periodLabel: ${progress.currentPeriodCount}/${progress.targetCount}"
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun translateStatus(status: String): String = when (status) {
        "ACTIVE" -> "В процессе"
        "COMPLETED" -> "Освоена"
        "ABANDONED" -> "Брошена"
        else -> status
    }
}