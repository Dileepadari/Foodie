 
package com.example.foodie.presentation.home

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodie.data.repository.Results
import com.example.foodie.domain.repository.HomeRepository
import com.example.foodie.domain.repository.UserDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.foodie.domain.repository.LoginRepository

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HomeRepository,
    private val userDataRepository: UserDataRepository,
    private val loginRepository: LoginRepository
) : ViewModel() {

    private val _homeScreenState = mutableStateOf(
        HomeScreenState()
    )
    val homeScreenState: State<HomeScreenState> = _homeScreenState

    private val originalRestaurantList = mutableListOf<com.example.foodie.domain.model.Restaurant>()
    val searchQuery = mutableStateOf("")
    val userName = mutableStateOf("Dileepadari")

    init {
        viewModelScope.launch {
            loginRepository.userName.collect { name ->
                if (!name.isNullOrEmpty()) userName.value = name
            }
        }
        viewModelScope.launch {
            when (val result = repository.getAds()) {
                is Results.Success -> _homeScreenState.value = homeScreenState.value.copy(
                    adsList = result.data
                )
                is Results.Error -> {
                }
            }

            when (val result = repository.getFoodItems()) {
                is Results.Success -> _homeScreenState.value = homeScreenState.value.copy(
                    foodList = result.data
                )
                is Results.Error -> {

                }
            }

            when (val result = repository.getRestaurants()) {
                is Results.Success -> {
                    originalRestaurantList.addAll(result.data)
                    _homeScreenState.value = homeScreenState.value.copy(
                        restaurantList = result.data,
                    )
                }
                is Results.Error -> {

                }
            }

            userDataRepository.getLikedRestaurants().collect {
                _homeScreenState.value = homeScreenState.value.copy(
                    likedRestaurantList = it
                )

            }

        }


    }

    fun onEvent(event: HomeScreenEvent) {
        when (event) {
            is HomeScreenEvent.SelectRestaurant -> {
                viewModelScope.launch {
                    userDataRepository.setRestaurant(event.restaurant)
                    event.onClick()
                }
            }
            is HomeScreenEvent.UpdateSearchQuery -> {
                searchQuery.value = event.query
                val filtered = if (event.query.isBlank()) {
                    originalRestaurantList
                } else {
                    originalRestaurantList.filter {
                        it.name.contains(event.query, ignoreCase = true) || 
                        it.variety.contains(event.query, ignoreCase = true)
                    }
                }
                _homeScreenState.value = homeScreenState.value.copy(
                    restaurantList = filtered
                )
            }
        }
    }


}