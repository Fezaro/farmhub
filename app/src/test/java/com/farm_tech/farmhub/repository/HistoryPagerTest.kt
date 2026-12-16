package com.farm_tech.farmhub.repository

import com.farm_tech.farmhub.models.messaging.HistoryPage
import com.farm_tech.farmhub.models.messaging.HistoryPagination
import com.farm_tech.farmhub.models.messaging.MessagesResponse
import com.farm_tech.farmhub.network.ApiException
import com.farm_tech.farmhub.network.NetworkResult
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HistoryPagerTest {
    @Test fun all105ConversationsRemainAccessible() = runBlocking {
        val calls = mutableListOf<Pair<Int, Int>>()
        val result = collectHistoryPages<Int>({ it.toString() }) { page, size ->
            calls += page to size
            val records = (1..105).toList().drop((page - 1) * size).take(size)
            NetworkResult.Success(HistoryPage(records, HistoryPagination(page, 2, page < 2)))
        }
        assertEquals((1..105).toList(), (result as NetworkResult.Success).data)
        assertEquals(listOf(1 to 100, 2 to 100), calls)
    }

    @Test fun newestReplyAfterMessage250IsLoaded() = runBlocking {
        val result = collectHistoryPages<Int>({ it.toString() }) { page, size ->
            NetworkResult.Success(HistoryPage((1..251).toList().drop((page - 1) * size).take(size),
                HistoryPagination(page = page, totalPages = 3)))
        }
        assertEquals((1..251).toList(), (result as NetworkResult.Success).data)
    }

    @Test fun overlappingPageBoundariesDoNotDuplicateMessages() = runBlocking {
        val result = collectHistoryPages<Int>({ it.toString() }) { page, _ ->
            NetworkResult.Success(HistoryPage(if (page == 1) listOf(1, 2) else listOf(2, 3),
                HistoryPagination(page, 2, page == 1)))
        }
        assertEquals(listOf(1, 2, 3), (result as NetworkResult.Success).data)
    }

    @Test fun laterPageFailureCannotPublishPartialHistory() = runBlocking {
        val failure = ApiException.ServiceUnavailable("Injected later-page outage")
        val result = collectHistoryPages<Int>({ it.toString() }) { page, _ ->
            if (page == 1) NetworkResult.Success(HistoryPage(listOf(1, 2), HistoryPagination(1, 2, true)))
            else NetworkResult.Error(failure)
        }
        assertSame(failure, (result as NetworkResult.Error).exception)
    }

    @Test fun repeatedPageIsAnErrorInsteadOfAnInfiniteLoop() = runBlocking {
        val result = collectHistoryPages<Int>({ it.toString() }) { _, _ ->
            NetworkResult.Success(HistoryPage(listOf(1), HistoryPagination(1, 2, true)))
        }
        assertTrue(result is NetworkResult.Error)
    }

    @Test fun olderUnpaginatedResponseRemainsCompatible() = runBlocking {
        var calls = 0
        val result = collectHistoryPages<Int>({ it.toString() }) { _, _ ->
            calls++
            NetworkResult.Success(HistoryPage(listOf(1, 2)))
        }
        assertEquals(listOf(1, 2), (result as NetworkResult.Success).data)
        assertEquals(1, calls)
    }

    @Test fun apiPaginationMetadataDeserializes() {
        val response = Gson().fromJson("""{"messages":[],"pagination":{"page":2,"totalPages":3,"hasNextPage":true}}""",
            MessagesResponse::class.java)
        assertEquals(HistoryPagination(2, 3, true), response.pagination)
    }

    @Test(expected = CancellationException::class)
    fun cancellationIsNotConvertedToAnEmptyHistory() = runBlocking {
        collectHistoryPages<Int>({ it.toString() }) { _, _ -> throw CancellationException("Screen closed") }
        Unit
    }
}
