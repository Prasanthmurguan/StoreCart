package com.storecart.android.feature.checkout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.storecart.android.domain.model.CartItem
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import coil.compose.AsyncImage
import com.storecart.android.ui.components.StoreCartScreenHeader

@Composable
fun CheckoutScreen(
    username: String,
    items: List<CartItem>,
    total: Double,
    ordersViewModel: OrdersViewModel,
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
    onPlaced: (String) -> Unit
) {
    var address by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var placing by remember { mutableStateOf(false) }
    var placementError by remember { mutableStateOf<String?>(null) }
    var orderId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    if (orderId != null) {
        var shown by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { shown = true }
        Column(Modifier.fillMaxSize().background(Color(0xFFFBFBFD)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            AnimatedVisibility(shown, enter = fadeIn() + scaleIn()) { Text("\u2713", color = Color(0xFFE53935), fontSize = 76.sp, fontWeight = FontWeight.Bold) }
            Text("Order Placed Successfully", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Order ${orderId}", modifier = Modifier.fillMaxWidth().padding(top = 8.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Your items are confirmed. Thank you for shopping with StoreCart.", modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Button(onClick = { onPlaced(orderId!!) }, modifier = Modifier.fillMaxWidth()) { Text("View your orders") }
            TextButton(onClick = { onPlaced("") }) { Text("Return to Home") }
        }
        return
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFFBFBFD)).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        IconButton(onClick = onBack) { Text("\u2039", fontSize = 30.sp, color = Color(0xFFE53935)) }
        Text("Checkout", fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Delivery address", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = address,
            onValueChange = { address = it; submitted = false },
            modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp)), minLines = 4, maxLines = 6,
            label = { Text("Complete address") }, placeholder = { Text("House, street, city, state and PIN code") },
            supportingText = { if (address.isBlank()) Text("Delivery address is required", color = MaterialTheme.colorScheme.error) },
            isError = address.isBlank(), shape = RoundedCornerShape(14.dp)
        )
        Text("Order summary - ${items.sumOf { it.quantity }} items", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        items.forEach { item ->
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp), color = Color.White) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(item.thumbnail, contentDescription = item.title, modifier = Modifier.size(46.dp).clip(RoundedCornerShape(10.dp)))
                    Text("${item.title} x ${item.quantity}", modifier = Modifier.weight(1f), maxLines = 2)
                    Text("$${"%.2f".format(item.unitPrice * item.quantity)}", fontWeight = FontWeight.Medium)
                }
            }
        }
        HorizontalDivider()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Subtotal"); Text("$${"%.2f".format(total)}", fontWeight = FontWeight.SemiBold) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Shipping"); Text("Free", color = Color(0xFF39835A), fontWeight = FontWeight.SemiBold) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Total", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text("$${"%.2f".format(total)}", color = Color(0xFFE53935), fontWeight = FontWeight.Bold, fontSize = 18.sp) }
        placementError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                submitted = true
                if (address.isNotBlank() && !placing && items.isNotEmpty()) {
                    placing = true
                    placementError = null
                    scope.launch {
                        try {
                            val placedOrder = ordersViewModel.place(username, address, items, total)
                            orderId = placedOrder.orderId
                            onSaved(placedOrder.orderId)
                        }
                        catch (_: Exception) { placementError = "Couldn't place the order. Please try again." }
                        finally { placing = false }
                    }
                }
            },
            enabled = address.isNotBlank() && !placing && items.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
        ) { if (placing) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp) else Text("Place Order") }
    }
}

