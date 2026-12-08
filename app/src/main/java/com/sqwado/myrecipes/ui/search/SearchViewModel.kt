package com.sqwado.myrecipes.ui.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sqwado.myrecipes.MyRecipesApp
import com.sqwado.myrecipes.data.MealsRepository
import com.sqwado.myrecipes.data.model.MealSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SearchUiState {
    data object Prompt : SearchUiState()
    data object QueryTooShort : SearchUiState()
    data object Loading : SearchUiState()
    data class Success(val meals: List<MealSummary>) : SearchUiState()
    data object NoResults : SearchUiState()
    data object Error : SearchUiState()
}

class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MealsRepository =
        (application as MyRecipesApp).mealsRepository

    private val _state = MutableStateFlow<SearchUiState>(SearchUiState.Prompt)
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChanged(query: String, minLength: Int, debounceMs: Long) {
        searchJob?.cancel()
        val trimmed = query.trim()

        if (trimmed.length < minLength) {
            _state.value = if (trimmed.isEmpty()) SearchUiState.Prompt else SearchUiState.QueryTooShort
            return
        }

        searchJob = viewModelScope.launch {
            delay(debounceMs)
            performSearch(trimmed)
        }
    }

    fun searchNow(query: String, minLength: Int) {
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < minLength) {
            _state.value = if (trimmed.isEmpty()) SearchUiState.Prompt else SearchUiState.QueryTooShort
            return
        }
        viewModelScope.launch { performSearch(trimmed) }
    }

    private suspend fun performSearch(query: String) {
        _state.value = SearchUiState.Loading
        _state.value = runCatching { repository.searchMealsByName(query) }
            .fold(
                onSuccess = { meals ->
                    if (meals.isEmpty()) SearchUiState.NoResults else SearchUiState.Success(meals)
                },
                onFailure = { SearchUiState.Error },
            )
    }
}
