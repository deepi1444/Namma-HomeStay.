package com.namma.homestay.ui.host

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.namma.homestay.data.models.Inquiry
import com.namma.homestay.databinding.ItemInquiryHostBinding

class InquiryAdapter(
    private var inquiries: List<Inquiry>,
    private val onCallClicked: (Inquiry) -> Unit
) : RecyclerView.Adapter<InquiryAdapter.InquiryViewHolder>() {

    inner class InquiryViewHolder(val binding: ItemInquiryHostBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InquiryViewHolder {
        val binding = ItemInquiryHostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return InquiryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InquiryViewHolder, position: Int) {
        val inquiry = inquiries[position]
        holder.binding.tvTravelerName.text = inquiry.travelerName
        holder.binding.tvTravelerPhone.text = inquiry.travelerPhone
        holder.binding.tvCheckInDate.text = "Check-In: ${inquiry.checkInDate}"
        holder.binding.tvGuestCount.text = "${inquiry.guestCount} Guest" + if (inquiry.guestCount > 1) "s" else ""
        holder.binding.tvInquiryMessage.text = inquiry.message
        
        holder.binding.tvInquiryStatus.text = "Status: ${inquiry.status}"
        if (inquiry.status == "PENDING") {
            holder.binding.tvInquiryStatus.setTextColor(android.graphics.Color.parseColor("#F57C00")) // Orange
        } else {
            holder.binding.tvInquiryStatus.setTextColor(android.graphics.Color.parseColor("#388E3C")) // Green
        }

        // Call Button
        holder.binding.btnCallTraveler.setOnClickListener {
            onCallClicked(inquiry)
        }
    }

    override fun getItemCount(): Int = inquiries.size

    fun updateList(newInquiries: List<Inquiry>) {
        inquiries = newInquiries
        notifyDataSetChanged()
    }
}
