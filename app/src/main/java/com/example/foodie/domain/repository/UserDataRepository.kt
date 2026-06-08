 
package com.example.foodie.domain.repository

import com.example.foodie.domain.model.CartItem
import com.example.foodie.domain.model.Restaurant
import kotlinx.coroutines.flow.Flow

interface UserDataRepository {
    suspend fun setRestaurant(restaurant: Restaurant)
    suspend fun getSavedRestaurant(): Flow<Restaurant>
    suspend fun getMenuItems(): Flow<List<CartItem>>
    suspend fun getLikedRestaurants(): Flow<List<Restaurant>>
    suspend fun isRestaurantLiked(restaurant: Restaurant): Flow<Boolean>
    suspend fun getCartItems(): Flow<List<CartItem>>
    suspend fun updateQuantity(cartItem: CartItem, delta: Int)
    suspend fun getDeliveryRestaurant(): Flow<Restaurant?>
    suspend fun checkout()
    suspend fun getHistory(): Flow<List<List<CartItem>>>
    suspend fun reorder(items: List<CartItem>)
}