package com.example.seriestrack.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.seriestrack.ui.detail.ShowDetailScreen
import com.example.seriestrack.ui.detail.ShowDetailViewModel
import com.example.seriestrack.ui.list.ShowListScreen
import com.example.seriestrack.ui.list.ShowListViewModel
import kotlinx.serialization.Serializable

@Serializable data object ShowList
@Serializable data class ShowDetail(val permalink: String)

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = ShowList) {
        composable<ShowList> {
            val vm: ShowListViewModel = hiltViewModel()
            val state by vm.state.collectAsStateWithLifecycle()
            val query by vm.query.collectAsStateWithLifecycle()
            ShowListScreen(state, query, vm::setQuery, vm::submit, vm::loadNext, vm::retry, vm::refresh,
                onShowClick = { nav.navigate(ShowDetail(it)) })
        }
        composable<ShowDetail> {
            val vm: ShowDetailViewModel = hiltViewModel()
            val state by vm.state.collectAsStateWithLifecycle()
            ShowDetailScreen(state, onBack = { nav.popBackStack() }, onRetry = vm::retry)
        }
    }
}
