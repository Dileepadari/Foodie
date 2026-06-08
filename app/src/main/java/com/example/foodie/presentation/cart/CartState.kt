 
package com.example.foodie.presentation.cart

import com.example.foodie.domain.model.CartItem
import com.example.foodie.domain.model.MenuItem
import com.example.foodie.domain.model.Restaurant

data class CartState(
    val list: MutableList<CartItem> = mutableListOf()
)


