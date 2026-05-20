package com.namma.homestay.ui.host

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.namma.homestay.data.models.TouristSpot
import com.namma.homestay.databinding.ItemGuideHostBinding

class GuideAdapter(
    private var spots: List<TouristSpot>
) : RecyclerView.Adapter<GuideAdapter.GuideViewHolder>() {

    inner class GuideViewHolder(val binding: ItemGuideHostBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuideViewHolder {
        val binding = ItemGuideHostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GuideViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GuideViewHolder, position: Int) {
        val spot = spots[position]
        holder.binding.tvSpotTitle.text = spot.title
        holder.binding.tvSpotDescription.text = spot.description
    }

    override fun getItemCount(): Int = spots.size

    fun updateList(newSpots: List<TouristSpot>) {
        spots = newSpots
        notifyDataSetChanged()
    }
}
