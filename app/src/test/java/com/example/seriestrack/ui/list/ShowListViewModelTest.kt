package com.example.seriestrack.ui.list

import com.example.seriestrack.data.model.ShowDetailsResponse
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.data.remote.EpisodateApi
import com.example.seriestrack.data.repository.ShowRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShowListViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var api: FakeApi
    @Before fun setup() { Dispatchers.setMain(dispatcher); api = FakeApi() }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun paginationStopsAtLastPageAndDeduplicates() = runTest(dispatcher) {
        val vm = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()
        vm.loadNext(); vm.loadNext()
        advanceUntilIdle()
        val state = vm.state.value as ShowListUiState.Success
        assertEquals(listOf(1, 2), state.shows.map { it.id })
        vm.loadNext(); advanceUntilIdle()
        assertEquals(listOf("popular:1", "popular:2"), api.calls)
    }

    @Test fun queryDebouncesAndClearReturnsToPopular() = runTest(dispatcher) {
        val vm = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()
        vm.setQuery("a"); advanceTimeBy(200); vm.setQuery("arrow")
        advanceUntilIdle()
        assertEquals(listOf("popular:1", "arrow:1"), api.calls)
        assertEquals("arrow", (vm.state.value as ShowListUiState.Success).shows.single().name)
        vm.setQuery(""); advanceUntilIdle()
        assertEquals("popular:1", api.calls.last())
    }

    @Test fun staleSearchIsCancelledAndPageErrorsCanBeRetried() = runTest(dispatcher) {
        val vm = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()
        vm.setQuery("slow"); advanceTimeBy(401); runCurrent()
        vm.setQuery("arrow"); advanceUntilIdle()
        assertEquals("arrow", (vm.state.value as ShowListUiState.Success).shows.single().name)
        vm.setQuery(""); advanceUntilIdle()
        api.failPageOnce = true
        vm.loadNext(); advanceUntilIdle()
        assertTrue((vm.state.value as ShowListUiState.Success).pageError)
        vm.retry(); advanceUntilIdle()
        assertEquals(2, (vm.state.value as ShowListUiState.Success).page)
    }

    @Test fun submittingAnInFlightSearchDoesNotDuplicateTheRequest() = runTest(dispatcher) {
        val vm = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()
        vm.setQuery("slow")
        advanceTimeBy(401); runCurrent()
        vm.submit(); runCurrent()
        assertEquals(1, api.calls.count { it == "slow:1" })
        advanceUntilIdle()
        assertEquals("slow", (vm.state.value as ShowListUiState.Success).shows.single().name)
    }

    @Test fun failedRefreshDuringPaginationCanBeRetried() = runTest(dispatcher) {
        val vm = ShowListViewModel(ShowRepository(api))
        advanceUntilIdle()
        api.slowPage = true
        vm.loadNext(); runCurrent()
        api.failFirstPageOnce = true
        vm.refresh(); advanceUntilIdle()
        val failed = vm.state.value as ShowListUiState.Success
        assertTrue(failed.refreshError)
        assertFalse(failed.loadingMore)
        vm.retry(); advanceUntilIdle()
        val recovered = vm.state.value as ShowListUiState.Success
        assertFalse(recovered.refreshError)
        assertEquals(1, recovered.page)
    }

    private class FakeApi : EpisodateApi {
        val calls = mutableListOf<String>()
        var failPageOnce = false
        var failFirstPageOnce = false
        var slowPage = false
        override suspend fun getPopular(page: Int): ShowListResponse {
            calls += "popular:$page"
            if (page == 1 && failFirstPageOnce) { failFirstPageOnce = false; error("offline") }
            if (page == 2 && slowPage) delay(5_000)
            if (page == 2 && failPageOnce) { failPageOnce = false; error("offline") }
            return ShowListResponse(page = page, pages = 2, shows = if (page == 1) listOf(TvShow(id = 1)) else listOf(TvShow(id = 1), TvShow(id = 2)))
        }
        override suspend fun search(query: String, page: Int): ShowListResponse {
            calls += "$query:$page"
            if (query == "slow") delay(5_000)
            return ShowListResponse(page = page, pages = 1, shows = listOf(TvShow(id = 3, name = query)))
        }
        override suspend fun getDetails(permalink: String) = ShowDetailsResponse()
    }
}
