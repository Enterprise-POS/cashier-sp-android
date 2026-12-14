package com.pos.cashiersp.presentation

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.material3.DrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pos.cashiersp.BuildConfig
import com.pos.cashiersp.presentation.bluetooth_settings.BluetoothSettingsScreen
import com.pos.cashiersp.presentation.cashier.CashierScreen
import com.pos.cashiersp.presentation.cashier.component.GeneralAlertDialog
import com.pos.cashiersp.presentation.cashier.component.GeneralAlertDialogStatus
import com.pos.cashiersp.presentation.global_component.CashierDrawer
import com.pos.cashiersp.presentation.greeting.GreetingScreen
import com.pos.cashiersp.presentation.invoice_detail.InvoiceDetailScreen
import com.pos.cashiersp.presentation.expenses.ExpenseScreen
import com.pos.cashiersp.presentation.item_sales_log.ItemSalesLog
import com.pos.cashiersp.presentation.login_register.LoginRegisterScreen
import com.pos.cashiersp.presentation.logout.LogoutScreen
import com.pos.cashiersp.presentation.select_store.SelectStoreScreen
import com.pos.cashiersp.presentation.select_tenant.SelectTenantScreen
import com.pos.cashiersp.presentation.settings.SettingsScreen
import com.pos.cashiersp.presentation.splash.SplashScreen
import com.pos.cashiersp.presentation.stock_management.StockManagementScreen
import com.pos.cashiersp.presentation.transaction_history.TransactionHistoryScreen
import com.pos.cashiersp.presentation.ui.theme.CashierSPTheme
import com.pos.cashiersp.presentation.util.checkBluetoothCompatible
import com.pos.cashiersp.presentation.util.JwtStore
import com.pos.cashiersp.presentation.util.MyCookieImpl
import com.pos.cashiersp.presentation.util.UnauthorizedNotifier
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var unauthorizedNotifier: UnauthorizedNotifier

    @Inject
    lateinit var cookieJar: MyCookieImpl

    private val bluetoothManager by lazy {
        applicationContext.getSystemService(BluetoothManager::class.java)
    }
    private val bluetoothAdapter by lazy {
        bluetoothManager?.adapter
    }

    private val isBluetoothEnabled: Boolean
        get() = bluetoothAdapter?.isEnabled == true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.i("AppStateMode", BuildConfig.MODE)

        checkBluetoothCompatible(this, isBluetoothEnabled)

        // For testing we don't want MainActivity setContent
        if (BuildConfig.MODE == "dev" || BuildConfig.MODE == "prod") {
            setContent {
                CashierSPTheme {
                    val navController: NavHostController = rememberNavController()
                    // Mirrors app-wide 401 state to show the sign-in prompt over the active destination.
                    val showUnauthorizedDialog by unauthorizedNotifier.isUnauthorized.collectAsState()
                    CashierDrawer(navController) { drawerState: DrawerState ->
                        NavHost(
                            navController = navController,
                            startDestination = Screen.SPLASH
                        ) {
                            composable(route = Screen.SPLASH) {
                                SplashScreen(navController)
                            }
                            composable(route = Screen.GREETING) {
                                GreetingScreen(navController)
                            }
                            composable(route = Screen.CASHIER) {
                                CashierScreen(navController, drawerState)
                            }
                            composable(route = Screen.STOCK_MANAGEMENT) {
                                StockManagementScreen(drawerState, navController)
                            }
                            composable(route = Screen.TRANSACTION_HISTORY) {
                                TransactionHistoryScreen(navController)
                            }
                            composable(route = Screen.SETTINGS) {
                            }
                            composable(route = Screen.LOGIN_REGISTER) {
                                LoginRegisterScreen(navController)
                            }
                            composable(route = Screen.SELECT_TENANT) {
                                SelectTenantScreen(navController)
                            }
                            composable(
                                route = Screen.SELECT_STORE + "/{tenantId}/{tenantName}",
                                arguments = listOf(
                                    navArgument(name = "tenantId") {
                                        type = NavType.IntType
                                        defaultValue = -1
                                    },
                                    navArgument(name = "tenantName") {
                                        type = NavType.StringType
                                        defaultValue = ""
                                    }
                                )
                            ) {
                                val tenantId = it.arguments?.getInt("tenantId") ?: -1
                                val tenantName = it.arguments?.getString("tenantName") ?: ""
                                SelectStoreScreen(tenantId, tenantName, navController)
                            }
                            composable(route = Screen.BLUETOOTH_SETTINGS) {
                                BluetoothSettingsScreen(navController, drawerState)
                            }

                            composable(route = Screen.SETTINGS) {
                                SettingsScreen(navController)
                            }

                            composable(
                                route = Screen.INVOICE_DETAIL + "/{orderItemId}",
                                arguments = listOf(
                                    navArgument(name = "orderItemId") {
                                        type = NavType.IntType
                                        defaultValue = -1
                                    }
                                )
                            ) {
                                InvoiceDetailScreen(navController)
                            }

                            composable(route = Screen.LOGOUT) {
                                LogoutScreen(navController, drawerState)
                            }

                            composable(route = Screen.ITEM_SALES_LOG) {
                                ItemSalesLog(navController, drawerState)
                            }

                            composable(route = Screen.EXPENSES) {
                                ExpenseScreen(navController)
                            }
                        }

                        // Prompt on unauthorized requests; Login clears the session and opens sign-in.
                        if (showUnauthorizedDialog) {
                            GeneralAlertDialog(
                                self = GeneralAlertDialogStatus.error(
                                    title = "Sign in required",
                                    message = "Your session has expired or is no longer authorized. Please sign in again."
                                ),
                                confirmText = "Login",
                                cancelText = "Close",
                                onDismissRequest = { unauthorizedNotifier.dismiss() },
                                onConfirmation = {
                                    lifecycleScope.launch {
                                        JwtStore(applicationContext).clearToken()
                                        cookieJar.clear()
                                        unauthorizedNotifier.dismiss()
                                        navController.navigate(Screen.LOGIN_REGISTER) {
                                            popUpTo(0) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CashierSPTheme {
        val navController: NavHostController = rememberNavController()
        CashierDrawer(navController) { drawerState: DrawerState ->
            NavHost(
                navController = navController,
                startDestination = Screen.GREETING
            ) {
                composable(route = Screen.GREETING) {
                    GreetingScreen(navController)
                }
            }
        }
    }
}