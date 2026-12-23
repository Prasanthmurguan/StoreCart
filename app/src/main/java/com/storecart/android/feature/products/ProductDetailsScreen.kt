
package com.storecart.android.feature.products

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.storecart.android.domain.model.Product

private val StoreGreen = Color(0xFFE53935)
private val StoreInk = Color(0xFF171717)
private val StoreMuted = Color(0xFF858585)

@Composable
fun ProductDetailsScreen(
    viewModel: ProductDetailsViewModel,
    onBack: () -> Unit,
    onAddToCart: (Product, Int) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddedDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFBFBFD))
    ) {

        // Top navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Text(
                    "\u2039",
                    fontSize = 30.sp,
                    color = StoreGreen
                )
            }
        }

        // Loading, error and product content
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = StoreGreen)
                }
            }

            state.errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        state.errorMessage.orEmpty(),
                        color = StoreMuted
                    )

                    Button(onClick = viewModel::retry) {
                        Text("Try again")
                    }
                }
            }

            state.product != null -> {
                ProductDetailsContent(
                    product = state.product!!,
                    quantity = state.quantity,
                    onDecrease = viewModel::decreaseQuantity,
                    onIncrease = viewModel::increaseQuantity,
                    onAddToCart = {
                        onAddToCart(state.product!!, state.quantity)
                        showAddedDialog = true
                    }
                )
            }
        }
    }
    if (showAddedDialog) androidx.compose.material3.AlertDialog(
        onDismissRequest = { showAddedDialog = false },
        text = { Text("Added to cart successfully!") },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { showAddedDialog = false }) { Text("OK", color = StoreGreen) } }
    )
}

@Composable
private fun ProductDetailsContent(
    product: Product,
    quantity: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onAddToCart: () -> Unit
) {
    val gallery = (product.images + product.thumbnail).distinct()
    var viewerOpen by remember(product.id) { mutableStateOf(false) }
    var selectedImageIndex by remember(product.id) { mutableStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Product image gallery
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 18.dp)
            ) {
                items(gallery) { image ->
                    AsyncImage(
                        model = image,
                        contentDescription = "${product.title} photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .clickable {
                                selectedImageIndex = gallery.indexOf(image).coerceAtLeast(0)
                                viewerOpen = true
                            }
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFECEFEA))
                    )
                }
            }
        }

        // Product information
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    "${product.category.replaceFirstChar { it.uppercase() }} \u2022 Best Seller",
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFFECEA))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    color = StoreGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    product.title,
                    color = StoreInk,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                // Rating and reviews
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "\u2605 ${"%.1f".format(product.rating)}",
                        color = Color(0xFFE0A821),
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        "${product.reviews.size} reviews",
                        color = StoreMuted,
                        fontSize = 13.sp
                    )
                }

                // Product pricing
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        "$${"%.2f".format(product.price)}",
                        color = StoreGreen,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (
                        product.discountPercentage > 0.0 &&
                        product.discountPercentage < 100.0
                    ) {
                        val originalPrice =
                            product.price /
                                    (1 - product.discountPercentage / 100)

                        Text(
                            "$${"%.2f".format(originalPrice)}",
                            color = StoreMuted,
                            textDecoration = TextDecoration.LineThrough,
                            fontSize = 14.sp
                        )

                        Text(
                            "${product.discountPercentage.toInt()}% off",
                            color = StoreGreen,
                            fontSize = 13.sp
                        )
                    }
                }

                // Stock availability
                Text(
                    if (product.stock > 0) {
                        "In stock \u00B7 ${product.stock} available"
                    } else {
                        "Out of stock"
                    },
                    color = if (product.stock > 0) {
                        StoreGreen
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    fontWeight = FontWeight.Medium
                )

                androidx.compose.material3.HorizontalDivider(
                    color = Color(0xFFE9E8E6)
                )

                // Description
                Text(
                    "Product Description",
                    color = StoreInk,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    product.description,
                    color = StoreMuted,
                    lineHeight = 22.sp
                )
            }
        }

        // Quantity selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Quantity",
                    color = StoreInk,
                    fontWeight = FontWeight.SemiBold
                )

                QuantitySelector(
                    quantity = quantity,
                    stock = product.stock,
                    onDecrease = onDecrease,
                    onIncrease = onIncrease
                )
            }
        }

        // Add to cart button
        item {
            Button(
                onClick = onAddToCart,
                enabled = product.stock > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StoreGreen
                )
            ) {
                Text(
                    if (product.stock > 0) {
                        "Add to Cart"
                    } else {
                        "Unavailable"
                    }
                )
            }
        }

        // Customer reviews
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    "Customer Reviews",
                    color = StoreInk,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                if (product.reviews.isEmpty()) {
                    Text(
                        "No written reviews yet.",
                        color = StoreMuted
                    )
                } else {
                    product.reviews.forEach { review ->

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    review.reviewerName,
                                    color = StoreInk,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    "\u2605 ${review.rating}",
                                    color = Color(0xFFE0A821)
                                )
                            }

                            Text(
                                review.comment,
                                color = StoreMuted
                            )

                            Text(
                                review.date.take(10),
                                color = StoreMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (viewerOpen) {
        Dialog(
            onDismissRequest = { viewerOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(Modifier.fillMaxSize().background(Color(0xFF101010)), contentAlignment = Alignment.Center) {
                if (gallery.size > 1) {
                    AsyncImage(
                        model = gallery[selectedImageIndex],
                        contentDescription = "${product.title}, angle ${selectedImageIndex + 1} of ${gallery.size}",
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(0.78f).pointerInput(product.id, gallery.size) {
                            var dragDistance = 0f
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, amount -> change.consume(); dragDistance += amount },
                                onDragEnd = {
                                    if (dragDistance > 36f) selectedImageIndex = (selectedImageIndex - 1 + gallery.size) % gallery.size
                                    else if (dragDistance < -36f) selectedImageIndex = (selectedImageIndex + 1) % gallery.size
                                    dragDistance = 0f
                                },
                                onDragCancel = { dragDistance = 0f }
                            )
                        }
                    )
                    Text("Swipe to view angles  ·  ${selectedImageIndex + 1}/${gallery.size}", color = Color.White, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 34.dp))
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AsyncImage(model = gallery.firstOrNull(), contentDescription = product.title, modifier = Modifier.fillMaxWidth().fillMaxHeight(0.65f))
                        Text("360° view isn’t available for this product", color = Color.White)
                    }
                }
                Surface(modifier = Modifier.align(Alignment.TopEnd).padding(12.dp), shape = CircleShape, color = Color(0x99000000)) {
                    IconButton(onClick = { viewerOpen = false }) { Text("×", color = Color.White, fontSize = 28.sp) }
                }
            }
        }
    }
}

// Quantity selector
@Composable
fun QuantitySelector(
    quantity: Int,
    stock: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        OutlinedButton(
            onClick = onDecrease,
            enabled = quantity > 1,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(38.dp),
            shape = CircleShape
        ) {
            Text(
                "\u2212",
                fontSize = 18.sp
            )
        }

        Text(
            quantity.toString(),
            color = StoreInk,
            fontWeight = FontWeight.SemiBold
        )

        OutlinedButton(
            onClick = onIncrease,
            enabled = quantity < stock,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(38.dp),
            shape = CircleShape
        ) {
            Text(
                "+",
                fontSize = 18.sp
            )
        }
    }
}
