package com.optik.cengkareng.ui.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.optik.cengkareng.data.remote.model.MessageResponse
import com.optik.cengkareng.databinding.ItemChatBubbleIncomingBinding
import com.optik.cengkareng.databinding.ItemChatBubbleOutgoingBinding

class MessageAdapter : ListAdapter<MessageResponse, RecyclerView.ViewHolder>(DiffCallback()) {

    companion object {
        private const val TYPE_INBOUND = 1
        private const val TYPE_OUTBOUND = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (getItem(position).direction == "inbound") TYPE_INBOUND else TYPE_OUTBOUND
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_INBOUND) {
            val binding = ItemChatBubbleIncomingBinding.inflate(inflater, parent, false)
            IncomingViewHolder(binding)
        } else {
            val binding = ItemChatBubbleOutgoingBinding.inflate(inflater, parent, false)
            OutgoingViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = getItem(position)
        if (holder is IncomingViewHolder) {
            holder.bind(message)
        } else if (holder is OutgoingViewHolder) {
            holder.bind(message)
        }
    }

    class IncomingViewHolder(private val binding: ItemChatBubbleIncomingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: MessageResponse) {
            binding.tvSender.text = message.senderName ?: "Pelanggan"
            binding.tvMessage.text = message.messageBody
            binding.tvTime.text = message.createdAt?.take(16)?.replace("T", " ") ?: ""
        }
    }

    class OutgoingViewHolder(private val binding: ItemChatBubbleOutgoingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: MessageResponse) {
            binding.tvSender.text = message.senderName ?: "Kasir Optik"
            binding.tvMessage.text = message.messageBody
            binding.tvTime.text = message.createdAt?.take(16)?.replace("T", " ") ?: ""
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<MessageResponse>() {
        override fun areItemsTheSame(oldItem: MessageResponse, newItem: MessageResponse) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: MessageResponse, newItem: MessageResponse) = oldItem == newItem
    }
}