@Composable
fun OrdersScreen(ordersViewModel: OrdersViewModel, username: String, onBack: () -> Unit, onOrder: (String) -> Unit) {
    val state by ordersViewModel.state.collectAsState()
    LaunchedEffect(username) { ordersViewModel.observe(username) }
    Column(Modifier.fillMaxSize().background(Color(0xFFFBFBFD)).padding(horizontal = 18.dp)) {
        StoreCartScreenHeader("Your Orders", onBack, Modifier.padding(bottom = 14.dp))
        when {
            state.error != null -> Text(state.error.orEmpty())
            state.orders.isEmpty() -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("No orders yet", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text("Your completed orders will appear here.")
            }
            else -> androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.orders.size) { index ->
                    val order = state.orders[index]
                    ElevatedCard(onClick = { onOrder(order.orderId) }, modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = Color.White)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Order #${order.orderId}", fontWeight = FontWeight.Bold)
                                Surface(shape = RoundedCornerShape(50), color = Color(0xFFE7F4EB)) {
                                    Text(order.status, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = Color(0xFF39835A), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Text(DateFormat.getDateTimeInstance().format(Date(order.createdAt)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OrderStatusTimeline(order.status)
                            Text(order.items.joinToString { it.title }, maxLines = 2)
                            order.items.firstOrNull()?.let { first ->
                                AsyncImage(first.thumbnail, contentDescription = first.title, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${order.quantity} items - ${order.status}")
                                Text("$${"%.2f".format(order.subtotal)}", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(onClick = { onOrder(order.orderId) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                Text("Order Details", color = Color(0xFFE53935))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderStatusTimeline(status: String) {
    val steps = listOf("Placed", "Confirmed", "Shipped", "Delivered")
    val activeStep = steps.indexOfFirst { status.contains(it, ignoreCase = true) }.coerceAtLeast(0)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        steps.forEachIndexed { index, step ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(shape = RoundedCornerShape(50), color = if (index <= activeStep) Color(0xFFE53935) else Color(0xFFE3E3E3), modifier = Modifier.size(12.dp)) {}
                Text(step, color = if (index == activeStep) Color(0xFF171717) else Color(0xFF777777), fontSize = 10.sp, fontWeight = if (index == activeStep) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}

@Composable
fun OrderDetailsScreen(order: com.storecart.android.domain.model.Order?, loading: Boolean, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFFFBFBFD)).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        IconButton(onClick = onBack) { Text("\u2039", fontSize = 30.sp, color = Color(0xFFE53935)) }
        if (loading) CircularProgressIndicator() else if (order == null) Text("Order not found") else {
            Text("Order Details", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(order.orderId, fontWeight = FontWeight.SemiBold)
            Text(DateFormat.getDateTimeInstance().format(Date(order.createdAt)))
            Text("Status: ${order.status}")
            HorizontalDivider()
            order.items.forEach { item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(item.thumbnail, contentDescription = item.title, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)))
                    Text("${item.title}\n$${"%.2f".format(item.unitPrice)} x ${item.quantity}", modifier = Modifier.weight(1f))
                    Text("$${"%.2f".format(item.unitPrice * item.quantity)}")
                }
            }
            HorizontalDivider()
            Text("Delivery address", fontWeight = FontWeight.Bold)
            Text(order.address)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Subtotal"); Text("$${"%.2f".format(order.subtotal)}") }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Shipping"); Text("Free") }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Total", fontWeight = FontWeight.Bold); Text("$${"%.2f".format(order.subtotal)}", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun PolicyScreen(title: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StoreCartScreenHeader(title, onBack)
        Text("StoreCart", fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
        if (title == "Privacy Policy") {
            Text("1. Information we collect", fontWeight = FontWeight.Bold); Text("StoreCart stores the account and delivery information you provide, including username, contact details, profile information, cart contents, and order details, to provide shopping services.")
            Text("2. How information is used", fontWeight = FontWeight.Bold); Text("Your information is used to manage your account, process orders, deliver purchases, and provide customer support.")
            Text("3. Local storage", fontWeight = FontWeight.Bold); Text("Account, session, cart, profile, and order information may be stored locally on your device. Profile images are kept on the device.")
        } else {
            Text("By using StoreCart, you agree to use the application lawfully and to provide accurate account and delivery information.")
            Text("Orders are subject to product availability and confirmation. Prices and order totals are shown in the application at checkout.")
        }
    }
}
