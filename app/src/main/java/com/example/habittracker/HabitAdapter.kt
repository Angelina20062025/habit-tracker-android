package com.example.habittracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.network.HabitDto

class HabitAdapter(
    private val habits: List<HabitDto>,
    private val startedHabitIds: Set<Long>,
    private val onStartClick: (HabitDto) -> Unit,
    private val onDetailsClick: (HabitDto) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    class HabitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvHabitName)
        val tvDesc: TextView = view.findViewById(R.id.tvHabitDesc)
        val tvInfo: TextView = view.findViewById(R.id.tvHabitInfo)
        val btnAction: Button = view.findViewById(R.id.btnHabitAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.tvName.text = habit.name
        holder.tvDesc.text = habit.description ?: "Без описания"

        val freq = if (habit.frequency == "DAILY") "Ежедневно" else "Еженедельно"
        holder.tvInfo.text = "Цель: ${habit.targetCount} раз(а). $freq"

        val isStarted = startedHabitIds.contains(habit.id)

        if (isStarted) {
            holder.btnAction.text = "Подробнее"
            holder.btnAction.setOnClickListener { onDetailsClick(habit) }
        } else {
            holder.btnAction.text = "Начать осваивать"
            holder.btnAction.setOnClickListener { onStartClick(habit) }
        }
    }

    override fun getItemCount() = habits.size
}