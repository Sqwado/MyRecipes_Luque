package com.sqwado.myrecipes.ui.areas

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
import com.sqwado.myrecipes.databinding.FragmentAreasBinding
import com.sqwado.myrecipes.ui.common.LoadState
import com.sqwado.myrecipes.ui.recipes.RecipesFragment
import com.sqwado.myrecipes.ui.recipes.RecipesViewModel
import com.sqwado.myrecipes.util.enableAppItemAnimations
import com.sqwado.myrecipes.util.revealIn
import com.sqwado.myrecipes.util.setupScrollToTop
import kotlinx.coroutines.launch

class AreasFragment : Fragment() {

    private var _binding: FragmentAreasBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AreasViewModel by viewModels()

    private val adapter = AreasAdapter { area ->
        val args = Bundle().apply {
            // filterKey : parfois le pays (France) et non le gentilé (French)
            putString(RecipesFragment.ARG_FILTER_NAME, area.filterKey)
            putString(RecipesFragment.ARG_FILTER_TYPE, RecipesViewModel.FILTER_TYPE_AREA)
        }
        findNavController().navigate(
            R.id.action_areasFragment_to_recipesFragment,
            args,
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentAreasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val spanCount = resources.getInteger(R.integer.list_span_count)
        binding.recyclerAreas.layoutManager = GridLayoutManager(requireContext(), spanCount)
        binding.recyclerAreas.adapter = adapter
        binding.recyclerAreas.enableAppItemAnimations()
        binding.recyclerAreas.setupScrollToTop(
            fab = binding.fabScrollTop,
            threshold = resources.getInteger(R.integer.scroll_top_threshold),
        )
        binding.buttonRetry.setOnClickListener { viewModel.load(forceRefresh = true) }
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
                            binding.recyclerAreas.isVisible = false
                            binding.fabScrollTop.isVisible = false
                        }
                        is LoadState.Success -> {
                            binding.progress.isVisible = false
                            binding.stateContainer.isVisible = false
                            adapter.submitList(state.data)
                            binding.recyclerAreas.revealIn()
                        }
                        LoadState.Empty -> {
                            binding.progress.isVisible = false
                            binding.recyclerAreas.isVisible = false
                            binding.fabScrollTop.isVisible = false
                            binding.textState.setText(R.string.empty_areas)
                            binding.buttonRetry.isVisible = false
                            binding.stateContainer.revealIn()
                        }
                        LoadState.Error -> {
                            binding.progress.isVisible = false
                            binding.recyclerAreas.isVisible = false
                            binding.fabScrollTop.isVisible = false
                            binding.textState.setText(R.string.error_loading_areas)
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
