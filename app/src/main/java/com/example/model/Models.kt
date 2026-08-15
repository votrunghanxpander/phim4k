package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class Movie(
    val title: String,
    val imageUrl: String,
    val detailUrl: String,
    val remarks: String = "",
    val type: String = ""
)

@Serializable
data class MovieDetail(
    val title: String,
    val description: String,
    val imageUrl: String,
    val episodes: List<Episode>,
    val actors: String = "",
    val director: String = "",
    val year: String = ""
)

@Serializable
data class Episode(
    val name: String,
    val url: String
)
