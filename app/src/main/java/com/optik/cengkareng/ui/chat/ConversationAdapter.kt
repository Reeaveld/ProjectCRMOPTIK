package com.optik.cengkareng.ui.chat

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.optik.cengkareng.core.utils.AvatarHelper
import com.optik.cengkareng.data.remote.model.ConversationResponse
import com.optik.cengkareng.databinding.ItemConversationBinding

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

            // Avatar Logic via AvatarHelper
            val initials = AvatarHelper.getInitials(conversation.customerName)
            val palette = AvatarHelper.getPalette(conversation.customerName)
            binding.tvAvatar.text = initials
            binding.tvAvatar.backgroundTintList = ColorStateList.valueOf(palette.bgColor)
            binding.tvAvatar.setTextColor(palette.fgColor)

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
    }

    class DiffCallback : DiffUtil.ItemCallback<ConversationResponse>() {
        override fun areItemsTheSame(oldItem: ConversationResponse, newItem: ConversationResponse) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ConversationResponse, newItem: ConversationResponse) = oldItem == newItem
    }
}
