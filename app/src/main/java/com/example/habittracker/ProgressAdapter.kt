package com.example.habittracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.network.ProgressDto

class ProgressAdapter(
    private val progresses: List<ProgressDto>,
    private val onDetailsClick: (ProgressDto) -> Unit
) : RecyclerView.Adapter<ProgressAdapter.ProgressViewHolder>() {

    class ProgressViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvHabitName)
        val tvDesc: TextView = view.findViewById(R.id.tvHabitDesc)
        val tvInfo: TextView = view.findViewById(R.id.tvHabitInfo)
        val btnAction: Button = view.findViewById(R.id.btnHabitAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProgressViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return ProgressViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProgressViewHolder, position: Int) {
        val progress = progresses[position]
        holder.tvName.text = progress.habitName

        val statusRu = when (progress.status) {
            "ACTIVE" -> "В процессе"
            "COMPLETED" -> "Освоена"
            "ABANDONED" -> "Брошена"
            else -> progress.status
        }

        val periodLabel = if (progress.frequency == "WEEKLY") "За неделю" else "Сегодня"

        holder.tvDesc.text = "Статус: $statusRu"
        holder.tvInfo.text = "$periodLabel: ${progress.currentPeriodCount}/${progress.targetCount} | " +
                "Серия раз: ${progress.currentCountStreak} | Серия периодов: ${progress.currentPeriodStreak} | Пропуски: ${progress.missedCount}"

        holder.btnAction.text = "Подробнее"
        holder.btnAction.setOnClickListener { onDetailsClick(progress) }
    }

    override fun getItemCount() = progresses.size
}