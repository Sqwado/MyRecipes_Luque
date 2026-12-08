package com.sqwado.myrecipes.ui.categories

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.sqwado.myrecipes.R
import com.sqwado.myrecipes.databinding.FragmentCategoriesBinding
import com.sqwado.myrecipes.ui.common.LoadState
import com.sqwado.myrecipes.ui.recipes.RecipesFragment
import com.sqwado.myrecipes.ui.recipes.RecipesViewModel
import com.sqwado.myrecipes.util.enableAppItemAnimations
import com.sqwado.myrecipes.util.revealIn
import com.sqwado.myrecipes.util.setupScrollToTop
import kotlinx.coroutines.launch

class CategoriesFragment : Fragment() {

    private var _binding: FragmentCategoriesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CategoriesViewModel by viewModels()

    private val adapter = CategoriesAdapter { category ->
        val args = Bundle().apply {
            putString(RecipesFragment.ARG_FILTER_NAME, category.name)
            putString(RecipesFragment.ARG_FILTER_TYPE, RecipesViewModel.FILTER_TYPE_CATEGORY)
        }
        findNavController().navigate(
            R.id.action_categoriesFragment_to_recipesFragment,
            args,
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentCategoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val spanCount = resources.getInteger(R.integer.list_span_count)
        binding.recyclerCategories.layoutManager = GridLayoutManager(requireContext(), spanCount)
        binding.recyclerCategories.adapter = adapter
        binding.recyclerCategories.enableAppItemAnimations()
        binding.recyclerCategories.setupScrollToTop(
            fab = binding.fabScrollTop,
            threshold = resources.getInteger(R.integer.scroll_top_threshold),
        )
        binding.buttonRetry.setOnClickListener { viewModel.load() }
        observeState()
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when (state) {
                        LoadState.Idle, LoadState.Loading -> {
                            binding.progress.isVisible = true
                            binding.stateContainer.isVisible = false
                            binding.recyclerCategories.isVisible = false
                            binding.fabScrollTop.isVisible = false
                        }
                        is LoadState.Success -> {
                            binding.progress.isVisible = false
                            binding.stateContainer.isVisible = false
                            adapter.submitList(state.data)
                            binding.recyclerCategories.revealIn()
                        }
                        LoadState.Empty, LoadState.Error -> {
                            binding.progress.isVisible = false
                            binding.recyclerCategories.isVisible = false
                            binding.fabScrollTop.isVisible = false
                            binding.textState.setText(R.string.error_loading_categories)
                            binding.buttonRetry.isVisible = true
                            binding.stateContainer.revealIn()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
