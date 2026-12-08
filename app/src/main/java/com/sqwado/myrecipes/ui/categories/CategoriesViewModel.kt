package com.sqwado.myrecipes.ui.categories

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sqwado.myrecipes.MyRecipesApp
import com.sqwado.myrecipes.data.MealsRepository
import com.sqwado.myrecipes.data.model.Category
import com.sqwado.myrecipes.ui.common.LoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CategoriesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MealsRepository =
        (application as MyRecipesApp).mealsRepository

    private val _state = MutableStateFlow<LoadState<List<Category>>>(LoadState.Idle)
    val state: StateFlow<LoadState<List<Category>>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = LoadState.Loading
            _state.value = runCatching { repository.getCategories() }
                .fold(
                    onSuccess = { categories ->
                        if (categories.isEmpty()) LoadState.Empty else LoadState.Success(categories)
                    },
                    onFailure = { LoadState.Error },
                )
        }
    }
}
