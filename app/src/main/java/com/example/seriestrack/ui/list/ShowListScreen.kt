package com.example.seriestrack.ui.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
    Scaffold(modifier = modifier) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxWidth().background(brush = Brush.linearGradient(listOf(Color(0xFF171D3C), Color(0xFF39477F))))
                .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 22.dp)) {
                Text(stringResource(R.string.app_name), color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.tagline), color = Color(0xFFD5DAF5), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
                OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.search)) }, singleLine = true, shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White,
                        focusedTextColor = Color(0xFF171D3C), unfocusedTextColor = Color(0xFF171D3C),
                        focusedLabelColor = Color(0xFFE0E4FF), unfocusedLabelColor = Color(0xFF555D77),
                        focusedLeadingIconColor = Color(0xFF39477F), unfocusedLeadingIconColor = Color(0xFF555D77),
                        focusedTrailingIconColor = Color(0xFF39477F), unfocusedTrailingIconColor = Color(0xFF555D77)),
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { onQuery("") }) { Icon(Icons.Default.Close, stringResource(R.string.clear_search)) } },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { onSubmit() }))
            }
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 2.dp)) {
                Text(stringResource(if (query.isBlank()) R.string.popular_title else R.string.results_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(stringResource(if (query.isBlank()) R.string.popular_subtitle else R.string.results_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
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
                            Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stringResource(R.string.no_results), style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                Text(stringResource(R.string.empty_hint), style = MaterialTheme.typography.bodyMedium)
                            }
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
    Card(modifier = modifier.fillMaxWidth().clickable(enabled = !show.permalink.isNullOrBlank(), onClick = onClick), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        AsyncImage(model = show.thumbnail, contentDescription = null, contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.image_placeholder), error = painterResource(R.drawable.image_placeholder), fallback = painterResource(R.drawable.image_placeholder),
            modifier = Modifier.fillMaxWidth().aspectRatio(0.78f).clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)))
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(show.name ?: unknown, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(listOfNotNull(show.network, show.country).joinToString(" · ").ifBlank { unknown }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50), modifier = Modifier.padding(top = 4.dp)) {
                Text(show.status ?: unknown, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
@Preview(showBackground = true) @Composable private fun CardPreview() { SeriesTrackTheme { ShowCard(TvShow(id = 1, name = "Arrow", network = "The CW", country = "US", status = "Ended"), {}) } }
