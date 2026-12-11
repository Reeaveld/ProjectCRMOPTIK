package com.optik.cengkareng.ui.chat

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.optik.cengkareng.data.remote.model.ConversationResponse
import com.optik.cengkareng.databinding.ItemConversationBinding
import kotlin.math.abs

class ConversationAdapter(
    private val onConversationClick: (ConversationResponse) -> Unit
) : ListAdapter<ConversationResponse, ConversationAdapter.ConversationViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversationViewHolder {
        val binding = ItemConversationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ConversationViewHolder(binding, onConversationClick)
    }

    override fun onBindViewHolder(holder: ConversationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ConversationViewHolder(
        private val binding: ItemConversationBinding,
        private val onConversationClick: (ConversationResponse) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(conversation: ConversationResponse) {
            binding.tvName.text = conversation.customerName
            binding.tvLastMessage.text = conversation.lastMessage ?: "Belum ada pesan"
            binding.tvTime.text = conversation.lastMessageAt?.take(16)?.replace("T", " ") ?: ""

            val initial = conversation.customerName.firstOrNull()?.toString()?.uppercase() ?: "P"
            binding.tvAvatar.text = initial
            binding.tvAvatar.backgroundTintList = ColorStateList.valueOf(generateColorFromName(conversation.customerName))

            if (conversation.unreadCount > 0) {
                binding.tvUnreadBadge.text = conversation.unreadCount.toString()
                binding.tvUnreadBadge.visibility = View.VISIBLE
            } else {
                binding.tvUnreadBadge.visibility = View.GONE
            }

            binding.root.setOnClickListener {
                onConversationClick(conversation)
            }
        }

        private fun generateColorFromName(name: String): Int {
            val hash = abs(name.hashCode())
            val colors = listOf("#3B82F6", "#EF4444", "#10B981", "#F59E0B", "#8B5CF6", "#EC4899", "#6366F1")
            return Color.parseColor(colors[hash % colors.size])
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ConversationResponse>() {
        override fun areItemsTheSame(oldItem: ConversationResponse, newItem: ConversationResponse) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ConversationResponse, newItem: ConversationResponse) = oldItem == newItem
    }
}
