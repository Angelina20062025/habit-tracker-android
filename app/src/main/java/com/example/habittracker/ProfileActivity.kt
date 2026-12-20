package com.example.habittracker

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.habittracker.network.ProgressDto
import com.example.habittracker.network.RetrofitClient
import com.example.habittracker.network.TokenManager
import com.example.habittracker.network.ApiService.UpdateReminderRequest
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private var progresses: List<ProgressDto> = emptyList()
    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        tvName = findViewById(R.id.tvProfileName)
        tvEmail = findViewById(R.id.tvProfileEmail)
        val spinner = findViewById<Spinner>(R.id.spinnerProgress)
        val etTime = findViewById<EditText>(R.id.etReminderTime)
        val btnSave = findViewById<Button>(R.id.btnSaveReminder)
        val btnEditProfile = findViewById<Button>(R.id.btnEditProfile)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        loadProgresses(spinner)

        btnEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        btnSave.setOnClickListener {
            val selectedIndex = spinner.selectedItemPosition
            if (selectedIndex >= 0 && selectedIndex < progresses.size) {
                val progress = progresses[selectedIndex]
                val time = etTime.text.toString()

                lifecycleScope.launch {
                    try {
                        val request = UpdateReminderRequest(true, time)
                        val response = RetrofitClient.apiService.updateReminder(progress.id, request)
                        if (response.isSuccessful) {
                            if (android.os.Build.VERSION.SDK_INT >= 33) {
                                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
                            }
                            Toast.makeText(this@ProfileActivity, "Напоминание сохранено", Toast.LENGTH_SHORT).show()
                            scheduleLocalReminder(progress.habitName, time)
                        } else {
                            Toast.makeText(this@ProfileActivity, "Ошибка", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@ProfileActivity, "Некорректный формат", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btnLogout.setOnClickListener {
            TokenManager.token = null
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfile(tvName, tvEmail)
    }

    private fun loadProfile(tvName: TextView, tvEmail: TextView) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getMyProfile()
                if (response.isSuccessful && response.body() != null) {
                    val profile = response.body()!!
                    tvName.text = "${profile.firstName} ${profile.lastName} (@${profile.username})"
                    tvEmail.text = profile.email
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun loadProgresses(spinner: Spinner) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getMyProgresses()
                if (response.isSuccessful && response.body() != null) {
                    progresses = response.body()!!.filter { it.status == "ACTIVE" }
                    val habitNames = progresses.map { it.habitName }
                    val adapter = ArrayAdapter(this@ProfileActivity, android.R.layout.simple_spinner_item, habitNames)
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinner.adapter = adapter
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun scheduleLocalReminder(habitName: String, timeStr: String) {
        try {
            val parts = timeStr.split(":")
            val hour = parts[0].toInt()
            val minute = parts[1].toInt()

            val calendar = java.util.Calendar.getInstance()
            calendar.set(java.util.Calendar.HOUR_OF_DAY, hour)
            calendar.set(java.util.Calendar.MINUTE, minute)
            calendar.set(java.util.Calendar.SECOND, 0)
            if (calendar.timeInMillis <= System.currentTimeMillis()) {
                calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)
            }

            val intent = Intent(this, ReminderReceiver::class.java).apply {
                putExtra("habitName", habitName)
            }
            val pendingIntent = android.app.PendingIntent.getBroadcast(
                this, 0, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )

            val alarmManager = getSystemService(ALARM_SERVICE) as android.app.AlarmManager
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    android.app.AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    android.app.AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }

            Toast.makeText(this, "Уведомление запланировано на $timeStr", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка планирования уведомления", Toast.LENGTH_SHORT).show()
        }
    }
}