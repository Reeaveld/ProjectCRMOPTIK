package com.optik.cengkareng.ui.chat

import app.cash.turbine.test
import com.optik.cengkareng.core.utils.Resource
import com.optik.cengkareng.data.remote.model.ConversationResponse
import com.optik.cengkareng.data.remote.model.MessageResponse
import com.optik.cengkareng.data.remote.model.MessagesDetailResponse
import com.optik.cengkareng.data.repository.ChatRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: ChatRepository
    private lateinit var viewModel: ChatViewModel

    private val sampleConversation = ConversationResponse(
        id = 1,
        customerId = 10,
        phoneNumber = "6281234567890",
        customerName = "Budi Santoso",
        unreadCount = 1,
        lastMessage = "Halo Optik",
        lastMessageAt = "2026-12-10T14:30:00Z"
    )

    private val sampleMessage = MessageResponse(
        id = 100,
        conversationId = 1,
        wamid = "wamid.123",
        direction = "inbound",
        senderName = "Budi Santoso",
        messageBody = "Halo Optik",
        status = "received",
        createdAt = "2026-12-10T14:30:00Z"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadConversations memancar Loading lalu Success dari repository`() = runTest {
        whenever(repository.getConversations()).thenReturn(
            flowOf(Resource.Success(listOf(sampleConversation)))
        )
        viewModel = ChatViewModel(repository)

        viewModel.conversationsState.test {
            assertTrue(awaitItem() is Resource.Loading)
            viewModel.loadConversations()
            testDispatcher.scheduler.advanceUntilIdle()
            val result = awaitItem()
            assertTrue(result is Resource.Success)
            assertEquals(listOf(sampleConversation), (result as Resource.Success).data)
        }
    }

    @Test
    fun `loadMessages memancar Loading lalu Success dari repository`() = runTest {
        val detailResponse = MessagesDetailResponse(
            success = true,
            conversation = sampleConversation,
            data = listOf(sampleMessage)
        )
        whenever(repository.getMessages(1)).thenReturn(
            flowOf(Resource.Success(detailResponse))
        )
        viewModel = ChatViewModel(repository)

        viewModel.messagesState.test {
            assertTrue(awaitItem() is Resource.Loading)
            viewModel.loadMessages(1)
            testDispatcher.scheduler.advanceUntilIdle()
            val result = awaitItem()
            assertTrue(result is Resource.Success)
            assertEquals(listOf(sampleMessage), (result as Resource.Success).data.data)
        }
    }
}
