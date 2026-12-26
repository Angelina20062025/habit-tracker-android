package com.example.habittracker

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.network.ProgressDto
import com.example.habittracker.network.RetrofitClient
import kotlinx.coroutines.launch

class ArchiveActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_archive)

        recyclerView = findViewById(R.id.rvArchive)
        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    override fun onResume() {
        super.onResume()
        loadArchived()
    }

    private fun loadArchived() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getMyProgresses()
                if (response.isSuccessful && response.body() != null) {
                    val archived = response.body()!!
                        .filter { it.status == "COMPLETED" || it.status == "ABANDONED" }

                    if (archived.isEmpty()) {
                        Toast.makeText(this@ArchiveActivity, "Архив пуст", Toast.LENGTH_SHORT).show()
                    }

                    recyclerView.adapter = ArchiveAdapter(archived) { progress ->
                        val intent = Intent(this@ArchiveActivity, StatsActivity::class.java)
                        intent.putExtra("progressId", progress.id)
                        startActivity(intent)
                    }
                } else {
                    Toast.makeText(this@ArchiveActivity, "Ошибка загрузки", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ArchiveActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
            }
        }
    }
}