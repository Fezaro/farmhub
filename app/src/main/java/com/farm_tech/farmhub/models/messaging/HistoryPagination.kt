package com.farm_tech.farmhub.models.messaging

data class HistoryPagination(
    val page: Int? = null,
    val totalPages: Int? = null,
    val hasNextPage: Boolean? = null
)

data class HistoryPage<T>(val items: List<T>, val pagination: HistoryPagination? = null)
