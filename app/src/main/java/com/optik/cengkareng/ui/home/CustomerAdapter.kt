package com.optik.cengkareng.ui.home

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.optik.cengkareng.core.utils.AvatarHelper
import com.optik.cengkareng.data.local.entity.CustomerEntity
import com.optik.cengkareng.databinding.ItemCustomerBinding

class CustomerAdapter(
    private val onCustomerClick: (CustomerEntity) -> Unit
) : ListAdapter<CustomerEntity, CustomerAdapter.CustomerViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val binding = ItemCustomerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CustomerViewHolder(binding, onCustomerClick)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    class CustomerViewHolder(
        private val binding: ItemCustomerBinding,
        private val onCustomerClick: (CustomerEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(customer: CustomerEntity) {
            binding.tvNama.text = customer.nama

            // Phone display
            val hasPhone = !customer.noHp.isNullOrBlank() && !customer.noHp.startsWith("BPJS-")
            binding.tvNomorHp.text = if (hasPhone) customer.noHp else "Belum ada No. HP"

            binding.tvJenisLensa.text = if (customer.jenisLensa.isNotEmpty()) customer.jenisLensa else "General"

            // Avatar Logic via AvatarHelper
            val initials = AvatarHelper.getInitials(customer.nama)
            val palette = AvatarHelper.getPalette(customer.nama)
            binding.tvAvatar.text = initials
            binding.tvAvatar.backgroundTintList = ColorStateList.valueOf(palette.bgColor)
            binding.tvAvatar.setTextColor(palette.fgColor)

            // Status sinkronisasi outbox
            when {
                customer.syncError != null -> {
                    binding.tvLastDate.text = "Ditolak: ${customer.syncError.take(20)}"
                    binding.tvLastDate.setTextColor(Color.parseColor("#B42318"))
                }
                customer.remoteId == null -> {
                    binding.tvLastDate.text = "Menunggu sinkron"
                    binding.tvLastDate.setTextColor(Color.parseColor("#804600"))
                }
                else -> {
                    binding.tvLastDate.text = "Baru"
                    binding.tvLastDate.setTextColor(Color.parseColor("#526583"))
                }
            }

            // Profile Completeness Indicator
            val isComplete = customer.isProfileComplete()
            if (!isComplete) {
                binding.tvIncompleteBadge.visibility = View.VISIBLE
                if (customer.noHp.isNullOrBlank() || customer.noHp.startsWith("BPJS-")) {
                    binding.tvIncompleteBadge.text = "Lengkapi nomor HP"
                } else {
                    binding.tvIncompleteBadge.text = "Periksa nomor HP"
                }
            } else {
                binding.tvIncompleteBadge.visibility = View.GONE
            }

            binding.cardCustomer.strokeColor = Color.parseColor("#DCE5F4")
            binding.cardCustomer.setCardBackgroundColor(Color.WHITE)

            binding.root.setOnClickListener {
                onCustomerClick(customer)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<CustomerEntity>() {
        override fun areItemsTheSame(oldItem: CustomerEntity, newItem: CustomerEntity) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: CustomerEntity, newItem: CustomerEntity) = oldItem == newItem
    }
}
