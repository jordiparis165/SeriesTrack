package com.example.seriestrack.data.repository

import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.ShowListResponse
import com.example.seriestrack.data.remote.EpisodateApi
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

class ShowRepository @Inject constructor(private val api: EpisodateApi) {
    suspend fun list(query: String, page: Int): Result<ShowListResponse> = result {
        if (query.isBlank()) api.getPopular(page) else api.search(query, page)
    }
    suspend fun details(permalink: String): Result<ShowDetails> = result {
        requireNotNull(api.getDetails(permalink).show) { "Missing show details" }
    }
    private suspend fun <T> result(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) { throw e } catch (e: Exception) { Result.failure(e) }
}
