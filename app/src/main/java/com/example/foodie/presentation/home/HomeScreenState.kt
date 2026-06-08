 
package com.example.foodie.presentation.home

import com.example.foodie.domain.model.Advertisement
import com.example.foodie.domain.model.FoodItem
import com.example.foodie.domain.model.Restaurant

data class HomeScreenState(
    val adsList: List<Advertisement> = emptyList(),
    val foodList: List<FoodItem> = emptyList(),
    val likedRestaurantList : List<Restaurant> = emptyList(),
    val restaurantList : List<Restaurant> = emptyList(),
)
