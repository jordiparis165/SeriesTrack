package com.example.seriestrack.ui.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.seriestrack.R
import com.example.seriestrack.data.model.TvShow
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.LoadingView
import com.example.seriestrack.ui.theme.SeriesTrackTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun ShowListScreen(state: ShowListUiState, query: String, onQuery: (String) -> Unit,
    onSubmit: () -> Unit, onLoadNext: () -> Unit, onRetry: () -> Unit, onRefresh: () -> Unit,
    onShowClick: (String) -> Unit, modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier, topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                label = { Text(stringResource(R.string.search)) }, singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { onQuery("") }) { Icon(Icons.Default.Close, stringResource(R.string.clear_search)) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { onSubmit() }))
            when (state) {
                ShowListUiState.Loading -> LoadingView(Modifier.weight(1f))
                is ShowListUiState.Error -> Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { ErrorView(onRetry) }
                is ShowListUiState.Success -> PullToRefreshBox(isRefreshing = state.refreshing, onRefresh = onRefresh, modifier = Modifier.weight(1f)) {
                    val grid = rememberLazyGridState()
                    val shouldLoad by remember(state.page, state.pages, state.shows.size, state.pageError, state.refreshError, state.loadingMore, state.refreshing) {
                        derivedStateOf {
                            val info = grid.layoutInfo
                            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
                            state.shows.isNotEmpty() && last >= state.shows.size - 4 && state.page < state.pages && !state.loadingMore && !state.pageError && !state.refreshError && !state.refreshing
                        }
                    }
                    LaunchedEffect(grid, state.page, state.shows.size, state.pageError, state.refreshError, state.loadingMore, state.refreshing) {
                        snapshotFlow { shouldLoad }.distinctUntilChanged().filter { it }.collect { onLoadNext() }
                    }
                    LazyVerticalGrid(columns = GridCells.Adaptive(155.dp), state = grid, modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (state.shows.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { Text(stringResource(R.string.no_results)) }
                        }
                        items(state.shows, key = { it.id }) { show ->
                            ShowCard(show, onClick = { show.permalink?.takeIf(String::isNotBlank)?.let(onShowClick) }, modifier = Modifier.animateItem())
                        }
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                AnimatedVisibility(visible = state.loadingMore) { CircularProgressIndicator(Modifier.padding(12.dp)) }
                                if (state.pageError || state.refreshError) ErrorView(onRetry)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable fun ShowCard(show: TvShow, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val unknown = stringResource(R.string.unknown)
    Card(modifier = modifier.fillMaxWidth().clickable(enabled = !show.permalink.isNullOrBlank(), onClick = onClick), shape = RoundedCornerShape(16.dp)) {
        AsyncImage(model = show.thumbnail, contentDescription = null, contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.image_placeholder), error = painterResource(R.drawable.image_placeholder), fallback = painterResource(R.drawable.image_placeholder),
            modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)))
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(show.name ?: unknown, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(listOfNotNull(show.network, show.country).joinToString(" · ").ifBlank { unknown }, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(show.status ?: unknown, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1)
        }
    }
}
@Preview(showBackground = true) @Composable private fun CardPreview() { SeriesTrackTheme { ShowCard(TvShow(id = 1, name = "Arrow", network = "The CW", country = "US", status = "Ended"), {}) } }
