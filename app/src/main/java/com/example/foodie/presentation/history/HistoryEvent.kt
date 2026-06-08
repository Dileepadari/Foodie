 
package com.example.foodie.presentation.history

import com.example.foodie.domain.model.Restaurant

sealed class HistoryEvent {
    data class SelectRestaurant(val restaurant: Restaurant, val onClick: () -> Unit) :
        HistoryEvent()
}