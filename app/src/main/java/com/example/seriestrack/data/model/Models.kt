package com.example.seriestrack.data.model

import com.google.gson.annotations.SerializedName

data class ShowListResponse(
    val total: Int = 0, val page: Int = 1, val pages: Int = 0,
    @SerializedName("tv_shows") val shows: List<TvShow>? = emptyList()
)
data class TvShow(
    val id: Int = 0, val name: String? = null, val permalink: String? = null,
    val network: String? = null, val country: String? = null, val status: String? = null,
    @SerializedName("image_thumbnail_path") val thumbnail: String? = null
)
data class ShowDetailsResponse(@SerializedName("tvShow") val show: ShowDetails? = null)
data class ShowDetails(
    val id: Int = 0, val name: String? = null, val network: String? = null,
    val country: String? = null, val status: String? = null,
    @SerializedName("start_date") val startDate: String? = null,
    @SerializedName("end_date") val endDate: String? = null,
    val runtime: Int? = null, val rating: String? = null, val description: String? = null,
    @SerializedName("image_path") val image: String? = null,
    val genres: List<String>? = null, val pictures: List<String>? = null,
    val countdown: Episode? = null, val episodes: List<Episode>? = null
)
data class Episode(
    val season: Int? = null, val episode: Int? = null, val name: String? = null,
    @SerializedName("air_date") val airDate: String? = null
)
