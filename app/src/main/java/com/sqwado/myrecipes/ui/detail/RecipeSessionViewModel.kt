package com.sqwado.myrecipes.ui.detail

import androidx.lifecycle.ViewModel
import com.sqwado.myrecipes.data.model.MealDetail

/** Cache léger pour éviter le flash / reload au retour du mode cuisine. */
class RecipeSessionViewModel : ViewModel() {
    var mealId: String? = null
        private set
    var meal: MealDetail? = null
        private set

    fun put(meal: MealDetail) {
        mealId = meal.id
        this.meal = meal
    }

    fun getIfMatch(id: String): MealDetail? =
        meal?.takeIf { mealId == id }

    fun clear() {
        mealId = null
        meal = null
    }
}
