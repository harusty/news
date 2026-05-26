package com.example.news.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

class NewsRepository(context: Context) {

    private val appContext = context.applicationContext
    private val cache = NewsCache(appContext)
    private val remote = NewsRemoteDataSource()

    fun loadCachedNews(): List<NewsArticle> = cache.readArticles()

    fun refreshLatestNews(): Result<List<NewsArticle>> {
        if (!isNetworkAvailable()) {
            return Result.failure(IllegalStateException("当前无网络，已展示本地缓存"))
        }

        return runCatching {
            remote.fetchLatestNews().also { articles ->
                if (articles.isNotEmpty()) {
                    cache.writeArticles(articles)
                }
            }
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val manager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
