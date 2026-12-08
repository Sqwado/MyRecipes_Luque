package com.sqwado.myrecipes.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sqwado.myrecipes.MyRecipesApp
import com.sqwado.myrecipes.data.MealsRepository
import com.sqwado.myrecipes.data.model.MealDetail
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

sealed class SurpriseEvent {
    data class Open(val meal: MealDetail) : SurpriseEvent()
    data object Error : SurpriseEvent()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MealsRepository =
        (application as MyRecipesApp).mealsRepository

    private val _surpriseEvents = MutableSharedFlow<SurpriseEvent>(extraBufferCapacity = 1)
    val surpriseEvents: SharedFlow<SurpriseEvent> = _surpriseEvents.asSharedFlow()

    fun loadSurprise() {
        viewModelScope.launch {
            val event = runCatching { repository.getRandomMeal() }
                .fold(
                    onSuccess = { meal ->
                        if (meal == null) SurpriseEvent.Error else SurpriseEvent.Open(meal)
                    },
                    onFailure = { SurpriseEvent.Error },
                )
            _surpriseEvents.emit(event)
        }
    }
}
