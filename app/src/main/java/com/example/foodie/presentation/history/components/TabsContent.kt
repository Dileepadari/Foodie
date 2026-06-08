 
package com.example.foodie.presentation.history.components

import androidx.compose.runtime.Composable
import com.example.foodie.domain.model.Restaurant
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.PagerState

@ExperimentalPagerApi
@Composable
fun TabsContent(
    pagerState: PagerState,
    list: List<Restaurant>,
    orderHistory: List<List<com.example.foodie.domain.model.CartItem>>,
    onClick: (restaurant: Restaurant) -> Unit,
    onReorder: (List<com.example.foodie.domain.model.CartItem>) -> Unit
) {

    HorizontalPager(count = 2, state = pagerState) { page ->
        when (page) {
            0 -> HistorySection(orderHistory = orderHistory, onReorder = onReorder)
            1 -> FavouritesSection(list = list, onClick)
        }
    }

}
