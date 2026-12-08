package com.sqwado.myrecipes

import android.app.Application
import com.sqwado.myrecipes.data.FavoritesRepository
import com.sqwado.myrecipes.data.MealsRepository
import com.sqwado.myrecipes.data.local.AppDatabase
import com.sqwado.myrecipes.data.remote.MealDbClient

class MyRecipesApp : Application() {

    lateinit var favoritesRepository: FavoritesRepository
        private set

    lateinit var mealsRepository: MealsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        MealDbClient.init(this)
        favoritesRepository = FavoritesRepository(
            AppDatabase.getInstance(this).favoriteDao(),
        )
        mealsRepository = MealsRepository(MealDbClient.api)
    }
}
