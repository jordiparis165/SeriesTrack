package com.example.seriestrack.ui.detail

import android.text.Html
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.seriestrack.R
import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.LoadingView
import com.example.seriestrack.ui.theme.SeriesTrackTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun ShowDetailScreen(state: ShowDetailUiState, onBack: () -> Unit, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier, topBar = {
        TopAppBar(title = { Text(stringResource(R.string.details)) }, navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) }
        })
    }) { padding ->
        when (state) {
            ShowDetailUiState.Loading -> LoadingView(Modifier.padding(padding))
            ShowDetailUiState.Error -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { ErrorView(onRetry) }
            is ShowDetailUiState.Success -> DetailContent(state.show, Modifier.padding(padding))
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable fun DetailContent(show: ShowDetails, modifier: Modifier = Modifier) {
    val unknown = stringResource(R.string.unknown)
    val episodesBySeason = show.episodes.orEmpty().groupBy { it.season ?: 0 }.toSortedMap()
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(300.dp).background(MaterialTheme.colorScheme.surfaceVariant)) {
                AsyncImage(model = show.image, contentDescription = null, contentScale = ContentScale.Crop,
                    placeholder = painterResource(R.drawable.image_placeholder), error = painterResource(R.drawable.image_placeholder), fallback = painterResource(R.drawable.image_placeholder),
                    modifier = Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE8171D36)))))
                Column(Modifier.align(Alignment.BottomStart).padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(show.name ?: unknown, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(listOfNotNull(show.network, show.country, show.status).joinToString(" · ").ifBlank { unknown }, color = Color(0xFFE0E4FF), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Surface(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.dates, show.startDate ?: unknown, show.endDate ?: unknown), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.runtime_rating, show.runtime?.let { stringResource(R.string.minutes, it) } ?: unknown, show.rating ?: unknown), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (!show.genres.isNullOrEmpty()) {
            item { SectionTitle(stringResource(R.string.genres)) }
            item { LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(show.genres) { _, genre ->
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(genre, Modifier.padding(horizontal = 14.dp, vertical = 8.dp), color = MaterialTheme.colorScheme.onSecondaryContainer, style = MaterialTheme.typography.labelLarge)
                    }
                }
            } }
        }
        item {
            SectionTitle(stringResource(R.string.description))
            Text(show.description?.let { Html.fromHtml(it, Html.FROM_HTML_MODE_COMPACT).toString().trim() }?.takeIf { it.isNotBlank() } ?: unknown,
                modifier = Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodyLarge)
        }
        show.countdown?.let { next -> item {
            SectionTitle(stringResource(R.string.next_episode))
            ElevatedCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(16.dp)) {
                EpisodeText(next, Modifier.padding(16.dp))
            }
        } }
        if (!show.pictures.isNullOrEmpty()) {
            item { SectionTitle(stringResource(R.string.gallery)) }
            item { LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(show.pictures) { _, picture ->
                    AsyncImage(model = picture, contentDescription = stringResource(R.string.gallery_image), contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.image_placeholder), error = painterResource(R.drawable.image_placeholder), fallback = painterResource(R.drawable.image_placeholder),
                        modifier = Modifier.width(220.dp).height(125.dp).background(MaterialTheme.colorScheme.surfaceVariant))
                }
            } }
        }
        item { SectionTitle(stringResource(R.string.episodes)) }
        if (episodesBySeason.isEmpty()) item { Text(stringResource(R.string.no_episodes), Modifier.padding(horizontal = 16.dp)) }
        episodesBySeason.forEach { (season, episodes) ->
            stickyHeader(key = "season-$season") {
                Text(if (season == 0) stringResource(R.string.unknown_season) else stringResource(R.string.season, season),
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(horizontal = 16.dp, vertical = 10.dp), style = MaterialTheme.typography.titleSmall)
            }
            itemsIndexed(episodes, key = { index, _ -> "episode-$season-$index" }) { _, episode ->
                EpisodeText(episode, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp))
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}
@Composable private fun SectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(title, modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
}
@Composable private fun EpisodeText(episode: Episode, modifier: Modifier = Modifier) {
    val unknown = stringResource(R.string.unknown)
    Column(modifier) {
        Text(stringResource(R.string.episode_name, episode.episode?.toString() ?: "–", episode.name ?: unknown), style = MaterialTheme.typography.titleSmall)
        Text(episode.airDate?.let { stringResource(R.string.air_date_gmt, it) } ?: unknown, style = MaterialTheme.typography.bodySmall)
    }
}
@Preview(showBackground = true) @Composable private fun DetailPreview() {
    SeriesTrackTheme { ShowDetailScreen(ShowDetailUiState.Success(ShowDetails(name = "Arrow", network = "The CW", country = "US", status = "Ended", genres = listOf("Action", "Drama"), description = "A hero returns to his city.", episodes = listOf(Episode(1, 1, "Pilot", "2012-10-11")))), {}, {}) }
}
