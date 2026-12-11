package com.example.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * In-memory Paging 3 source for the already filtered and sorted BluBank
 * transactions. Only the visible window (plus prefetch) is handed to Compose,
 * so the list never grows without bound while scrolling a large statement.
 */
class BluTransactionPagingSource(
    private val items: List<EnrichedTransaction>
) : PagingSource<Int, EnrichedTransaction>() {

    override fun getRefreshKey(state: PagingState<Int, EnrichedTransaction>): Int? {
        val anchor = state.anchorPosition ?: return null
        val page = state.closestPageToPosition(anchor) ?: return null
        return page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, EnrichedTransaction> =
        withContext(Dispatchers.Default) {
            val start = params.key ?: 0
            val safeStart = start.coerceIn(0, items.size)
            val end = (safeStart + params.loadSize).coerceAtMost(items.size)

            LoadResult.Page(
                data = if (safeStart < end) items.subList(safeStart, end) else emptyList(),
                prevKey = if (safeStart <= 0) null else (safeStart - params.loadSize).coerceAtLeast(0),
                nextKey = if (end >= items.size) null else end
            )
        }
}
