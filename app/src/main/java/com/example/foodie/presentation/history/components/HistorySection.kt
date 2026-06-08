 
package com.example.foodie.presentation.history.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodie.R

@Composable
fun HistorySection(
    orderHistory: List<List<com.example.foodie.domain.model.CartItem>>,
    onReorder: (List<com.example.foodie.domain.model.CartItem>) -> Unit
) {
    if (orderHistory.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "No past orders", color = Color.Gray)
        }
        return
    }

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(orderHistory.size) { index ->
            val order = orderHistory[index]
            val total = order.sumOf { it.menuItem.price * it.noOfItems }
            val itemsDesc = order.joinToString(", ") { "${it.menuItem.dish} (${it.noOfItems})" }

            Card(
                elevation = 8.dp,
                modifier = Modifier.padding(bottom = 16.dp).fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Order #${index + 1}", fontWeight = FontWeight.Bold)
                            Text(
                                text = "Delivered",
                                modifier = Modifier.alpha(0.5f),
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                        ) {
                            Text(text = "$$total")
                        }
                    }
                    Divider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(0.dp, 8.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text(text = itemsDesc, maxLines = 2)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row {
                            Button(onClick = { onReorder(order) }) {
                                Text(text = "Reorder")
                            }
                        }
                    }
                }
            }
        }
    }
}
