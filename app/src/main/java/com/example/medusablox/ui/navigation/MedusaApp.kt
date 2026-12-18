package com.example.medusablox.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.ui.screens.home.HomeScreen
import com.example.medusablox.ui.screens.order.ChooseMethodScreen
import com.example.medusablox.ui.screens.order.OrderFormScreen
import com.example.medusablox.ui.screens.orders.CheckOrderSheet
import com.example.medusablox.ui.screens.orders.MyOrdersScreen
import com.example.medusablox.ui.screens.orders.OrderDetailScreen
import com.example.medusablox.ui.screens.payment.PaymentScreen
import com.example.medusablox.ui.screens.splash.SplashScreen
import com.example.medusablox.ui.screens.support.SupportScreen
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.Muted2
import com.example.medusablox.ui.theme.OutlineSoft
import com.example.medusablox.ui.theme.PineBackground
import com.example.medusablox.ui.theme.PineDeep

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val ORDER = "order"
    const val ORDERS = "orders"
    const val SUPPORT = "support"
    const val ORDER_FORM = "order/form/{method}?amount={amount}"
    const val PAYMENT = "payment/{orderId}"
    const val DETAIL = "order/detail/{orderId}"

    fun orderForm(method: OrderMethod, amount: Long? = null) =
        "order/form/${method.key}" + (amount?.let { "?amount=$it" } ?: "")

    fun payment(orderId: Long) = "payment/$orderId"
    fun detail(orderId: Long) = "order/detail/$orderId"
}

private data class TopLevelTab(val route: String, val label: String, val icon: ImageVector)

private val TABS = listOf(
    TopLevelTab(Routes.HOME, "Beranda", Icons.Filled.Home),
    TopLevelTab(Routes.ORDER, "Order", Icons.Filled.ShoppingCart),
    TopLevelTab(Routes.ORDERS, "Pesanan", Icons.AutoMirrored.Filled.List),
    TopLevelTab(Routes.SUPPORT, "Bantuan", Icons.Filled.Info),
)

@Composable
fun MedusaApp() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = TABS.any { it.route == currentRoute }
    var showCheckOrder by rememberSaveable { mutableStateOf(false) }
    val openCheckOrder = { showCheckOrder = true }

    Scaffold(
        containerColor = PineBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                BottomBar(currentRoute) { route -> navController.navigateToTab(route) }
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            NavHost(navController = navController, startDestination = Routes.SPLASH) {
                composable(Routes.SPLASH) {
                    SplashScreen(onReady = {
                        navController.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
                    })
                }
                composable(Routes.HOME) {
                    HomeScreen(
                        onCheckOrder = openCheckOrder,
                        onBuyRobux = { navController.navigateToTab(Routes.ORDER) },
                        onCheckout = { method, amount -> navController.navigate(Routes.orderForm(method, amount)) },
                    )
                }
                composable(Routes.ORDER) {
                    ChooseMethodScreen(
                        onSelect = { navController.navigate(Routes.orderForm(it)) },
                        onCheckOrder = openCheckOrder,
                    )
                }
                composable(Routes.ORDERS) {
                    MyOrdersScreen(
                        onOpenOrder = { navController.navigate(Routes.detail(it)) },
                        onCheckOrder = openCheckOrder,
                        onStartOrder = { navController.navigateToTab(Routes.ORDER) },
                    )
                }
                composable(Routes.SUPPORT) { SupportScreen() }

                composable(
                    Routes.ORDER_FORM,
                    arguments = listOf(
                        navArgument("method") { type = NavType.StringType },
                        navArgument("amount") { type = NavType.LongType; defaultValue = 0L },
                    ),
                ) { entry ->
                    val method = OrderMethod.fromKey(entry.arguments?.getString("method"))
                    val amount = entry.arguments?.getLong("amount")?.takeIf { it > 0 }
                    OrderFormScreen(
                        method = method,
                        presetAmount = amount,
                        onExit = { navController.popBackStack() },
                        onChangeMethod = { navController.navigateToTab(Routes.ORDER) },
                        onOrderCreated = { orderId ->
                            navController.navigate(Routes.payment(orderId)) {
                                popUpTo(Routes.ORDER_FORM) { inclusive = true }
                            }
                        },
                    )
                }
                composable(
                    Routes.PAYMENT,
                    arguments = listOf(navArgument("orderId") { type = NavType.LongType }),
                ) { entry ->
                    val orderId = entry.arguments?.getLong("orderId") ?: 0L
                    val toDetail: (Long) -> Unit = { id ->
                        navController.navigate(Routes.detail(id)) {
                            popUpTo(Routes.PAYMENT) { inclusive = true }
                        }
                    }
                    PaymentScreen(
                        orderId = orderId,
                        onBack = { navController.popBackStack() },
                        onPaid = toDetail,
                        onNotPending = toDetail,
                    )
                }
                composable(
                    Routes.DETAIL,
                    arguments = listOf(navArgument("orderId") { type = NavType.LongType }),
                ) { entry ->
                    val orderId = entry.arguments?.getLong("orderId") ?: 0L
                    OrderDetailScreen(
                        orderId = orderId,
                        onBack = {
                            if (!navController.popBackStack()) navController.navigateToTab(Routes.ORDERS)
                        },
                        onContinuePayment = { navController.navigate(Routes.payment(it)) },
                    )
                }
            }
        }
    }

    if (showCheckOrder) {
        CheckOrderSheet(
            onDismiss = { showCheckOrder = false },
            onFound = { orderId ->
                showCheckOrder = false
                navController.navigate(Routes.detail(orderId))
            },
        )
    }
}

/** Switches bottom-nav tabs keeping a single copy of each tab on the back stack. */
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun BottomBar(currentRoute: String?, onSelect: (String) -> Unit) {
    Column {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(OutlineSoft)
        )
        NavigationBar(containerColor = PineDeep.copy(alpha = 0.97f), tonalElevation = 0.dp) {
            TABS.forEach { tab ->
                NavigationBarItem(
                    selected = currentRoute == tab.route,
                    onClick = { onSelect(tab.route) },
                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                    label = { Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Gold,
                        selectedTextColor = Gold,
                        indicatorColor = Gold.copy(alpha = 0.14f),
                        unselectedIconColor = Muted2,
                        unselectedTextColor = Muted2,
                    ),
                )
            }
        }
    }
}
