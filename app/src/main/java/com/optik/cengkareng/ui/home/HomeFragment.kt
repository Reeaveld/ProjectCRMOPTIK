package com.optik.cengkareng.ui.home

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.optik.cengkareng.R
import com.optik.cengkareng.data.local.entity.CustomerEntity
import com.optik.cengkareng.databinding.FragmentHomeBinding
import com.optik.cengkareng.features.customer.presentation.CustomerViewModel
import com.optik.cengkareng.features.import_bpjs.presentation.BpjsImportActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CustomerViewModel by viewModels()
    private lateinit var customerAdapter: CustomerAdapter
    private var fullCustomerList: List<CustomerEntity> = emptyList()

    private val pdfPickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            handlePdfSelected(uri)
        }
    }

    private val importBpjsLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.syncCustomers()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearchAndFilter()
        setupObserver()

        viewModel.syncCustomers()

        binding.btnAddCustomer.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_input)
        }

        binding.btnImportBpjs.setOnClickListener {
            pdfPickerLauncher.launch("application/pdf")
        }
    }

    private fun setupSearchAndFilter() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, _ ->
            applyFilters()
        }
    }

    private fun applyFilters() {
        val query = binding.etSearch.text?.toString().orEmpty().trim().lowercase()
        val filterNoPhone = binding.chipNoPhone.isChecked

        val filtered = fullCustomerList.filter { customer ->
            val matchesQuery = query.isEmpty() ||
                    customer.nama.lowercase().contains(query) ||
                    (customer.noHp?.lowercase()?.contains(query) == true)

            val matchesPhoneFilter = if (filterNoPhone) {
                customer.noHp.isNullOrBlank() || customer.noHp.startsWith("BPJS-") || !customer.isProfileComplete()
            } else {
                true
            }

            matchesQuery && matchesPhoneFilter
        }

        customerAdapter.submitList(filtered)
        binding.tvCustomerCount.text = "${filtered.size} Pelanggan Terdaftar"
        binding.tvEmpty.text = when {
            query.isNotEmpty() -> "Tidak ada pelanggan yang cocok dengan pencarian."
            filterNoPhone -> "Tidak ada nomor yang perlu dilengkapi."
            else -> "Belum ada pelanggan. Ketuk + Tambah untuk mendaftarkan pelanggan."
        }
        binding.tvEmpty.isVisible = filtered.isEmpty()
        binding.rvCustomers.isVisible = filtered.isNotEmpty()
    }

    private fun handlePdfSelected(uri: Uri) {
        try {
            val cacheFile = File(requireContext().cacheDir, "bpjs_claim_${System.currentTimeMillis()}.pdf")
            requireContext().contentResolver.openInputStream(uri)?.use { input ->
                cacheFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            val intent = Intent(requireContext(), BpjsImportActivity::class.java).apply {
                putExtra(BpjsImportActivity.EXTRA_PDF_PATH, cacheFile.absolutePath)
            }
            importBpjsLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Gagal membaca file PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupRecyclerView() {
        customerAdapter = CustomerAdapter { customer ->
            if (!customer.isProfileComplete()) {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Profil Belum Lengkap")
                    .setMessage("Nomor HP pelanggan '${customer.nama}' belum terisi/valid. " +
                            "Lengkapi nomor HP agar jadwal follow-up otomatis WhatsApp dapat diaktifkan.")
                    .setPositiveButton("Lengkapi Data") { _, _ ->
                        val action = HomeFragmentDirections.actionHomeToInput(customerId = customer.id)
                        findNavController().navigate(action)
                    }
                    .setNegativeButton("Lihat Detail") { _, _ ->
                        val action = HomeFragmentDirections.actionHomeFragmentToCustomerDetailFragment(customer.id)
                        findNavController().navigate(action)
                    }
                    .show()
            } else {
                val action = HomeFragmentDirections.actionHomeFragmentToCustomerDetailFragment(customer.id)
                findNavController().navigate(action)
            }
        }

        binding.rvCustomers.apply {
            adapter = customerAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupObserver() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.customers.collectLatest { daftarPelanggan ->
                fullCustomerList = daftarPelanggan
                applyFilters()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
