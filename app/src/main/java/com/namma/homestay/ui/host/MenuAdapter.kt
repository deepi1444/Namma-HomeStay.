package com.namma.homestay.ui.host

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.namma.homestay.data.models.MenuItem
import com.namma.homestay.databinding.ItemMenuHostBinding

class MenuAdapter(
    private var items: List<MenuItem>,
    private val onAvailabilityChanged: (MenuItem, Boolean) -> Unit,
    private val onDeleteClicked: (MenuItem) -> Unit
) : RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    inner class MenuViewHolder(val binding: ItemMenuHostBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemMenuHostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvDishName.text = item.name
        holder.binding.tvDishType.text = if (item.isVeg) "Vegetarian" else "Non-Vegetarian"
        
        // Disable listener before changing checked state to avoid infinite triggers
        holder.binding.switchDishAvailable.setOnCheckedChangeListener(null)
        holder.binding.switchDishAvailable.isChecked = item.isAvailable
        
        // Update Veg indicator color
        val shape = holder.binding.viewFoodTypeIndicator.background as? GradientDrawable ?: GradientDrawable().apply {
            shape = GradientDrawable.OVAL
        }
        if (item.isVeg) {
            shape.setColor(Color.parseColor("#388E3C")) // Forest Green
            holder.binding.tvDishType.setTextColor(Color.parseColor("#388E3C"))
        } else {
            shape.setColor(Color.parseColor("#D84315")) // Terracotta Orange
            holder.binding.tvDishType.setTextColor(Color.parseColor("#D84315"))
        }
        holder.binding.viewFoodTypeIndicator.background = shape

        // Availability Switch Listener
        holder.binding.switchDishAvailable.setOnCheckedChangeListener { _, isChecked ->
            onAvailabilityChanged(item, isChecked)
        }

        // Delete Button Listener
        holder.binding.ivDeleteDish.setOnClickListener {
            onDeleteClicked(item)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<MenuItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
