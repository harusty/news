package com.example.news

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.news.databinding.FragmentFirstBinding
import com.example.news.ui.NewsAdapter
import com.example.news.ui.NewsListViewModel

class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NewsListViewModel by viewModels()
    private val newsAdapter = NewsAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.newsRecycler.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = newsAdapter
            setHasFixedSize(true)
            addItemDecoration(DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL))
        }

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh(manual = true)
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            newsAdapter.submitList(state.articles)
            binding.swipeRefresh.isRefreshing = state.isRefreshing
            binding.loadingProgress.visibility = if (state.isInitialLoading) View.VISIBLE else View.GONE
            binding.emptyText.visibility = if (state.articles.isEmpty() && !state.isInitialLoading) {
                View.VISIBLE
            } else {
                View.GONE
            }
            binding.statusText.text = state.message.orEmpty()
            binding.statusText.visibility = if (state.message.isNullOrBlank()) View.GONE else View.VISIBLE
        }

        viewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
