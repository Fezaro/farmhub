package com.farm_tech.farmhub.models.messaging

data class MessagesResponse(
    val status: String? = null,
    val messages: List<MessageItemResponse>? = null,
    val pagination: HistoryPagination? = null
)


