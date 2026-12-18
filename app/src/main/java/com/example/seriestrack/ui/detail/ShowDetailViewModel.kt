package com.example.seriestrack.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.repository.ShowRepository
import com.example.seriestrack.navigation.ShowDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ShowDetailUiState {
    data object Loading : ShowDetailUiState
    data object Error : ShowDetailUiState
    data class Success(val show: ShowDetails) : ShowDetailUiState
}
@HiltViewModel
class ShowDetailViewModel @Inject constructor(savedStateHandle: SavedStateHandle, private val repository: ShowRepository) : ViewModel() {
    private val permalink = savedStateHandle.toRoute<ShowDetail>().permalink
    private val _state = MutableStateFlow<ShowDetailUiState>(ShowDetailUiState.Loading)
    val state = _state.asStateFlow()
    private var started = false
    init { retry() }
    fun retry() {
        if (_state.value is ShowDetailUiState.Loading && started) return
        started = true
        _state.value = ShowDetailUiState.Loading
        viewModelScope.launch {
            _state.value = repository.details(permalink).fold({ ShowDetailUiState.Success(it) }, { ShowDetailUiState.Error })
        }
    }
}
