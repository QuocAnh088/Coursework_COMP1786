package com.example.mhikeapp

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HikeAdapter(
    private var hikeList: ArrayList<Hike>,
    private val onItemClick: (Hike) -> Unit,
    private val onEditClick: (Hike) -> Unit,
    private val onDeleteClick: (Hike) -> Unit
) : RecyclerView.Adapter<HikeAdapter.HikeViewHolder>() {

    class HikeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvHikeName)
        val tvLocation: TextView = itemView.findViewById(R.id.tvHikeLocation)
        val tvDate: TextView = itemView.findViewById(R.id.tvHikeDate)
        val tvLength: TextView = itemView.findViewById(R.id.tvHikeLength)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HikeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_hike, parent, false)
        return HikeViewHolder(view)
    }

    override fun onBindViewHolder(holder: HikeViewHolder, position: Int) {
        val hike = hikeList[position]
        holder.tvName.text = hike.name
        holder.tvLocation.text = "📍 Location: ${hike.location}"
        holder.tvDate.text = "Date: ${hike.date}"
        holder.tvLength.text = "${hike.length} km"

        holder.tvLocation.setOnClickListener {
            if (hike.location.isNotEmpty()) {
                val context = holder.itemView.context
                val gmmIntentUri = Uri.parse("geo:0,0?q=${Uri.encode(hike.location)}")
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                mapIntent.setPackage("com.google.android.apps.maps")

                try {
                    context.startActivity(mapIntent)
                } catch (e: Exception) {

                    val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(hike.location)}")
                    context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                }
            }
        }

        holder.itemView.setOnClickListener { onItemClick(hike) }
        holder.btnEdit.setOnClickListener { onEditClick(hike) }
        holder.btnDelete.setOnClickListener { onDeleteClick(hike) }
    }

    override fun getItemCount(): Int = hikeList.size

    fun updateData(newList: ArrayList<Hike>) {
        hikeList = newList
        notifyDataSetChanged()
    }
}