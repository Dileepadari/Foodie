 
package com.example.foodie.presentation.cart

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodie.domain.repository.UserDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val userDataRepository: UserDataRepository
) : ViewModel() {

    private val _cartState = mutableStateOf(
        CartState()
    )

    val cartState: State<CartState> = _cartState

    val deliveryRestaurant = mutableStateOf<com.example.foodie.domain.model.Restaurant?>(null)

    init {
        fetchCart()
        viewModelScope.launch {
            userDataRepository.getDeliveryRestaurant().collect {
                deliveryRestaurant.value = it
            }
        }
    }

    private fun fetchCart() {
        viewModelScope.launch {
            userDataRepository.getCartItems().collect {
                _cartState.value = cartState.value.copy(
                    list = it.toMutableList()
                )
            }
        }
    }

    fun updateQuantity(item: com.example.foodie.domain.model.CartItem, delta: Int) {
        viewModelScope.launch {
            userDataRepository.updateQuantity(item, delta)
            fetchCart()
        }
    }

    fun checkout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            userDataRepository.checkout()
            onSuccess()
        }
    }

}