package com.storecart.android
import androidx.compose.foundation.layout.size
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.storecart.android.feature.auth.AuthViewModel
import com.storecart.android.feature.auth.LoginScreen
import com.storecart.android.feature.auth.RegisterScreen
import com.storecart.android.feature.cart.CartScreen
import com.storecart.android.feature.cart.CartViewModel
import com.storecart.android.feature.checkout.CheckoutScreen
import com.storecart.android.feature.checkout.PolicyScreen
import com.storecart.android.feature.checkout.OrdersScreen
import com.storecart.android.feature.checkout.OrderDetailsScreen
import com.storecart.android.feature.checkout.OrdersViewModel
import com.storecart.android.feature.products.ProductCatalogScreen
import com.storecart.android.feature.products.ProductCatalogViewModel
import com.storecart.android.feature.products.ProductDetailsScreen
import com.storecart.android.feature.products.ProductDetailsViewModel
import com.storecart.android.feature.profile.ProfileScreen
import com.storecart.android.feature.profile.EditProfileScreen
import com.storecart.android.feature.notifications.NotificationsScreen
import com.storecart.android.ui.theme.StoreCartTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StoreCartTheme(dynamicColor = false) {
                StoreCartNavigation()
            }
        }
    }
}

private object StoreCartRoute {
    const val Launch = "launch"
    const val Login = "login"
    const val Register = "register"
    const val Home = "home"
    const val Search = "search"
    const val Cart = "cart"
    const val Profile = "profile"
    const val Notifications = "notifications"
    const val EditProfile = "edit_profile"
    const val Checkout = "checkout"
    const val Privacy = "privacy"
    const val Terms = "terms"
    const val Orders = "orders"
    const val OrderDetails = "order/{orderId}"
    const val ProductDetails = "product/{productId}"
    fun productDetails(productId: Int) = "product/$productId"
}

