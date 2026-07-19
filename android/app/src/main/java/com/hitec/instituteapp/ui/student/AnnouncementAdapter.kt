package com.hitec.instituteapp.ui.student

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hitec.instituteapp.data.model.Announcement
import com.hitec.instituteapp.databinding.ItemAnnouncementBinding

class AnnouncementAdapter(
    private var items: List<Announcement> = emptyList()
) : RecyclerView.Adapter<AnnouncementAdapter.ViewHolder>() {

    fun submitList(newItems: List<Announcement>) {
        items = newItems
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemAnnouncementBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAnnouncementBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvTitle.text = item.title
        holder.binding.tvBody.text = item.body
        holder.binding.tvMeta.text = "Posted by ${item.postedByName} · ${item.createdAt}"
    }

    override fun getItemCount() = items.size
}
