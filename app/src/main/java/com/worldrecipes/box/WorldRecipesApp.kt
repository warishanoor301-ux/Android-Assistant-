package com.worldrecipes.box

import android.app.Application
import com.worldrecipes.box.data.RecipeRepository

class WorldRecipesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        RecipeRepository.init(this)
    }
}
