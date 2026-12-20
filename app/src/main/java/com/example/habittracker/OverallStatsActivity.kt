package com.example.habittracker

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.habittracker.network.RetrofitClient
import kotlinx.coroutines.launch
import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.provider.MediaStore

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
        val btnDownloadReport = findViewById<Button>(R.id.btnDownloadReport)

        btnDownloadReport.setOnClickListener {
            downloadReport()
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getOverallStats()
                if (response.isSuccessful && response.body() != null) {
                    val stats = response.body()!!
                    tvTotalHabits.text = "Всего привычек: ${stats.totalHabits}"
                    tvActive.text = "В процессе: ${stats.activeCount}"
                    tvCompleted.text = "Освоено: ${stats.completedCount}"
                    tvAbandoned.text = "Брошено: ${stats.abandonedCount}"
                    tvTotalCompletions.text = "Всего выполнено отметок: ${stats.totalCompletions}"

                    tvMaxCountStreak.text = "Максимальная серия по отметкам: ${stats.maxCountStreak} (${stats.maxCountStreakHabitName})"
                    tvMaxPeriodStreak.text = "Максимальная серия по периодам: ${stats.maxPeriodStreak} (${stats.maxPeriodStreakHabitName})"
                }
            } catch (e: Exception) {
                Toast.makeText(this@OverallStatsActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun downloadReport() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.downloadReport()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val fileName = "habits_report_${System.currentTimeMillis()}.xlsx"
                    val mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val contentValues = ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        }

                        val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                        if (uri != null) {
                            contentResolver.openOutputStream(uri)?.use { outputStream ->
                                body.byteStream().use { inputStream ->
                                    inputStream.copyTo(outputStream)
                                }
                            }
                            Toast.makeText(this@OverallStatsActivity, "Отчёт сохранён в Downloads", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(this@OverallStatsActivity, "Не удалось сохранить файл", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                        if (!downloadsDir.exists()) downloadsDir.mkdirs()
                        val file = java.io.File(downloadsDir, fileName)
                        java.io.FileOutputStream(file).use { outputStream ->
                            body.byteStream().use { inputStream ->
                                inputStream.copyTo(outputStream)
                            }
                        }
                        Toast.makeText(this@OverallStatsActivity, "Отчёт сохранён в Downloads", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(this@OverallStatsActivity, "Ошибка скачивания", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@OverallStatsActivity, "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}