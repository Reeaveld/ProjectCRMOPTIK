package com.optik.cengkareng.ui.detail

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.tabs.TabLayoutMediator
import com.optik.cengkareng.core.utils.AvatarHelper
import com.optik.cengkareng.data.local.entity.CustomerEntity
import com.optik.cengkareng.databinding.FragmentCustomerDetailBinding
import com.optik.cengkareng.features.customer.presentation.CustomerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CustomerDetailFragment : Fragment() {

    private var _binding: FragmentCustomerDetailBinding? = null
    private val binding get() = _binding!!

    // Mengambil ID lokal yang dikirim dari Home
    private val args: CustomerDetailFragmentArgs by navArgs()
    private val viewModel: CustomerViewModel by activityViewModels()

    private var currentCustomer: CustomerEntity? = null
    private var lastRequestedRemoteId: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomerDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val customerId = args.customerId

        // Setup Toolbar Back Button
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.fabAddTransaction.setOnClickListener {
            val remoteId = currentCustomer?.remoteId
            if (remoteId == null) {
                Toast.makeText(
                    requireContext(),
                    "Data pelanggan belum tersinkron ke server. Mohon tunggu proses sinkronisasi.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                val action = CustomerDetailFragmentDirections
                    .actionCustomerDetailFragmentToInputTransactionFragment(customerId)
                findNavController().navigate(action)
            }
        }

        // Setup Tombol Ubah nomor WhatsApp
        binding.btnEditHp.setOnClickListener {
            showEditHpDialog()
        }

        // Setup Tombol Telepon (Membuka Dialer HP Native)
        binding.btnCall.setOnClickListener {
            val phone = currentCustomer?.noHp
            if (!phone.isNullOrBlank()) {
                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse("tel:$phone"))
                startActivity(intent)
            } else {
                Toast.makeText(requireContext(), "Nomor telepon belum tersedia", Toast.LENGTH_SHORT).show()
            }
        }

        // Setup Tombol WhatsApp (Membuka Chat Pribadi 1-on-1 dengan Pelanggan)
        binding.btnWhatsApp.setOnClickListener {
            val phone = currentCustomer?.noHp
            if (!phone.isNullOrBlank()) {
                val cleaned = phone.replace(Regex("[^0-9+]"), "").let {
                    if (it.startsWith("0")) "62" + it.substring(1) else it.replace("+", "")
                }
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://wa.me/$cleaned"))
                startActivity(intent)
            } else {
                Toast.makeText(requireContext(), "Nomor WhatsApp belum tersedia", Toast.LENGTH_SHORT).show()
            }
        }

        // Tap banner sync untuk memicu sinkronisasi manual
        binding.tvSyncBanner.setOnClickListener {
            Toast.makeText(requireContext(), "Menyinkronkan data ke server...", Toast.LENGTH_SHORT).show()
            viewModel.syncCustomers()
        }

        // Observasi Event Update Nomor HP / Profil
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.updateCustomerEvent.collect { resource ->
                    when (resource) {
                        is com.optik.cengkareng.core.utils.Resource.Loading -> {}
                        is com.optik.cengkareng.core.utils.Resource.Success -> {
                            Toast.makeText(requireContext(), resource.data, Toast.LENGTH_SHORT).show()
                            viewModel.syncCustomers()
                        }
                        is com.optik.cengkareng.core.utils.Resource.Error -> {
                            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }

        // Observasi Data Pelanggan secara Lifecycle-aware
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.getCustomerDetail(customerId).collect { customer ->
                    if (customer != null) {
                        currentCustomer = customer

                        // 1. Update Header
                        binding.tvNamaDetail.text = customer.nama
                        binding.tvHpDetail.text = if (!customer.noHp.isNullOrBlank()) customer.noHp else "Belum ada nomor telepon"
                        val palette = AvatarHelper.getPalette(customer.nama)
                        binding.tvAvatarDetail.apply {
                            text = AvatarHelper.getInitials(customer.nama)
                            backgroundTintList = ColorStateList.valueOf(palette.bgColor)
                            setTextColor(palette.fgColor)
                        }

                        // 2. Evaluasi status remoteId (Mencegah pengiriman ID lokal ke server)
                        val remoteId = customer.remoteId
                        if (remoteId != null) {
                            binding.tvSyncBanner.isVisible = false
                            binding.fabAddTransaction.isEnabled = true
                            binding.fabAddTransaction.alpha = 1.0f

                            // Panggil API transaksi hanya jika remoteId valid dan belum pernah dimuat
                            if (lastRequestedRemoteId != remoteId) {
                                lastRequestedRemoteId = remoteId
                                viewModel.loadCustomerTransactions(remoteId)
                            }
                        } else {
                            binding.tvSyncBanner.isVisible = true
                            binding.tvSyncBanner.text = "Belum tersinkron. Ketuk untuk menyinkronkan data."
                            binding.fabAddTransaction.isEnabled = false
                            binding.fabAddTransaction.alpha = 0.5f

                            // Set state transaksi lokal agar info belum sinkron tampil di tab riwayat
                            viewModel.loadCustomerTransactions(null)
                        }

                        // 3. Setup ViewPager (Bagian Bawah/Tab)
                        if (binding.viewPager.adapter == null) {
                            val adapter = CustomerPagerAdapter(this@CustomerDetailFragment, customer)
                            binding.viewPager.adapter = adapter

                            TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
                                tab.text = when (position) {
                                    0 -> "Informasi"
                                    1 -> "Riwayat"
                                    else -> ""
                                }
                            }.attach()
                        }

                        // 4. Kirim data terbaru ke Fragment anak (Info)
                        val pagerAdapter = binding.viewPager.adapter as? CustomerPagerAdapter
                        pagerAdapter?.infoFragment?.updateUI(customer)
                    }
                }
            }
        }
    }

    private fun showEditHpDialog() {
        val customer = currentCustomer ?: return
        val currentPhone = customer.noHp ?: ""

        val inputEditText = com.google.android.material.textfield.TextInputEditText(requireContext()).apply {
            setText(currentPhone)
            hint = "08xxxxxxxxxx"
            inputType = android.text.InputType.TYPE_CLASS_PHONE
        }

        val textInputLayout = com.google.android.material.textfield.TextInputLayout(requireContext()).apply {
            setPadding(48, 24, 48, 0)
            addView(inputEditText)
        }

        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle("Ubah nomor WhatsApp")
            .setMessage("Masukkan nomor HP WhatsApp terbaru untuk pelanggan '${customer.nama}':")
            .setView(textInputLayout)
            .setPositiveButton("Simpan") { _, _ ->
                val newHp = inputEditText.text.toString().trim()
                viewModel.updateCustomerPhone(customer.id, newHp)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        val remoteId = currentCustomer?.remoteId
        if (remoteId != null) {
            lastRequestedRemoteId = remoteId
            viewModel.loadCustomerTransactions(remoteId)
            viewModel.syncCustomers()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
