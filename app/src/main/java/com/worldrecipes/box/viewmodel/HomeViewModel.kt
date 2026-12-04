package com.worldrecipes.box.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.data.model.Recipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val _random = MutableStateFlow<List<Recipe>>(RecipeRepository.randomDishes(10))
    val random: StateFlow<List<Recipe>> = _random.asStateFlow()

    init {
        viewModelScope.launch {
            _random.value = RecipeRepository.loadRandomDishes(10)
        }
    }
}
