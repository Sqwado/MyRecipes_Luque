package com.sqwado.myrecipes.ui.recipes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.sqwado.myrecipes.R
import com.sqwado.myrecipes.databinding.FragmentRecipesBinding
import com.sqwado.myrecipes.ui.common.LoadState
import com.sqwado.myrecipes.ui.detail.RecipeDetailFragment
import com.sqwado.myrecipes.util.enableAppItemAnimations
import com.sqwado.myrecipes.util.revealIn
import com.sqwado.myrecipes.util.setupScrollToTop
import kotlinx.coroutines.launch

class RecipesFragment : Fragment() {

    private var _binding: FragmentRecipesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RecipesViewModel by viewModels()

    private val adapter = RecipesAdapter { meal ->
        val args = Bundle().apply {
            putString(RecipeDetailFragment.ARG_MEAL_ID, meal.id)
            putString(RecipeDetailFragment.ARG_MEAL_NAME, meal.name)
        }
        findNavController().navigate(
            R.id.action_recipesFragment_to_recipeDetailFragment,
            args,
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentRecipesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val filterName = requireArguments().getString(ARG_FILTER_NAME).orEmpty()
        val filterType = requireArguments().getString(ARG_FILTER_TYPE)
            ?: RecipesViewModel.FILTER_TYPE_CATEGORY

        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            getString(R.string.recipes_screen_title, filterName)

        val spanCount = resources.getInteger(R.integer.list_span_count)
        binding.recyclerRecipes.layoutManager = GridLayoutManager(requireContext(), spanCount)
        binding.recyclerRecipes.adapter = adapter
        binding.recyclerRecipes.enableAppItemAnimations()
        binding.recyclerRecipes.setupScrollToTop(
            fab = binding.fabScrollTop,
            threshold = resources.getInteger(R.integer.scroll_top_threshold),
        )
        binding.buttonRetry.setOnClickListener { viewModel.retry() }
        observeState()
        viewModel.load(filterName, filterType)
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when (state) {
                        LoadState.Idle, LoadState.Loading -> {
                            binding.progress.isVisible = true
                            binding.stateContainer.isVisible = false
                            binding.recyclerRecipes.isVisible = false
                            binding.fabScrollTop.isVisible = false
                        }
                        is LoadState.Success -> {
                            binding.progress.isVisible = false
                            binding.stateContainer.isVisible = false
                            adapter.submitList(state.data)
                            binding.recyclerRecipes.revealIn()
                        }
                        LoadState.Empty -> {
                            binding.progress.isVisible = false
                            binding.recyclerRecipes.isVisible = false
                            binding.fabScrollTop.isVisible = false
                            binding.textState.setText(
                                if (viewModel.isAreaFilter()) {
                                    R.string.empty_recipes_area
                                } else {
                                    R.string.empty_recipes
                                },
                            )
                            binding.buttonRetry.isVisible = false
                            binding.stateContainer.revealIn()
                        }
                        LoadState.Error -> {
                            binding.progress.isVisible = false
                            binding.recyclerRecipes.isVisible = false
                            binding.fabScrollTop.isVisible = false
                            binding.textState.setText(R.string.error_loading_recipes)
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

    companion object {
        const val ARG_FILTER_NAME = "filterName"
        const val ARG_FILTER_TYPE = "filterType"
        const val FILTER_TYPE_CATEGORY = RecipesViewModel.FILTER_TYPE_CATEGORY
        const val FILTER_TYPE_AREA = RecipesViewModel.FILTER_TYPE_AREA

        /** @deprecated kept for older call sites */
        const val ARG_CATEGORY_NAME = ARG_FILTER_NAME
    }
}
