 
package com.example.foodie.presentation.history

import com.example.foodie.domain.model.Restaurant

data class HistoryState(
    val likedRestaurantList: List<Restaurant> = emptyList(),
)
