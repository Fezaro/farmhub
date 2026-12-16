package com.farm_tech.farmhub.repository

import com.farm_tech.farmhub.models.messaging.HistoryPage
import com.farm_tech.farmhub.network.ApiException
import com.farm_tech.farmhub.network.NetworkResult

/** Collect a complete snapshot before replacing cached history. Never publish a partial page set. */
internal suspend fun <T> collectHistoryPages(
    keyOf: (T) -> String?,
    fetch: suspend (page: Int, size: Int) -> NetworkResult<HistoryPage<T>>
): NetworkResult<List<T>> {
    val items = mutableListOf<T>()
    val seen = mutableSetOf<String>()
    var page = 1
    while (true) {
        when (val response = fetch(page, 100)) {
            is NetworkResult.Success -> {
                val payload = response.data
                val pagination = payload.pagination
                if (pagination?.page != null && pagination.page != page) {
                    return NetworkResult.Error(ApiException.Server("History pagination returned the wrong page"))
                }
                val before = items.size
                payload.items.forEach { item ->
                    val key = keyOf(item)?.takeIf { it.isNotBlank() }
                    if (key == null || seen.add(key)) items.add(item)
                }
                val hasNext = pagination?.hasNextPage ?: (pagination?.totalPages?.let { page < it } ?: false)
                if (!hasNext) return NetworkResult.Success(items)
                if (items.size == before) {
                    return NetworkResult.Error(ApiException.Server("History pagination made no progress"))
                }
                page++
            }
            is NetworkResult.Error -> return response
            NetworkResult.Empty -> return if (page == 1) NetworkResult.Empty else
                NetworkResult.Error(ApiException.Server("A history page was missing"))
            NetworkResult.Loading -> return NetworkResult.Error(ApiException.Server("History page did not finish loading"))
        }
    }
}
