package com.example.network

import com.example.model.Episode
import com.example.model.Movie
import com.example.model.MovieDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.net.URLDecoder

object Scraper {
    private const val BASE_URL = "https://phim4k.top"

    suspend fun fetchHomeMovies(): List<Movie> = withContext(Dispatchers.IO) {
        try {
            val doc = Jsoup.connect(BASE_URL)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36")
                .get()
            
            val movies = mutableListOf<Movie>()
            
            // Parse slides
            doc.select(".slide-time-bj.swiper-slide").forEach { element ->
                val title = element.select(".slide-info-title").text()
                val detailUrl = element.select("a").attr("href")
                val style = element.select(".slide-time-img3").attr("style")
                val imageUrl = if (style.contains("url('")) {
                    style.substringAfter("url('").substringBefore("')")
                } else ""
                
                val remarks = element.select(".slide-info-remarks").text()
                val type = element.select(".slide-info-type").text()
                
                if (title.isNotEmpty()) {
                    movies.add(Movie(
                        title = title,
                        imageUrl = if (imageUrl.startsWith("/")) BASE_URL + imageUrl else imageUrl,
                        detailUrl = if (detailUrl.startsWith("/")) BASE_URL + detailUrl else detailUrl,
                        remarks = remarks,
                        type = type
                    ))
                }
            }
            
            // Also parse grid items if available
            doc.select(".vodlist_item").forEach { element ->
                val title = element.select(".vodlist_title a").text()
                val detailUrl = element.select(".vodlist_thumb").attr("href")
                val imageUrl = element.select(".vodlist_thumb").attr("data-original")
                val remarks = element.select(".pic_text").text()
                
                if (title.isNotEmpty()) {
                    movies.add(Movie(
                        title = title,
                        imageUrl = if (imageUrl.startsWith("/")) BASE_URL + imageUrl else imageUrl,
                        detailUrl = if (detailUrl.startsWith("/")) BASE_URL + detailUrl else detailUrl,
                        remarks = remarks
                    ))
                }
            }

            movies.distinctBy { it.detailUrl }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun fetchMovieDetails(url: String): MovieDetail? = withContext(Dispatchers.IO) {
        try {
            val doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36")
                .get()
            
            val title = doc.select(".vod_details h1").text()
            val description = doc.select(".content_text").text()
            val imageUrl = doc.select(".vod_details_img img").attr("data-original")
            
            val episodes = mutableListOf<Episode>()
            doc.select(".play_list_box li a").forEach { element ->
                val epName = element.text()
                val epUrl = element.attr("href")
                episodes.add(Episode(epName, if (epUrl.startsWith("/")) BASE_URL + epUrl else epUrl))
            }
            
            MovieDetail(
                title = title,
                description = description,
                imageUrl = if (imageUrl.startsWith("/")) BASE_URL + imageUrl else imageUrl,
                episodes = episodes
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun fetchVideoUrl(episodeUrl: String): String? = withContext(Dispatchers.IO) {
        try {
            val doc = Jsoup.connect(episodeUrl)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36")
                .header("Referer", BASE_URL)
                .header("Accept-Language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7")
                .get()
            
            val scripts = doc.select("script")
            for (script in scripts) {
                val content = script.html()
                if (content.contains("var player_aaaa=")) {
                    val json = content.substringAfter("var player_aaaa=").substringBefore("</script>").trim()
                    
                    // Filter out common ad patterns in the URL if any
                    val url = json.substringAfter("\"url\":\"").substringBefore("\"").replace("\\/", "/")
                    
                    // If the URL is empty or looks like an ad, try to look for other fields
                    if (url.isEmpty() || url.contains("ads") || url.contains("advert")) {
                        val backupUrl = json.substringAfter("\"url_next\":\"").substringBefore("\"").replace("\\/", "/")
                        if (backupUrl.isNotEmpty()) return@withContext backupUrl
                    }
                    
                    return@withContext url
                }
            }
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
