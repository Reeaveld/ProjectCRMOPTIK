package com.optik.cengkareng.ui.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.optik.cengkareng.core.utils.Resource
import com.optik.cengkareng.data.remote.model.ConversationResponse
import com.optik.cengkareng.databinding.FragmentConversationListBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ConversationListFragment : Fragment() {

    private var _binding: FragmentConversationListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ChatViewModel by viewModels()
    private lateinit var conversationAdapter: ConversationAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConversationListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        binding.etSearchChat.doAfterTextChanged { refreshFilter() }
        binding.chipGroupChatFilter.setOnCheckedStateChangeListener { _, _ -> refreshFilter() }
        observeData()

        viewModel.loadConversations()

        // Polling Latar Belakang Real-Time (Auto-Refresh setiap 3.5 detik saat layar Inbox aktif)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (isActive) {
                    kotlinx.coroutines.delay(3500)
                    viewModel.loadConversations(isSilent = true)
                }
            }
        }
    }

    private fun setupRecyclerView() {
        conversationAdapter = ConversationAdapter { conversation ->
            val action = ConversationListFragmentDirections.actionConversationListFragmentToChatDetailFragment(
                conversationId = conversation.id,
                customerName = conversation.customerName,
                phoneNumber = conversation.phoneNumber
            )
            findNavController().navigate(action)
        }

        binding.rvConversations.apply {
            adapter = conversationAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun refreshFilter() {
        val current = viewModel.conversationsState.value
        if (current is Resource.Success) showConversations(current.data)
    }

    private fun showConversations(items: List<ConversationResponse>) {
        val query = binding.etSearchChat.text.toString().trim()
        val unread = binding.chipUnreadChats.isChecked
        val results = items.filter { chat ->
            (!unread || chat.unreadCount > 0) &&
                (query.isEmpty() || chat.customerName.contains(query, ignoreCase = true) ||
                    chat.phoneNumber.contains(query) ||
                    chat.lastMessage?.contains(query, ignoreCase = true) == true)
        }
        conversationAdapter.submitList(results)
        binding.rvConversations.isVisible = results.isNotEmpty()
        binding.tvEmpty.isVisible = results.isEmpty()
        binding.tvEmpty.text = when {
            query.isNotEmpty() -> "Tidak ada percakapan yang cocok."
            unread -> "Semua pesan sudah dibaca."
            else -> "Belum ada percakapan WhatsApp."
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.conversationsState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.rvConversations.visibility = View.GONE
                            binding.tvEmpty.visibility = View.GONE
                        }
                        is Resource.Success -> {
                            binding.progressBar.visibility = View.GONE
                            showConversations(resource.data)
                        }
                        is Resource.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.rvConversations.visibility = View.GONE
                            binding.tvEmpty.visibility = View.VISIBLE
                            binding.tvEmpty.text = resource.message
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadConversations()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
