 
package com.example.foodie.data.repository

import com.example.foodie.data.data_source.cartList
import com.example.foodie.data.data_source.favouriteList
import com.example.foodie.domain.model.CartItem
import com.example.foodie.domain.model.Restaurant
import com.example.foodie.domain.repository.UserDataRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow



class UserDataRepositoryImpl : UserDataRepository {

    private val menuList = mutableSetOf<CartItem>()
    private val cartListItems = cartList.toMutableList()
    private var currentRestaurant: Restaurant? = null


    override suspend fun setRestaurant(restaurant: Restaurant) {
        currentRestaurant = restaurant
        restaurant.menu.forEach {
            menuList.add(CartItem(it, 0))
        }
    }

    override suspend fun getSavedRestaurant(): Flow<Restaurant> = flow {
        if (currentRestaurant != null) {
            emit(currentRestaurant!!)
        }
    }

    override suspend fun getMenuItems(): Flow<List<CartItem>> = flow {
        emit(menuList.toMutableList())
    }

    var list = favouriteList.toMutableList()


    override suspend fun getLikedRestaurants(): Flow<List<Restaurant>> = flow {
        emit(list)
    }

    override suspend fun isRestaurantLiked(restaurant: Restaurant): Flow<Boolean> = flow {
        emit(list.contains(restaurant))
    }

    override suspend fun getCartItems(): Flow<List<CartItem>> = flow {
        emit(cartListItems.toList())
    }

    override suspend fun updateQuantity(cartItem: CartItem, delta: Int) {
        val index = cartListItems.indexOfFirst { it.menuItem == cartItem.menuItem }
        if (index != -1) {
            val item = cartListItems[index]
            val newQuantity = item.noOfItems + delta
            if (newQuantity >= 0) {
                cartListItems[index] = item.copy(noOfItems = newQuantity)
            }
        }
    }

    override suspend fun getDeliveryRestaurant(): Flow<Restaurant?> = flow {
        emit(currentRestaurant)
    }

    private val orderHistory = mutableListOf<List<CartItem>>()

    override suspend fun checkout() {
        if (cartListItems.isNotEmpty()) {
            orderHistory.add(cartListItems.toList())
            cartListItems.clear()
        }
    }

    override suspend fun getHistory(): Flow<List<List<CartItem>>> = flow {
        emit(orderHistory.toList())
    }

    override suspend fun reorder(items: List<CartItem>) {
        cartListItems.clear()
        cartListItems.addAll(items)
    }
}