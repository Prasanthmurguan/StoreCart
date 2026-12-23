
package com.storecart.android.feature.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.storecart.android.feature.products.QuantitySelector
import com.storecart.android.R
import kotlinx.coroutines.delay

private val CartGreen = Color(0xFFE53935)
private val CartInk = Color(0xFF171717)
private val CartMuted = Color(0xFF858585)

@Composable
fun CartScreen(
    viewModel: CartViewModel,
    onContinueShopping: () -> Unit,
    onCheckout: () -> Unit = onContinueShopping
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(2400)
            viewModel.clearMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFBFBFD))
            .padding(horizontal = 18.dp)
    ) {

        Text(
            "My Cart",
            modifier = Modifier.padding(top = 22.dp, bottom = 4.dp),
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = CartInk
        )

        Text(
            "${state.itemCount} item${if (state.itemCount == 1) "" else "s"}",
            color = CartMuted
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val allSelected = state.items.isNotEmpty() &&
                    state.selectedProductIds.size == state.items.size

            Checkbox(
                checked = allSelected,
                onCheckedChange = viewModel::selectAll
            )

            Text(
                if (allSelected) "Deselect all" else "Select all",
                color = CartInk
            )

            Spacer(Modifier.weight(1f))

            Text(
                "${state.selectedProductIds.size} selected",
                color = CartMuted,
                fontSize = 12.sp
            )
        }

        if (state.message != null) {
            Text(
                state.message.orEmpty(),
                modifier = Modifier.padding(top = 8.dp),
                color = CartGreen,
                fontSize = 13.sp
            )
        }

        if (state.items.isEmpty()) {

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(R.drawable.empty_cart),
                        contentDescription = "Empty shopping cart",
                        modifier = Modifier.size(176.dp)
                    )

                    Text(
                        "Your cart is empty",
                        color = CartInk,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        "Find something you love and it will be waiting here.",
                        color = CartMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Button(
                        onClick = onContinueShopping,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CartGreen
                        )
                    ) {
                        Text("Continue shopping")
                    }
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                items(state.items, key = { it.productId }) { item ->

                    // Cart item container
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        // Product information
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Checkbox(
                                checked = item.productId in state.selectedProductIds,
                                onCheckedChange = {
                                    viewModel.toggleSelected(item.productId)
                                },
                                modifier = Modifier.size(32.dp)
                            )

                            AsyncImage(
                                model = item.thumbnail,
                                contentDescription = item.title,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFECEFEA))
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {

                                Text(
                                    item.title,
                                    color = CartInk,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    lineHeight = 20.sp
                                )

                                Text(
                                    "$${"%.2f".format(item.unitPrice)} each",
                                    color = CartMuted,
                                    fontSize = 13.sp
                                )

                                Text(
                                    "Line total: $${"%.2f".format(item.unitPrice * item.quantity)}",
                                    color = CartGreen,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        // Quantity and remove controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Spacer(Modifier.weight(1f))

                            QuantitySelector(
                                quantity = item.quantity,
                                stock = item.stock,
                                onDecrease = {
                                    viewModel.setQuantity(
                                        item.productId,
                                        item.quantity - 1
                                    )
                                },
                                onIncrease = {
                                    viewModel.setQuantity(
                                        item.productId,
                                        item.quantity + 1
                                    )
                                }
                            )

                            TextButton(
                                onClick = {
                                    viewModel.remove(item.productId)
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(
                                    "Remove",
                                    color = CartGreen
                                )
                            }
                        }
                    }
                }
            }

            val selectedItems = state.items.filter {
                it.productId in state.selectedProductIds
            }

            val selectedTotal = selectedItems.sumOf {
                it.unitPrice * it.quantity
            }

            // Cart summary and checkout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Subtotal (${selectedItems.sumOf { it.quantity }} items)",
                        color = CartMuted
                    )

                    Text(
                        "$${"%.2f".format(selectedTotal)}",
                        color = CartInk,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Total",
                        color = CartInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Text(
                        "$${"%.2f".format(selectedTotal)}",
                        color = CartGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                Button(
                    onClick = onCheckout,
                    enabled = selectedItems.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CartGreen
                    )
                ) {
                    Text("Proceed to Checkout")
                }
            }
        }
    }
}