@Composable
private fun StoreCartNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val cartViewModel: CartViewModel = hiltViewModel()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val cartState by cartViewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val mainRoutes = setOf(StoreCartRoute.Home, StoreCartRoute.Search, StoreCartRoute.Cart, StoreCartRoute.Profile)
    val showBottomBar = currentDestination?.route?.let(mainRoutes::contains) == true

    LaunchedEffect(authState.isCheckingSession) {
        if (!authState.isCheckingSession) {
            val destination = if (authState.session == null) StoreCartRoute.Login else StoreCartRoute.Home
            navController.navigate(destination) {
                popUpTo(StoreCartRoute.Launch) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                StoreCartBottomBar(
                    currentRoute = currentDestination?.route,
                    itemCount = cartState.itemCount,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(StoreCartRoute.Home) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = StoreCartRoute.Launch,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn(tween(180)) + slideInHorizontally(tween(220)) { it / 12 } },
            exitTransition = { fadeOut(tween(140)) + slideOutHorizontally(tween(180)) { -it / 12 } },
            popEnterTransition = { fadeIn(tween(180)) + slideInHorizontally(tween(220)) { -it / 12 } },
            popExitTransition = { fadeOut(tween(140)) + slideOutHorizontally(tween(180)) { it / 12 } }
        ) {
            composable(StoreCartRoute.Launch) {
                val pulse by animateFloatAsState(if (authState.isCheckingSession) 1.08f else 1f, animationSpec = spring(), label = "splashScale")
                Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFFFFF8F7), Color(0xFFFBFBFD)))), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    androidx.compose.foundation.layout.Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                        androidx.compose.foundation.Image(painter = androidx.compose.ui.res.painterResource(R.drawable.ic_store_bag), contentDescription = "StoreCart bag", modifier = Modifier.size(88.dp).scale(pulse))
                        Text("StoreCart", color = Color(0xFFE53935), fontSize = 30.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        Text("Shopping made simple", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.padding(top = 48.dp).size(width = 150.dp, height = 3.dp), color = Color(0xFFE53935), trackColor = Color(0xFFFFD6D2))
                    }
                }
            }
            composable(StoreCartRoute.Login) {
                LoginScreen(
                    viewModel = authViewModel,
                    onRegister = { navController.navigate(StoreCartRoute.Register) },
                    onLoginSuccess = {
                        navController.navigate(StoreCartRoute.Home) {
                            popUpTo(StoreCartRoute.Login) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(StoreCartRoute.Register) {
                RegisterScreen(authViewModel, onBackToLogin = { navController.popBackStack() })
            }
            composable(StoreCartRoute.Home) {
                val catalogViewModel: ProductCatalogViewModel = hiltViewModel()
                ProductCatalogScreen(
                    viewModel = catalogViewModel,
                    welcomeName = authState.session?.username.orEmpty(),
                    welcomeImage = authState.session?.imagePath.orEmpty(),
                    onProductClick = { navController.navigate(StoreCartRoute.productDetails(it)) },
                    onAddToCart = { product -> cartViewModel.add(product) },
                    onSearchClick = { navController.navigate(StoreCartRoute.Search) { launchSingleTop = true } },
                    onNotificationsClick = { navController.navigate(StoreCartRoute.Notifications) { launchSingleTop = true } }
                )
            }
            composable(StoreCartRoute.Notifications) {
                NotificationsScreen(onBack = { navController.popBackStack() })
            }
            composable(StoreCartRoute.Search) {
                val catalogViewModel: ProductCatalogViewModel = hiltViewModel()
                ProductCatalogScreen(
                    viewModel = catalogViewModel,
                    welcomeName = authState.session?.username.orEmpty(),
                    welcomeImage = authState.session?.imagePath.orEmpty(),
                    searchMode = true,
                    onProductClick = { navController.navigate(StoreCartRoute.productDetails(it)) },
                    onAddToCart = { product -> cartViewModel.add(product) }
                )
            }
            composable(StoreCartRoute.Cart) {
                CartScreen(cartViewModel, onContinueShopping = {
                    navController.navigate(StoreCartRoute.Home) {
                        popUpTo(StoreCartRoute.Home) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }, onCheckout = { navController.navigate(StoreCartRoute.Checkout) })
            }
            composable(StoreCartRoute.Profile) {
                ProfileScreen(authState.session, onEdit = { navController.navigate(StoreCartRoute.EditProfile) }, onPrivacy = { navController.navigate(StoreCartRoute.Privacy) }, onTerms = { navController.navigate(StoreCartRoute.Terms) }, onOrders = { navController.navigate(StoreCartRoute.Orders) }) {
                    authViewModel.logout()
                    navController.navigate(StoreCartRoute.Login) {
                        popUpTo(StoreCartRoute.Home) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            composable(StoreCartRoute.EditProfile) { EditProfileScreen(authState.session, authViewModel) { navController.popBackStack() } }
            composable(StoreCartRoute.Checkout) {
                val ordersViewModel: OrdersViewModel = hiltViewModel()
                val selected = cartState.items.filter { it.productId in cartState.selectedProductIds }
                val total = selected.sumOf { it.unitPrice * it.quantity }
                CheckoutScreen(authState.session?.username.orEmpty(), selected, total, ordersViewModel,
                    onBack = { navController.popBackStack() }, onSaved = {
                        cartViewModel.removePurchased(selected.map { it.productId }.toSet())
                    }, onPlaced = { orderId ->
                        if (orderId.isNotBlank()) navController.navigate(StoreCartRoute.Orders) { popUpTo(StoreCartRoute.Home) { inclusive = false } }
                        else navController.navigate(StoreCartRoute.Home) { popUpTo(StoreCartRoute.Home) { inclusive = false }; launchSingleTop = true }
                    })
            }
            composable(StoreCartRoute.Privacy) { PolicyScreen("Privacy Policy") { navController.popBackStack() } }
            composable(StoreCartRoute.Terms) { PolicyScreen("Terms and Conditions") { navController.popBackStack() } }
            composable(StoreCartRoute.Orders) {
                val ordersViewModel: OrdersViewModel = hiltViewModel()
                OrdersScreen(ordersViewModel, authState.session?.username.orEmpty(), onBack = { navController.popBackStack() }, onOrder = { id -> navController.navigate("order/$id") })
            }
            composable(StoreCartRoute.OrderDetails, arguments = listOf(navArgument("orderId") { type = NavType.StringType })) { entry ->
                val ordersViewModel: OrdersViewModel = hiltViewModel()
                var order by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<com.storecart.android.domain.model.Order?>(null) }
                var loading by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
                val id = entry.arguments?.getString("orderId").orEmpty()
                LaunchedEffect(id) { order = ordersViewModel.get(authState.session?.username.orEmpty(), id); loading = false }
                OrderDetailsScreen(order, loading) { navController.popBackStack() }
            }
            composable(
                route = StoreCartRoute.ProductDetails,
                arguments = listOf(navArgument("productId") { type = NavType.IntType })
            ) {
                val detailsViewModel: ProductDetailsViewModel = hiltViewModel()
                ProductDetailsScreen(
                    viewModel = detailsViewModel,
                    onBack = { navController.popBackStack() },
                    onAddToCart = { product, quantity ->
                        cartViewModel.add(product, quantity)
                    }
                )
            }
        }
    }
}

@Composable
private fun StoreCartBottomBar(currentRoute: String?, itemCount: Int, onNavigate: (String) -> Unit) {
    val tabs = listOf(
        StoreCartRoute.Home to "Home",
        StoreCartRoute.Search to "Search",
        StoreCartRoute.Cart to "Cart",
        StoreCartRoute.Profile to "Profile"
    )
    NavigationBar(containerColor = Color.White) {
        tabs.forEach { (route, label) ->
            val selected = currentRoute == route
            val iconScale by animateFloatAsState(if (selected) 1.15f else 1f, animationSpec = spring(), label = "tabScale")
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(route) },
                icon = {
                    Box(Modifier.size(34.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        val tint = if (selected) Color(0xFFE53935) else Color(0xFF777777)
                        NavGlyph(route, tint, Modifier.size(26.dp).scale(iconScale))
                        if (route == StoreCartRoute.Cart && itemCount > 0) {
                            Badge(Modifier.align(androidx.compose.ui.Alignment.TopEnd)) { Text(if (itemCount > 99) "99+" else itemCount.toString()) }
                        }
                    }
                },
                label = { Text(label, fontSize = 11.sp) },
                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFFE53935), selectedTextColor = Color(0xFFE53935),
                    indicatorColor = Color.Transparent, unselectedIconColor = Color(0xFF777777),
                    unselectedTextColor = Color(0xFF777777)
                )
            )
        }
    }
}

@Composable
private fun NavGlyph(route: String, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val sw = 1.8.dp.toPx()
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(tint, androidx.compose.ui.geometry.Offset(x1, y1), androidx.compose.ui.geometry.Offset(x2, y2), sw, cap = StrokeCap.Round)
        when (route) {
            StoreCartRoute.Home -> {
                val roof = Path().apply { moveTo(size.width * .12f, size.height * .46f); lineTo(size.width * .5f, size.height * .12f); lineTo(size.width * .88f, size.height * .46f) }
                drawPath(roof, tint, style = Stroke(sw, cap = StrokeCap.Round))
                drawRoundRect(tint, androidx.compose.ui.geometry.Offset(size.width * .22f, size.height * .43f), androidx.compose.ui.geometry.Size(size.width * .56f, size.height * .48f), androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()))
                drawRect(Color.White, androidx.compose.ui.geometry.Offset(size.width * .44f, size.height * .65f), androidx.compose.ui.geometry.Size(size.width * .14f, size.height * .26f))
            }
            StoreCartRoute.Search -> {
                drawCircle(tint, radius = size.minDimension * .31f, center = androidx.compose.ui.geometry.Offset(size.width * .42f, size.height * .4f), style = Stroke(sw))
                line(size.width * .63f, size.height * .63f, size.width * .9f, size.height * .9f)
            }
            StoreCartRoute.Cart -> {
                line(size.width * .08f, size.height * .16f, size.width * .22f, size.height * .16f)
                line(size.width * .22f, size.height * .16f, size.width * .34f, size.height * .68f)
                val basket = Path().apply { moveTo(size.width * .31f, size.height * .35f); lineTo(size.width * .94f, size.height * .35f); lineTo(size.width * .82f, size.height * .67f); lineTo(size.width * .34f, size.height * .67f); close() }
                drawPath(basket, tint, style = Stroke(sw, cap = StrokeCap.Round))
                drawCircle(tint, size.width * .055f, androidx.compose.ui.geometry.Offset(size.width * .45f, size.height * .86f))
                drawCircle(tint, size.width * .055f, androidx.compose.ui.geometry.Offset(size.width * .77f, size.height * .86f))
            }
            else -> {
                drawCircle(tint, size.minDimension * .18f, androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .31f), style = Stroke(sw))
                drawArc(tint, 200f, 140f, false, androidx.compose.ui.geometry.Offset(size.width * .16f, size.height * .45f), androidx.compose.ui.geometry.Size(size.width * .68f, size.height * .5f), style = Stroke(sw, cap = StrokeCap.Round))
            }
        }
    }
}
