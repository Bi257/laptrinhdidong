package com.example.baitapdidongcuoiki

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.*
import com.example.baitapdidongcuoiki.ui.screen.home.*
import com.example.baitapdidongcuoiki.ui.screen.notification.NotificationScreen
import com.example.baitapdidongcuoiki.ui.screen.report.ReportScreen
import com.example.baitapdidongcuoiki.ui.screen.tax.TaxScreen
import com.example.baitapdidongcuoiki.ui.screen.wallet.WalletScreen
import com.example.baitapdidongcuoiki.ui.theme.BaitapdidongcuoikiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // ==================== QUYỀN SMS & NOTIFICATION ====================
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            Toast.makeText(this, "✅ Đã cấp quyền SMS & Notification", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(
                this,
                "⚠️ Cần quyền SMS để đọc biến động số dư và thông báo",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun checkAndRequestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val needRequest = permissions.any {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needRequest) {
            requestPermissionLauncher.launch(permissions.toTypedArray())
        }
    }
    // ============================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔥 Yêu cầu quyền ngay khi mở app
        checkAndRequestPermissions()

        setContent {
            BaitapdidongcuoikiTheme {
                val navController = rememberNavController()
                val currentBackStack by navController.currentBackStackEntryAsState()
                val currentRoute = currentBackStack?.destination?.route

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    // 🔥 FAB
                    floatingActionButton = {
                        if (currentRoute == "home") {
                            FloatingActionButton(
                                onClick = { navController.navigate("add_transaction") },
                                containerColor = MaterialTheme.colorScheme.primary
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add")
                            }
                        }
                    },
                    // 🔥 Bottom bar
                    bottomBar = {
                        NavigationBar {
                            fun navigate(route: String) {
                                navController.navigate(route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            NavigationBarItem(
                                selected = currentRoute == "home",
                                onClick = { navigate("home") },
                                icon = { Icon(Icons.Default.Home, null) },
                                label = { Text("Trang chủ") }
                            )
                            NavigationBarItem(
                                selected = currentRoute == "wallet",
                                onClick = { navigate("wallet") },
                                icon = { Icon(Icons.Default.AccountBalanceWallet, null) },
                                label = { Text("Ví") }
                            )
                            NavigationBarItem(
                                selected = currentRoute == "tax",
                                onClick = { navigate("tax") },
                                icon = { Icon(Icons.Default.Calculate, null) },
                                label = { Text("Thuế") }
                            )
                            NavigationBarItem(
                                selected = currentRoute == "notification",
                                onClick = { navigate("notification") },
                                icon = { Icon(Icons.Default.Notifications, null) },
                                label = { Text("Thông báo") }
                            )
                        }
                    }
                ) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(padding)
                    ) {
                        // ✅ HOME
                        composable("home") {
                            val viewModel: HomeViewModel = hiltViewModel()
                            HomeScreen(
                                viewModel = viewModel,
                                navController = navController
                            )
                        }

                        // ✅ ADD TRANSACTION – CÙNG INSTANCE với HomeViewModel
                        composable("add_transaction") {
                            val homeBackStackEntry = remember(navController) {
                                navController.getBackStackEntry("home")
                            }
                            val viewModel: HomeViewModel = hiltViewModel(homeBackStackEntry)

                            AddTransactionScreen(
                                navController = navController,
                                viewModel = viewModel
                            )
                        }

                        // ✅ WALLET – CÙNG INSTANCE với HomeViewModel
                        composable("wallet") {
                            val homeBackStackEntry = remember(navController) {
                                navController.getBackStackEntry("home")
                            }
                            val viewModel: HomeViewModel = hiltViewModel(homeBackStackEntry)

                            val state by viewModel.state.collectAsState()

                            WalletScreen(
                                transactions = state.transactions,
                                navController = navController
                            )
                        }

                        composable("tax") { TaxScreen() }
                        composable("report") { ReportScreen() }
                        composable("notification") { NotificationScreen() }
                    }
                }
            }
        }
    }
}