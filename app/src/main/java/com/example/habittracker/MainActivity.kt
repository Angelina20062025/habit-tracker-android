package com.example.habittracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.network.ProgressDto
import com.example.habittracker.network.RetrofitClient
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: ProgressAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        toolbar.inflateMenu(R.menu.main_menu)
        toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_profile) {
                startActivity(Intent(this, ProfileActivity::class.java))
                true
            } else {
                false
            }
        }

        findViewById<Button>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
//        findViewById<Button>(R.id.btnStats).setOnClickListener {
//            startActivity(Intent(this, OverallStatsActivity::class.java))
//        }
        findViewById<Button>(R.id.btnAddHabit).setOnClickListener {
            startActivity(Intent(this, CreateHabitActivity::class.java))
        }

        recyclerView = findViewById(R.id.rvHabits)
        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    override fun onResume() {
        super.onResume()
        loadMyProgresses()
    }

    private fun loadMyProgresses() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getMyProgresses()
                if (response.isSuccessful && response.body() != null) {
                    val progresses = response.body()!!
                    adapter = ProgressAdapter(progresses) { progress ->
                        val intent = Intent(this@MainActivity, ProgressDetailActivity::class.java)
                        intent.putExtra("progressId", progress.id)
                        intent.putExtra("habitName", progress.habitName)
                        startActivity(intent)
                    }
                    recyclerView.adapter = adapter
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
            }
        }
    }
}