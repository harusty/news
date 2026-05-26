package com.example.news.ui

import android.app.Application
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.news.data.NewsArticle
import com.example.news.data.NewsRepository
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class NewsListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NewsRepository(application)
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val _state = MutableLiveData(NewsListState())

    val state: LiveData<NewsListState> = _state

    fun load() {
        val cached = repository.loadCachedNews()
        _state.value = _state.value.orEmpty().copy(
            articles = cached,
            isInitialLoading = cached.isEmpty(),
            isRefreshing = false,
            message = if (cached.isEmpty()) "正在加载最新新闻" else null
        )
        refresh(manual = false)
    }

    fun refresh(manual: Boolean) {
        _state.value = _state.value.orEmpty().copy(
            isInitialLoading = _state.value.orEmpty().articles.isEmpty() && !manual,
            isRefreshing = manual,
            message = null
        )

        executor.execute {
            val result = repository.refreshLatestNews()
            mainHandler.post {
                val current = _state.value.orEmpty()
                result.fold(
                    onSuccess = { articles ->
                        _state.value = current.copy(
                            articles = if (articles.isEmpty()) current.articles else articles,
                            isInitialLoading = false,
                            isRefreshing = false,
                            message = when {
                                articles.isEmpty() -> "暂无新闻数据"
                                manual -> "已同步最新新闻"
                                else -> null
                            }
                        )
                    },
                    onFailure = { throwable ->
                        _state.value = current.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            message = if (current.articles.isEmpty()) {
                                throwable.message ?: "加载失败，请稍后重试"
                            } else if (manual) {
                                "刷新失败，继续显示本地缓存"
                            } else {
                                null
                            }
                        )
                    }
                )
            }
        }
    }

    override fun onCleared() {
        executor.shutdownNow()
        super.onCleared()
    }
}

data class NewsListState(
    val articles: List<NewsArticle> = emptyList(),
    val isInitialLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val message: String? = null
)

private fun NewsListState?.orEmpty(): NewsListState = this ?: NewsListState()
