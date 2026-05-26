package com.example.news.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.news.R
import com.example.news.data.NewsArticle
import com.example.news.databinding.ItemNewsBinding

class NewsAdapter : ListAdapter<NewsArticle, NewsAdapter.NewsViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val binding = ItemNewsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NewsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onViewRecycled(holder: NewsViewHolder) {
        holder.clear()
        super.onViewRecycled(holder)
    }

    class NewsViewHolder(
        private val binding: ItemNewsBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(article: NewsArticle) = with(binding) {
            titleText.text = article.title
            summaryText.text = article.summary
            metaText.text = article.source.ifBlank { itemView.context.getString(R.string.news_source_unknown) }

            Glide.with(coverImage)
                .load(article.imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .centerCrop()
                .placeholder(R.drawable.news_cover_placeholder)
                .error(R.drawable.news_cover_placeholder)
                .into(coverImage)
        }

        fun clear() {
            Glide.with(binding.coverImage).clear(binding.coverImage)
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<NewsArticle>() {
        override fun areItemsTheSame(oldItem: NewsArticle, newItem: NewsArticle): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: NewsArticle, newItem: NewsArticle): Boolean {
            return oldItem == newItem
        }
    }
}
