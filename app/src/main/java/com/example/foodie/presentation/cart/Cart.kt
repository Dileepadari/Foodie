 package com.example.foodie.presentation.cart

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.foodie.R
import com.example.foodie.data.data_source.menu2
import com.example.foodie.domain.model.Restaurant
import com.example.foodie.presentation.cart.components.BillSection
import com.example.foodie.presentation.cart.components.CouponBar
import com.example.foodie.presentation.cart.components.DeliverySection
import com.example.foodie.presentation.cart.components.ItemSection

@Composable
fun Cart(
    navController: NavHostController,
    viewModel: CartViewModel = hiltViewModel()
) {
    val list by viewModel.cartState


    val context = LocalContext.current as Activity

    context.window.statusBarColor = Color.Gray.toArgb()
    context.window.navigationBarColor = Color.White.toArgb()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(color = androidx.compose.material.MaterialTheme.colors.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(imageVector = Icons.Outlined.Close, contentDescription = stringResource(id = R.string.back))
                }
            }
        }

        item {
            ItemSection(
                list = list.list.filter {
                    it.noOfItems > 0
                },
                onDecreaseClick = { viewModel.updateQuantity(it, -1) },
                onIncreaseClick = { viewModel.updateQuantity(it, 1) },
            )
        }

        item {
            CouponBar()
        }
        item {
            val restaurant = viewModel.deliveryRestaurant.value
            if (restaurant != null) {
                DeliverySection(restaurant)
            } else {
                Text(
                    text = "No delivery restaurant selected",
                    modifier = Modifier.padding(16.dp),
                    color = Color.Gray
                )
            }
        }
        item {
            val itemTotal = list.list.filter { it.noOfItems > 0 }.sumOf { it.noOfItems * it.menuItem.price }
            BillSection(
                itemTotal = itemTotal,
                onCheckout = {
                    viewModel.checkout {
                        navController.popBackStack()
                        android.widget.Toast.makeText(context, "Order placed successfully!", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
}









