package com.optik.cengkareng.data.repository

import com.optik.cengkareng.core.network.ApiErrorParser
import com.optik.cengkareng.core.utils.Resource
import com.optik.cengkareng.data.remote.api.ApiService
import com.optik.cengkareng.data.remote.model.ConversationResponse
import com.optik.cengkareng.data.remote.model.MessageResponse
import com.optik.cengkareng.data.remote.model.MessagesDetailResponse
import com.optik.cengkareng.data.remote.model.SendChatRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val apiService: ApiService
) {
    fun getConversations(): Flow<Resource<List<ConversationResponse>>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.getWhatsAppConversations()
            if (response.isSuccessful && response.body() != null) {
                val data = response.body()?.data ?: emptyList()
                emit(Resource.Success(data))
            } else {
                emit(Resource.Error(ApiErrorParser.parse(response.errorBody()?.string(), "Gagal memuat percakapan Live Chat")))
            }
        } catch (e: IOException) {
            emit(Resource.Error("Terjadi kesalahan koneksi: ${e.localizedMessage}"))
        } catch (e: Exception) {
            emit(Resource.Error("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    fun getMessages(conversationId: Int): Flow<Resource<MessagesDetailResponse>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.getWhatsAppMessages(conversationId)
            if (response.isSuccessful && response.body() != null) {
                emit(Resource.Success(response.body()!!))
            } else {
                emit(Resource.Error(ApiErrorParser.parse(response.errorBody()?.string(), "Gagal memuat pesan percakapan")))
            }
        } catch (e: IOException) {
            emit(Resource.Error("Terjadi kesalahan koneksi: ${e.localizedMessage}"))
        } catch (e: Exception) {
            emit(Resource.Error("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }

    fun sendMessage(conversationId: Int, message: String): Flow<Resource<MessageResponse>> = flow {
        emit(Resource.Loading)
        try {
            val response = apiService.sendWhatsAppChatMessage(conversationId, SendChatRequest(message))
            if (response.isSuccessful && response.body()?.data != null) {
                emit(Resource.Success(response.body()!!.data!!))
            } else {
                emit(Resource.Error(ApiErrorParser.parse(response.errorBody()?.string(), "Gagal mengirim balasan chat")))
            }
        } catch (e: IOException) {
            emit(Resource.Error("Terjadi kesalahan koneksi: ${e.localizedMessage}"))
        } catch (e: Exception) {
            emit(Resource.Error("Terjadi kesalahan: ${e.localizedMessage}"))
        }
    }
}
