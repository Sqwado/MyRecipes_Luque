package com.sqwado.myrecipes.ui.search

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.sqwado.myrecipes.R
import com.sqwado.myrecipes.databinding.FragmentSearchBinding
import com.sqwado.myrecipes.ui.detail.RecipeDetailFragment
import com.sqwado.myrecipes.ui.recipes.RecipesAdapter
import com.sqwado.myrecipes.util.enableAppItemAnimations
import com.sqwado.myrecipes.util.revealIn
import com.sqwado.myrecipes.util.setupScrollToTop
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModels()

    private val adapter = RecipesAdapter { meal ->
        hideKeyboard()
        val args = Bundle().apply {
            putString(RecipeDetailFragment.ARG_MEAL_ID, meal.id)
            putString(RecipeDetailFragment.ARG_MEAL_NAME, meal.name)
        }
        findNavController().navigate(
            R.id.action_searchFragment_to_recipeDetailFragment,
            args,
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        observeState()
    }

    private fun setupRecyclerView() {
        val spanCount = resources.getInteger(R.integer.list_span_count)
        binding.recyclerSearch.layoutManager = GridLayoutManager(requireContext(), spanCount)
        binding.recyclerSearch.adapter = adapter
        binding.recyclerSearch.enableAppItemAnimations()
        binding.recyclerSearch.setupScrollToTop(
            fab = binding.fabScrollTop,
            threshold = resources.getInteger(R.integer.scroll_top_threshold),
        ) { dy ->
            if (dy != 0 && binding.editSearch.hasFocus()) {
                hideKeyboard()
            }
        }
    }

    private fun setupSearch() {
        val minLength = resources.getInteger(R.integer.search_min_query_length)
        val debounceMs = resources.getInteger(R.integer.search_debounce_ms).toLong()

        binding.editSearch.doAfterTextChanged { editable ->
            val query = editable?.toString().orEmpty()
            viewModel.onQueryChanged(query, minLength, debounceMs)
        }

        binding.editSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId != EditorInfo.IME_ACTION_SEARCH) return@setOnEditorActionListener false
            hideKeyboard()
            val query = binding.editSearch.text?.toString().orEmpty()
            viewModel.searchNow(query, minLength)
            true
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when (state) {
                        SearchUiState.Prompt -> {
                            binding.progress.isVisible = false
                            binding.recyclerSearch.isVisible = false
                            binding.fabScrollTop.isVisible = false
                            adapter.submitList(emptyList())
                            binding.textMessage.isVisible = true
                            binding.textMessage.setText(R.string.search_prompt)
                        }
                        SearchUiState.QueryTooShort -> {
                            binding.progress.isVisible = false
                            binding.recyclerSearch.isVisible = false
                            binding.fabScrollTop.isVisible = false
                            adapter.submitList(emptyList())
                            binding.textMessage.isVisible = true
                            binding.textMessage.setText(R.string.search_query_too_short)
                        }
                        SearchUiState.Loading -> {
                            binding.progress.isVisible = true
                            binding.textMessage.isVisible = false
                            binding.recyclerSearch.isVisible = false
                        }
                        is SearchUiState.Success -> {
                            binding.progress.isVisible = false
                            binding.textMessage.isVisible = false
                            adapter.submitList(state.meals)
                            binding.recyclerSearch.revealIn()
                        }
                        SearchUiState.NoResults -> {
                            binding.progress.isVisible = false
                            binding.recyclerSearch.isVisible = false
                            binding.fabScrollTop.isVisible = false
                            adapter.submitList(emptyList())
                            binding.textMessage.setText(R.string.search_empty)
                            binding.textMessage.revealIn()
                        }
                        SearchUiState.Error -> {
                            binding.progress.isVisible = false
                            binding.recyclerSearch.isVisible = false
                            binding.fabScrollTop.isVisible = false
                            adapter.submitList(emptyList())
                            binding.textMessage.setText(R.string.error_loading_search)
                            binding.textMessage.revealIn()
                        }
                    }
                }
            }
        }
    }

    private fun hideKeyboard() {
        val focus = binding.editSearch
        focus.clearFocus()
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(focus.windowToken, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
