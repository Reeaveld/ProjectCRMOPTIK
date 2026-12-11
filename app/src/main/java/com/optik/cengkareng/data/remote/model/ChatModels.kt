package com.optik.cengkareng.data.remote.model

import com.google.gson.annotations.SerializedName

data class ConversationsListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<ConversationResponse>
)

data class ConversationResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("customer_id") val customerId: Int? = null,
    @SerializedName("phone_number") val phoneNumber: String,
    @SerializedName("customer_name") val customerName: String,
    @SerializedName("unread_count") val unreadCount: Int = 0,
    @SerializedName("last_message") val lastMessage: String? = null,
    @SerializedName("last_message_at") val lastMessageAt: String? = null,
    @SerializedName("status") val status: String = "active"
)

data class MessagesDetailResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("conversation") val conversation: ConversationResponse? = null,
    @SerializedName("data") val data: List<MessageResponse> = emptyList()
)

data class MessageResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("conversation_id") val conversationId: Int,
    @SerializedName("wamid") val wamid: String? = null,
    @SerializedName("direction") val direction: String, // inbound, outbound
    @SerializedName("sender_name") val senderName: String? = null,
    @SerializedName("message_body") val messageBody: String,
    @SerializedName("status") val status: String = "received",
    @SerializedName("created_at") val createdAt: String? = null
)

data class SendChatRequest(
    @SerializedName("message") val message: String
)

data class SendChatResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: MessageResponse? = null
)
