package com.example.habittracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.network.ProgressDto

class ProgressAdapter(
    private val progresses: List<ProgressDto>,
    private val onItemClick: (ProgressDto) -> Unit
) : RecyclerView.Adapter<ProgressAdapter.ProgressViewHolder>() {

    class ProgressViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvHabitName)
        val tvDesc: TextView = view.findViewById(R.id.tvHabitDesc)
        val tvInfo: TextView = view.findViewById(R.id.tvHabitInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProgressViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return ProgressViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProgressViewHolder, position: Int) {
        val progress = progresses[position]
        holder.tvName.text = progress.habitName
        holder.tvDesc.text = "Статус: ${translateStatus(progress.status)}"
        holder.tvInfo.text = "Серия: ${progress.currentCountStreak} | Пропуски: ${progress.missedCount}"
        
        holder.itemView.setOnClickListener { onItemClick(progress) }
    }

    override fun getItemCount() = progresses.size

    private fun translateStatus(status: String): String = when (status) {
        "ACTIVE" -> "В процессе"
        "COMPLETED" -> "Освоена"
        "ABANDONED" -> "Брошена"
        else -> status
    }
}