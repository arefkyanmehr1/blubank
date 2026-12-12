package com.example.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * In-memory Paging 3 source. The snapshot supplier lets the ViewModel reuse a
 * single source and simply invalidate it when filters change, instead of
 * creating a new Pager (and a new cache) on every keystroke.
 */
class BluTransactionPagingSource(
    private val snapshotProvider: () -> List<EnrichedTransaction>
) : PagingSource<Int, EnrichedTransaction>() {

    override fun getRefreshKey(state: PagingState<Int, EnrichedTransaction>): Int? {
        val anchor = state.anchorPosition ?: return null
        val page = state.closestPageToPosition(anchor) ?: return null
        return page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, EnrichedTransaction> =
        withContext(Dispatchers.Default) {
            val items = snapshotProvider()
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
