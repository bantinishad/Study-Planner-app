package com.banti.studyplanner

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.banti.studyplanner.data.TaskEntity

class TaskAdapter(
    private val list: List<TaskEntity>,
    private val onChecked: (TaskEntity) -> Unit,
    private val onLongClick: (TaskEntity) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val subject: TextView = view.findViewById(R.id.tvSubject)
        val task: TextView = view.findViewById(R.id.tvTask)
        val checkBox: CheckBox = view.findViewById(R.id.cbDone)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val item = list[position]

        holder.subject.text = item.subject
        holder.task.text = item.task

        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = item.completed

        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            onChecked(item.copy(completed = isChecked))
        }

        // 🔥 LONG PRESS
        holder.itemView.setOnLongClickListener {
            onLongClick(item)
            true
        }
    }


    override fun getItemCount(): Int = list.size
}
