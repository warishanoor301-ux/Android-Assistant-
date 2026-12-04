package com.worldrecipes.box.viewmodel

import androidx.lifecycle.ViewModel
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.data.model.Recipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

class HomeViewModel : ViewModel() {
    private val _random = MutableStateFlow(RecipeRepository.random(12))
    val random: StateFlow<List<Recipe>> = _random.asStateFlow()

    val dishOfTheDay: Recipe = RecipeRepository.dishOfTheDay(LocalDate.now().toEpochDay())

    fun shuffle() {
        _random.value = RecipeRepository.random(12)
    }
}
