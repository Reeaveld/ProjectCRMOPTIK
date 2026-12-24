package com.optik.cengkareng.ui.chat

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.optik.cengkareng.core.utils.AvatarHelper
import com.optik.cengkareng.core.utils.Resource
import com.optik.cengkareng.databinding.FragmentChatDetailBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ChatDetailFragment : Fragment() {

    private var _binding: FragmentChatDetailBinding? = null
    private val binding get() = _binding!!

    private val args: ChatDetailFragmentArgs by navArgs()
    private val viewModel: ChatViewModel by viewModels()
    private lateinit var messageAdapter: MessageAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val conversationId = args.conversationId
        val customerName = args.customerName
        val phoneNumber = args.phoneNumber

        binding.chatName.text = customerName
        binding.chatPhone.text = phoneNumber
        val palette = AvatarHelper.getPalette(customerName)
        binding.chatAvatar.apply {
            text = AvatarHelper.getInitials(customerName)
            backgroundTintList = ColorStateList.valueOf(palette.bgColor)
            setTextColor(palette.fgColor)
        }
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        setupRecyclerView()
        observeData()

        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text?.toString().orEmpty().trim()
            if (text.isNotEmpty()) {
                binding.btnSend.isEnabled = false
                binding.etMessage.isEnabled = false
                viewModel.sendMessage(conversationId, text)
            }
        }

        viewModel.loadMessages(conversationId)

        // Polling Latar Belakang Real-Time (Auto-Refresh setiap 2.5 detik saat layar chat aktif)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (isActive) {
                    kotlinx.coroutines.delay(2500)
                    viewModel.loadMessages(conversationId, isSilent = true)
                }
            }
        }
    }

    private fun setupRecyclerView() {
        messageAdapter = MessageAdapter()
        binding.rvMessages.apply {
            adapter = messageAdapter
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.messagesState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                        }
                        is Resource.Success -> {
                            binding.progressBar.visibility = View.GONE
                            messageAdapter.submitList(resource.data.data) {
                                if (resource.data.data.isNotEmpty()) {
                                    binding.rvMessages.scrollToPosition(resource.data.data.size - 1)
                                }
                            }
                        }
                        is Resource.Error -> {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.sendChatEvent.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.btnSend.isEnabled = false
                        }
                        is Resource.Success -> {
                            binding.etMessage.text?.clear()
                            binding.etMessage.isEnabled = true
                            binding.btnSend.isEnabled = true
                        }
                        is Resource.Error -> {
                            binding.etMessage.isEnabled = true
                            binding.btnSend.isEnabled = true
                            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
