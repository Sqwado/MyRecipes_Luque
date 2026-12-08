package com.sqwado.myrecipes.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sqwado.myrecipes.MyRecipesApp
import com.sqwado.myrecipes.data.MealsRepository
import com.sqwado.myrecipes.data.model.MealDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class RecipeDetailUiState {
    data object Idle : RecipeDetailUiState()
    data object Loading : RecipeDetailUiState()
    data class Ready(val meal: MealDetail, val fromCache: Boolean) : RecipeDetailUiState()
    data object Error : RecipeDetailUiState()
}

class RecipeDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MealsRepository =
        (application as MyRecipesApp).mealsRepository

    private val _state = MutableStateFlow<RecipeDetailUiState>(RecipeDetailUiState.Idle)
    val state: StateFlow<RecipeDetailUiState> = _state.asStateFlow()

    private var mealId: String = ""

    fun load(mealId: String, cachedMeal: MealDetail?) {
        this.mealId = mealId
        cachedMeal?.takeIf { it.id == mealId }?.let { meal ->
            _state.value = RecipeDetailUiState.Ready(meal, fromCache = true)
            return
        }
        viewModelScope.launch {
            _state.value = RecipeDetailUiState.Loading
            _state.value = runCatching { repository.getMealById(mealId) }
                .fold(
                    onSuccess = { meal ->
                        if (meal == null) {
                            RecipeDetailUiState.Error
                        } else {
                            RecipeDetailUiState.Ready(meal, fromCache = false)
                        }
                    },
                    onFailure = { RecipeDetailUiState.Error },
                )
        }
    }

    fun retry(cachedMeal: MealDetail?) {
        if (mealId.isNotBlank()) {
            load(mealId, cachedMeal)
        }
    }
}
