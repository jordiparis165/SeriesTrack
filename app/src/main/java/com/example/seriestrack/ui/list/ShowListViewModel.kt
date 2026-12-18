package com.example.seriestrack.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.data.repository.ShowRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ShowListUiState {
    data object Loading : ShowListUiState
    data class Error(val isRefresh: Boolean = false) : ShowListUiState
    data class Success(val shows: List<TvShow>, val page: Int, val pages: Int,
                       val loadingMore: Boolean = false, val pageError: Boolean = false,
                       val refreshing: Boolean = false, val refreshError: Boolean = false) : ShowListUiState
}

@HiltViewModel
class ShowListViewModel @Inject constructor(private val repository: ShowRepository) : ViewModel() {
    private val _state = MutableStateFlow<ShowListUiState>(ShowListUiState.Loading)
    val state: StateFlow<ShowListUiState> = _state.asStateFlow()
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()
    private var activeQuery = ""
    private var generation = 0
    private var request: Job? = null
    private var debounce: Job? = null

    init { loadFirst("") }

    fun setQuery(value: String) {
        if (_query.value == value) return
        _query.value = value
        debounce?.cancel()
        // Invalidate immediately, before the debounce expires.
        generation++
        request?.cancel()
        _state.value = ShowListUiState.Loading
        val normalized = value.trim()
        if (normalized.isEmpty()) loadFirst("") else debounce = viewModelScope.launch {
            delay(400)
            loadFirst(normalized)
        }
    }
    fun submit() {
        val hasPendingDebounce = debounce?.isActive == true
        debounce?.cancel()
        val normalized = _query.value.trim()
        if (hasPendingDebounce || normalized != activeQuery || _state.value is ShowListUiState.Error) loadFirst(normalized)
    }
    fun refresh() { debounce?.cancel(); loadFirst(_query.value.trim(), true) }
    fun retry() {
        val current = _state.value
        if (current is ShowListUiState.Success && current.refreshError) refresh()
        else if (current is ShowListUiState.Success && current.pageError) loadNext()
        else loadFirst(_query.value.trim())
    }
    private fun loadFirst(query: String, refresh: Boolean = false) {
        request?.cancel()
        val token = ++generation
        activeQuery = query
        val previous = _state.value as? ShowListUiState.Success
        _state.value = if (refresh && previous != null) previous.copy(refreshing = true, pageError = false, refreshError = false, loadingMore = false) else ShowListUiState.Loading
        request = viewModelScope.launch {
            val result = repository.list(query, 1)
            if (token != generation) return@launch
            _state.value = result.fold(
                onSuccess = { ShowListUiState.Success(it.shows.orEmpty().distinctBy(TvShow::id), it.page, it.pages) },
                onFailure = { if (refresh && previous != null) previous.copy(refreshing = false, loadingMore = false, pageError = false, refreshError = true) else ShowListUiState.Error() }
            )
        }
    }
    fun loadNext() {
        val current = _state.value as? ShowListUiState.Success ?: return
        if (current.loadingMore || current.refreshing || current.page >= current.pages) return
        val token = generation
        val page = current.page + 1
        _state.value = current.copy(loadingMore = true, pageError = false)
        request = viewModelScope.launch {
            val result = repository.list(activeQuery, page)
            if (token != generation) return@launch
            _state.value = result.fold(
                onSuccess = { current.copy(shows = (current.shows + it.shows.orEmpty()).distinctBy(TvShow::id), page = page, pages = it.pages, loadingMore = false, pageError = false) },
                onFailure = { current.copy(loadingMore = false, pageError = true) }
            )
        }
    }
}
