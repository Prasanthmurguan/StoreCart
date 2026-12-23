package com.storecart.android.feature.products

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.storecart.android.domain.model.Product
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

private val StoreGreen = Color(0xFFE53935)
private val StoreInk = Color(0xFF171717)
private val StoreMuted = Color(0xFF858585)
private val StorePaper = Color(0xFFFBFBFD)
private val StoreBlush = Color(0xFFFFE9E7)

@Composable
fun ProductCatalogScreen(
    viewModel: ProductCatalogViewModel,
    searchMode: Boolean = false,
    welcomeName: String = "",
    welcomeImage: String = "",
    onProductClick: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
    onSearchClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddedDialog by remember { mutableStateOf(false) }
    val addProduct: (Product) -> Unit = { product -> onAddToCart(product); showAddedDialog = true }
    val bannerState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val promotions = listOf("WINTER MEGA SALE" to "Up to 50% off", "Fresh arrivals" to "New styles, just for you", "Everyday essentials" to "Save on daily favorites", "Tech favorites" to "Discover your next upgrade", "Free delivery" to "On orders over $50")
    LaunchedEffect(searchMode) {
        if (!searchMode) while (true) {
            delay(3500)
            bannerState.animateScrollToItem((bannerState.firstVisibleItemIndex + 1) % promotions.size)
        }
    }
    if (searchMode) {
        Column(Modifier.fillMaxSize().background(StorePaper).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Find your next favorite", modifier = Modifier.padding(top = 8.dp), color = StoreInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = state.query, onValueChange = viewModel::onQueryChanged, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp), placeholder = { Text("Search products") })
            when {
                state.isLoading && state.products.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = StoreGreen) }
                state.errorMessage != null && state.products.isEmpty() -> Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Text(state.errorMessage.orEmpty(), color = StoreMuted); Button(onClick = viewModel::retry) { Text("Try again") } }
                state.products.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Text("No products found", color = StoreMuted) }
                else -> LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(state.products, key = { it.id }) { product -> ProductCard(product, { onProductClick(product.id) }, { addProduct(product) }) }
                }
            }
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().background(StorePaper), state = rememberLazyListState(), contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Welcome, ${welcomeName.ifBlank { "there" }} \uD83D\uDC4B", modifier = Modifier.weight(1f), color = StoreInk, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(50)).background(Color(0xFFE4E6E8)), contentAlignment = Alignment.Center) {
                            if (welcomeImage.isNotBlank()) AsyncImage(welcomeImage, contentDescription = "Profile photo", contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(50)))
                            else Text(welcomeName.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("").ifBlank { "U" }.uppercase(), color = StoreInk, fontWeight = FontWeight.Bold)
                        }
                        NotificationBell(onNotificationsClick)
                    }
                }
            }
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LazyRow(state = bannerState, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(promotions.size) { index ->
                            val promo = promotions[index]
                            val colors = listOf(StoreBlush, Color(0xFFE4F3EB), Color(0xFFFFF1D8), Color(0xFFE9E8FF), Color(0xFFE4F3F7))
                            Surface(shape = RoundedCornerShape(24.dp), color = colors[index], modifier = Modifier.fillParentMaxWidth()) {
                                Row(Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(24.dp)).background(Brush.horizontalGradient(listOf(Color(0xFFFFF3F1), Color(0xFFE8C4C6)))).padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text(promo.first, color = StoreGreen, fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2)
                                        Text(promo.second, color = StoreInk, fontSize = 13.sp)
                                        Surface(shape = RoundedCornerShape(50), color = StoreGreen, modifier = Modifier.padding(top = 8.dp).clickable(onClick = onSearchClick)) { Text("Shop now \u2192", modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                                    }
                                    if (state.products.isNotEmpty()) AsyncImage(model = (state.products.firstOrNull { it.title.contains("mascara", true) || it.title.contains("lash", true) } ?: state.products[index % state.products.size]).thumbnail, contentDescription = "${promo.first} promotion", contentScale = androidx.compose.ui.layout.ContentScale.Fit, modifier = Modifier.size(112.dp).clip(RoundedCornerShape(18.dp)).background(Color.White))
                                    else Text("\u2744", fontSize = 42.sp, color = Color.White)
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        promotions.indices.forEach { index ->
                            val active = bannerState.firstVisibleItemIndex == index
                            Box(Modifier.padding(horizontal = 3.dp).size(if (active) 16.dp else 6.dp, 6.dp).clip(RoundedCornerShape(10.dp)).background(if (active) StoreGreen else Color(0xFFD7D7D7)).clickable { scope.launch { bannerState.animateScrollToItem(index) } })
                        }
                    }
                }
            }
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Shop by Category", color = StoreInk, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { CategoryChip("\uD83D\uDC84 Beauty", state.selectedCategory == null, onClick = { viewModel.onCategorySelected(null) }) }
                        items(state.categories.size) { index ->
                            val category = state.categories[index]
                            val label = when { category.name.contains("fragrance", true) -> "\uD83E\uDDF4 Fragrances"; category.name.contains("furniture", true) -> "\uD83D\uDECB Furniture"; category.name.contains("grocer", true) -> "\uD83D\uDED2 Groceries"; category.name.contains("beauty", true) -> "\uD83D\uDC84 Beauty"; else -> category.name }
                            CategoryChip(label, state.selectedCategory == category.slug, onClick = { viewModel.onCategorySelected(category) })
                        }
                    }
                }
            }
            item { Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Trending Products", color = StoreInk, fontWeight = FontWeight.Bold, fontSize = 21.sp); Text("See all", color = StoreGreen, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onSearchClick)) } }
            when {
                state.isLoading && state.products.isEmpty() -> item { Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = StoreGreen) } }
                state.errorMessage != null && state.products.isEmpty() -> item { Column(Modifier.fillMaxWidth().height(220.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Text(state.errorMessage.orEmpty(), color = StoreMuted); Button(onClick = viewModel::retry) { Text("Try again") } } }
                state.products.isEmpty() -> item { Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) { Text("No products found", color = StoreMuted) } }
                else -> {
                    if (state.isLoading) item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { CircularProgressIndicator(Modifier.size(22.dp), color = StoreGreen, strokeWidth = 2.dp) } }
                    items(state.products.chunked(2), key = { row -> row.first().id }) { row ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                            ProductCard(row[0], { onProductClick(row[0].id) }, { addProduct(row[0]) }, Modifier.weight(1f))
                            if (row.size > 1) ProductCard(row[1], { onProductClick(row[1].id) }, { addProduct(row[1]) }, Modifier.weight(1f)) else Spacer(Modifier.weight(1f))
                        }
                    }
                }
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
private fun NotificationBell(onClick: () -> Unit) {
    Box(Modifier.size(32.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(25.dp)) {
            val sw = 2.dp.toPx()
            val bell = Path().apply {
                moveTo(size.width * .2f, size.height * .72f)
                cubicTo(size.width * .31f, size.height * .61f, size.width * .3f, size.height * .48f, size.width * .34f, size.height * .34f)
                cubicTo(size.width * .4f, size.height * .13f, size.width * .61f, size.height * .13f, size.width * .67f, size.height * .34f)
                cubicTo(size.width * .71f, size.height * .48f, size.width * .69f, size.height * .61f, size.width * .8f, size.height * .72f)
                close()
            }
            drawPath(bell, StoreInk, style = Stroke(sw, cap = StrokeCap.Round))
            drawLine(StoreInk, Offset(size.width * .18f, size.height * .74f), Offset(size.width * .82f, size.height * .74f), sw, cap = StrokeCap.Round)
            drawArc(StoreInk, 20f, 140f, false, Offset(size.width * .39f, size.height * .68f), androidx.compose.ui.geometry.Size(size.width * .22f, size.height * .2f), style = Stroke(sw, cap = StrokeCap.Round))
        }
        Box(Modifier.align(Alignment.TopEnd).size(9.dp).clip(RoundedCornerShape(50)).background(StoreGreen))
    }
}

