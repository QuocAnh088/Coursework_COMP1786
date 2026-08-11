package com.example.mhikeapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ObservationAdapter(
    private var obsList: ArrayList<Observation>,
    private val onDeleteClick: (Observation) -> Unit
) : RecyclerView.Adapter<ObservationAdapter.ObsViewHolder>() {

    class ObsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvObsName)
        val tvTime: TextView = itemView.findViewById(R.id.tvObsTime)
        val tvComments: TextView = itemView.findViewById(R.id.tvObsComments)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteObs)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ObsViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_observation, parent, false)
        return ObsViewHolder(view)
    }

    override fun onBindViewHolder(holder: ObsViewHolder, position: Int) {
        val obs = obsList[position]
        holder.tvName.text = obs.observation
        holder.tvTime.text = obs.time
        holder.tvComments.text = obs.comments ?: "No comments"
        holder.btnDelete.setOnClickListener { onDeleteClick(obs) }
    }

    override fun getItemCount(): Int = obsList.size

    fun updateData(newList: ArrayList<Observation>) {
        obsList = newList
        notifyDataSetChanged()
    }
}