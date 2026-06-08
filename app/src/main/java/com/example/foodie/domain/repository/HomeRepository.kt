 
package com.example.foodie.domain.repository

import com.example.foodie.data.repository.Results
import com.example.foodie.domain.model.Advertisement
import com.example.foodie.domain.model.FoodItem
import com.example.foodie.domain.model.Restaurant

interface HomeRepository {

    suspend fun getRestaurants() : Results<List<Restaurant>>
    suspend fun getAds(): Results<List<Advertisement>>
    suspend fun getFoodItems():Results<List<FoodItem>>
    fun getRestaurantFromName(name: String): Restaurant?
    
}