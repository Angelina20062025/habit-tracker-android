package com.example.habittracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.network.HabitDto

class HabitAdapter(
    private val habits: List<HabitDto>,
    private val onItemClick: (HabitDto) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    class HabitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvHabitName)
        val tvDesc: TextView = view.findViewById(R.id.tvHabitDesc)
        val tvInfo: TextView = view.findViewById(R.id.tvHabitInfo)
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

        holder.itemView.setOnClickListener {
            onItemClick(habit)
        }
    }

    override fun getItemCount() = habits.size
}