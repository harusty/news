package com.example.news.data

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class NewsRemoteDataSource {

    fun fetchLatestNews(): List<NewsArticle> {
        val connection = (URL(NEWS_ENDPOINT).openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MILLIS
            readTimeout = TIMEOUT_MILLIS
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
        }

        return connection.use {
            if (responseCode !in 200..299) {
                error("Fetch latest news failed with HTTP $responseCode")
            }

            val body = inputStream.bufferedReader().use { reader -> reader.readText() }
            parseResponse(body)
        }
    }

    private fun parseResponse(rawJson: String): List<NewsArticle> {
        val results = JSONObject(rawJson).getJSONArray("results")
        return buildList {
            for (index in 0 until results.length()) {
                val item = results.getJSONObject(index)
                add(
                    NewsArticle(
                        id = item.optString("id", item.optString("url")),
                        title = item.optString("title"),
                        summary = item.optString("summary"),
                        imageUrl = item.optString("image_url"),
                        source = item.optJSONObject("news_site")?.optString("name")
                            ?: item.optString("news_site"),
                        publishedAt = item.optString("published_at"),
                        url = item.optString("url")
                    )
                )
            }
        }
    }

    private inline fun <T> HttpURLConnection.use(block: HttpURLConnection.() -> T): T {
        return try {
            block()
        } finally {
            disconnect()
        }
    }

    private companion object {
        const val NEWS_ENDPOINT =
            "https://api.spaceflightnewsapi.net/v4/articles/?limit=30&ordering=-published_at"
        const val TIMEOUT_MILLIS = 8_000
    }
}
