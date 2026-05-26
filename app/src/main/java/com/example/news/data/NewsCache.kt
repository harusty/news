package com.example.news.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class NewsCache(context: Context) {

    private val cacheFile = File(context.filesDir, NEWS_CACHE_FILE)

    fun readArticles(): List<NewsArticle> {
        if (!cacheFile.exists()) return emptyList()
        return runCatching {
            parseArticles(cacheFile.readText())
        }.getOrDefault(emptyList())
    }

    fun writeArticles(articles: List<NewsArticle>) {
        val json = JSONArray()
        articles.forEach { article ->
            json.put(
                JSONObject()
                    .put("id", article.id)
                    .put("title", article.title)
                    .put("summary", article.summary)
                    .put("imageUrl", article.imageUrl)
                    .put("source", article.source)
                    .put("publishedAt", article.publishedAt)
                    .put("url", article.url)
            )
        }

        val tempFile = File(cacheFile.parentFile, "$NEWS_CACHE_FILE.tmp")
        tempFile.writeText(json.toString())
        if (!tempFile.renameTo(cacheFile)) {
            tempFile.copyTo(cacheFile, overwrite = true)
            tempFile.delete()
        }
    }

    private fun parseArticles(rawJson: String): List<NewsArticle> {
        val json = JSONArray(rawJson)
        return buildList {
            for (index in 0 until json.length()) {
                val item = json.getJSONObject(index)
                add(
                    NewsArticle(
                        id = item.optString("id"),
                        title = item.optString("title"),
                        summary = item.optString("summary"),
                        imageUrl = item.optString("imageUrl"),
                        source = item.optString("source"),
                        publishedAt = item.optString("publishedAt"),
                        url = item.optString("url")
                    )
                )
            }
        }
    }

    private companion object {
        const val NEWS_CACHE_FILE = "latest_news_cache.json"
    }
}
