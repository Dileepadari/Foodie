 
package com.example.foodie.presentation.home

import com.example.foodie.domain.model.Restaurant

sealed class HomeScreenEvent {
    data class SelectRestaurant(
        val restaurant: Restaurant,
        val onClick: () -> Unit
    ) : HomeScreenEvent()

    data class UpdateSearchQuery(val query: String) : HomeScreenEvent()
}