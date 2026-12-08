package com.sqwado.myrecipes.ui.areas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sqwado.myrecipes.MyRecipesApp
import com.sqwado.myrecipes.data.MealsRepository
import com.sqwado.myrecipes.data.model.Area
import com.sqwado.myrecipes.ui.common.LoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AreasViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MealsRepository =
        (application as MyRecipesApp).mealsRepository

    private val _state = MutableStateFlow<LoadState<List<Area>>>(LoadState.Idle)
    val state: StateFlow<LoadState<List<Area>>> = _state.asStateFlow()

    init {
        load()
    }

    fun load(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _state.value = LoadState.Loading
            _state.value = runCatching { repository.getAreas(forceRefresh = forceRefresh) }
                .fold(
                    onSuccess = { areas ->
                        if (areas.isEmpty()) LoadState.Empty else LoadState.Success(areas)
                    },
                    onFailure = { LoadState.Error },
                )
        }
    }
}
