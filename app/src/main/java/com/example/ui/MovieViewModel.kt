package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Movie
import com.example.model.MovieDetail
import com.example.network.Scraper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieViewModel : ViewModel() {
    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _movieDetail = MutableStateFlow<MovieDetail?>(null)
    val movieDetail: StateFlow<MovieDetail?> = _movieDetail.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _videoUrl = MutableStateFlow<String?>(null)
    val videoUrl: StateFlow<String?> = _videoUrl.asStateFlow()

    fun loadHomeMovies() {
        viewModelScope.launch {
            _isLoading.value = true
            _movies.value = Scraper.fetchHomeMovies()
            _isLoading.value = false
        }
    }

    fun loadMovieDetails(url: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _movieDetail.value = Scraper.fetchMovieDetails(url)
            _isLoading.value = false
        }
    }

    fun loadVideoUrl(episodeUrl: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _videoUrl.value = Scraper.fetchVideoUrl(episodeUrl)
            _isLoading.value = false
        }
    }
    
    fun clearVideoUrl() {
        _videoUrl.value = null
    }
}