@Composable
private fun SearchGlyph() {
    Canvas(Modifier.size(22.dp)) {
        val sw = 2.dp.toPx()
        drawCircle(StoreMuted, size.minDimension * .32f, Offset(size.width * .42f, size.height * .4f), style = Stroke(sw))
        drawLine(StoreMuted, Offset(size.width * .63f, size.height * .62f), Offset(size.width * .91f, size.height * .9f), sw, cap = StrokeCap.Round)
    }
}

@Composable
private fun FilterGlyph() {
    Canvas(Modifier.size(24.dp)) {
        val sw = 1.8.dp.toPx()
        val ys = listOf(.25f, .5f, .75f)
        val knobs = listOf(.38f, .67f, .45f)
        ys.forEachIndexed { index, y ->
            drawLine(StoreMuted, Offset(size.width * .12f, size.height * y), Offset(size.width * .88f, size.height * y), sw, cap = StrokeCap.Round)
            drawCircle(Color.White, size.width * .1f, Offset(size.width * knobs[index], size.height * y))
            drawCircle(StoreMuted, size.width * .1f, Offset(size.width * knobs[index], size.height * y), style = Stroke(sw))
        }
    }
}

@Composable
private fun CategoryChip(name: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = if (selected) StoreBlush else Color.White, border = BorderStroke(1.5.dp, if (selected) StoreGreen else Color(0xFFE2E0DE))
    ) {
        Text(
            text = name.replaceFirstChar { it.uppercase() },
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
            color = if (selected) StoreGreen else StoreInk,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun ProductCard(product: Product, onClick: () -> Unit, onAddToCart: () -> Unit, cardModifier: Modifier = Modifier) {
    Column(
        modifier = cardModifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(19.dp)).clip(RoundedCornerShape(19.dp)).background(Color.White).clickable(onClick = onClick).padding(11.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AsyncImage(
            model = product.thumbnail,
            contentDescription = product.title,
            modifier = Modifier.fillMaxWidth().height(138.dp).clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFECEFEA))
        )
        Text(
            text = product.title,
            color = StoreInk,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("\$${"%.2f".format(product.price)}", color = StoreGreen, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("\u2605", color = Color(0xFFFFC542), fontSize = 13.sp)
                Text("${"%.1f".format(product.rating)} (${product.reviews.size})", color = Color(0xFF777777), fontSize = 11.sp)
            }
        }
        Button(
            onClick = onAddToCart,
            enabled = product.stock > 0,
            modifier = Modifier.fillMaxWidth().height(42.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = StoreGreen)
        ) {
            Text(if (product.stock > 0) "\uD83D\uDED2  Add to cart" else "Out of stock", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
