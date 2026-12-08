package com.sqwado.myrecipes.ui.recipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sqwado.myrecipes.MyRecipesApp
import com.sqwado.myrecipes.data.MealsRepository
import com.sqwado.myrecipes.data.model.MealSummary
import com.sqwado.myrecipes.ui.common.LoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecipesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MealsRepository =
        (application as MyRecipesApp).mealsRepository

    private val _state = MutableStateFlow<LoadState<List<MealSummary>>>(LoadState.Idle)
    val state: StateFlow<LoadState<List<MealSummary>>> = _state.asStateFlow()

    private var filterName: String = ""
    private var filterType: String = FILTER_TYPE_CATEGORY

    fun load(filterName: String, filterType: String) {
        val sameFilter = this.filterName == filterName && this.filterType == filterType
        if (sameFilter && _state.value is LoadState.Success) return

        this.filterName = filterName
        this.filterType = filterType
        viewModelScope.launch {
            _state.value = LoadState.Loading
            _state.value = runCatching {
                if (filterType == FILTER_TYPE_AREA) {
                    repository.getMealsByArea(filterName)
                } else {
                    repository.getMealsByCategory(filterName)
                }
            }.fold(
                onSuccess = { meals ->
                    if (meals.isEmpty()) LoadState.Empty else LoadState.Success(meals)
                },
                onFailure = { LoadState.Error },
            )
        }
    }

    fun retry() {
        if (filterName.isNotBlank()) {
            load(filterName, filterType)
        }
    }

    fun isAreaFilter(): Boolean = filterType == FILTER_TYPE_AREA

    companion object {
        const val FILTER_TYPE_CATEGORY = "category"
        const val FILTER_TYPE_AREA = "area"
    }
}
