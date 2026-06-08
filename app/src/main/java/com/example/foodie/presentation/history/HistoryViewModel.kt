 
package com.example.foodie.presentation.history

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodie.domain.model.Restaurant
import com.example.foodie.domain.repository.UserDataRepository
import com.example.foodie.presentation.home.HomeScreenEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val userDataRepository: UserDataRepository
) : ViewModel() {

    private val _likedRestaurants = mutableStateOf(HistoryState())
    val likedRestaurants: State<HistoryState> = _likedRestaurants

    val orderHistory = mutableStateOf<List<List<com.example.foodie.domain.model.CartItem>>>(emptyList())

    init {
        viewModelScope.launch {
            userDataRepository.getLikedRestaurants().collect {
                _likedRestaurants.value = likedRestaurants.value.copy(
                    likedRestaurantList = it
                )
            }
        }
        viewModelScope.launch {
            userDataRepository.getHistory().collect {
                orderHistory.value = it
            }
        }
    }

    fun onEvent(event: HistoryEvent) {
        when (event) {
            is HistoryEvent.SelectRestaurant -> {
                viewModelScope.launch {
                    userDataRepository.setRestaurant(event.restaurant)
                    event.onClick()
                }
            }
        }
    }

    fun reorder(items: List<com.example.foodie.domain.model.CartItem>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            userDataRepository.reorder(items)
            onSuccess()
        }
    }

}