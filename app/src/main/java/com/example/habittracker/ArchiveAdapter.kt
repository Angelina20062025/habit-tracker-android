package com.example.habittracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.network.ProgressDto

class ArchiveAdapter(
    private val progresses: List<ProgressDto>,
    private val onStatsClick: (ProgressDto) -> Unit
) : RecyclerView.Adapter<ArchiveAdapter.ArchiveViewHolder>() {

    class ArchiveViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvHabitName)
        val tvDesc: TextView = view.findViewById(R.id.tvHabitDesc)
        val tvInfo: TextView = view.findViewById(R.id.tvHabitInfo)
        val btnAction: Button = view.findViewById(R.id.btnHabitAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArchiveViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return ArchiveViewHolder(view)
    }

    override fun onBindViewHolder(holder: ArchiveViewHolder, position: Int) {
        val progress = progresses[position]
        holder.tvName.text = progress.habitName

        val statusRu = when (progress.status) {
            "COMPLETED" -> "Освоена"
            "ABANDONED" -> "Брошена"
            else -> progress.status
        }

        holder.tvDesc.text = "Статус: $statusRu"
        holder.tvInfo.text = "Серия раз: ${progress.currentCountStreak} | " +
                "Серия периодов: ${progress.currentPeriodStreak} | " +
                "Пропуски: ${progress.missedCount} | " +
                "Макс. серия: ${progress.maxPeriodStreak}"

        holder.btnAction.text = "Статистика"
        holder.btnAction.setOnClickListener { onStatsClick(progress) }
    }

    override fun getItemCount() = progresses.size
}