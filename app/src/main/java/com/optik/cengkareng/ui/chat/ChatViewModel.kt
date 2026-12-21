package com.optik.cengkareng.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.optik.cengkareng.core.utils.Resource
import com.optik.cengkareng.data.remote.model.ConversationResponse
import com.optik.cengkareng.data.remote.model.MessageResponse
import com.optik.cengkareng.data.remote.model.MessagesDetailResponse
import com.optik.cengkareng.data.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    private val _conversationsState = MutableStateFlow<Resource<List<ConversationResponse>>>(Resource.Loading)
    val conversationsState: StateFlow<Resource<List<ConversationResponse>>> = _conversationsState.asStateFlow()

    fun loadConversations(isSilent: Boolean = false) {
        viewModelScope.launch {
            repository.getConversations().collect { result ->
                if (isSilent && result is Resource.Loading) {
                    // Abaikan state Loading pada polling latar belakang agar UI tidak berkedip
                } else {
                    _conversationsState.value = result
                }
            }
        }
    }

    private val _messagesState = MutableStateFlow<Resource<MessagesDetailResponse>>(Resource.Loading)
    val messagesState: StateFlow<Resource<MessagesDetailResponse>> = _messagesState.asStateFlow()

    fun loadMessages(conversationId: Int, isSilent: Boolean = false) {
        viewModelScope.launch {
            repository.getMessages(conversationId).collect { result ->
                if (isSilent && result is Resource.Loading) {
                    // Abaikan state Loading pada polling latar belakang agar UI tidak berkedip
                } else {
                    _messagesState.value = result
                }
            }
        }
    }

    private val _sendChatEvent = Channel<Resource<MessageResponse>>()
    val sendChatEvent = _sendChatEvent.receiveAsFlow()

    fun sendMessage(conversationId: Int, messageText: String) {
        viewModelScope.launch {
            _sendChatEvent.send(Resource.Loading)
            repository.sendMessage(conversationId, messageText).collect { result ->
                if (result is Resource.Success) {
                    loadMessages(conversationId)
                    loadConversations()
                }
                _sendChatEvent.send(result)
            }
        }
    }
}
