package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LoyaltyViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Handle success/failure of permissions if desired
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val name = "Creamify Alerts"
            val descriptionText = "Alerts and promotions from Creamify Store"
            val importance = android.app.NotificationManager.IMPORTANCE_HIGH
            val channel = android.app.NotificationChannel("store_alerts", name, importance).apply {
                description = descriptionText
            }
            val notificationManager = getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            if (com.google.firebase.FirebaseApp.getApps(this).isEmpty()) {
                com.google.firebase.FirebaseApp.initializeApp(this)
            }
        } catch (t: Throwable) {
            t.printStackTrace()
        }

        createNotificationChannel()

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        // Setup strict full edge-to-edge drawing
        enableEdgeToEdge()
 
        setContent {
            val viewModel: LoyaltyViewModel = viewModel()
            val currentUser by viewModel.currentUser.collectAsState()
 
            // Dynamic theming bound straight to logged-in customer Settings
            val isDarkTheme = currentUser?.isDarkModeEnabled == true
 
            MyApplicationTheme(darkTheme = isDarkTheme, dynamicColor = false) {
                if (currentUser == null) {
                    LoginScreen(viewModel)
                } else {
                    MainAppScaffold(viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(viewModel: LoyaltyViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val user = currentUser ?: return
    val isDark = user.isDarkModeEnabled

    val context = androidx.compose.ui.platform.LocalContext.current

    // Interactive countdown to auto-dismiss simulated push alerts and show native notification
    LaunchedEffect(viewModel.activePushNotification) {
        val activeNotif = viewModel.activePushNotification
        if (activeNotif != null) {
            triggerLocalSystemNotification(context, activeNotif.title, activeNotif.body)
            delay(4000)
            viewModel.dismissPushBanner()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.creamify_logo_1779879926606),
                            contentDescription = "Creamify Logo",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                        )
                        Column {
                            Text(
                                text = "Creamify",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) Color.White else Color(0xFF4A1225)
                            )
                            Text(
                                text = "Secure Ledger System",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }
                },
                actions = {
                    // Quick tag showing current authenticated role
                    Badge(
                        containerColor = if (user.role == "manager" || user.role == "admin") Color(0xFFEC407A) else Color(0xFF4CAF50),
                        contentColor = Color.White,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = user.role.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    IconButton(onClick = { viewModel.performLogOut() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Log Out",
                            tint = if (isDark) Color.White else Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .shadow(16.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5)
            ) {
                if (user.role == "customer") {
                    NavigationBarItem(
                        selected = viewModel.currentScreen == "customer_home" || viewModel.currentScreen == "checkout",
                        onClick = { viewModel.currentScreen = "customer_home" },
                        icon = { Icon(Icons.Default.CardMembership, contentDescription = "Stamps Panel") },
                        label = { Text("My Stamps", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFEC407A),
                            indicatorColor = Color(0xFFFFD1DC)
                        )
                    )

                    NavigationBarItem(
                        selected = viewModel.currentScreen == "transaction_history",
                        onClick = { viewModel.currentScreen = "transaction_history" },
                        icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Audited Ledger") },
                        label = { Text("Receipts", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFEC407A),
                            indicatorColor = Color(0xFFFFD1DC)
                        )
                    )

                    NavigationBarItem(
                        selected = viewModel.currentScreen == "notification_center",
                        onClick = { viewModel.currentScreen = "notification_center" },
                        icon = { Icon(Icons.Default.Notifications, contentDescription = "Notifications list") },
                        label = { Text("Alerts", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFEC407A),
                            indicatorColor = Color(0xFFFFD1DC)
                        )
                    )

                    NavigationBarItem(
                        selected = viewModel.currentScreen == "settings",
                        onClick = { viewModel.currentScreen = "settings" },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Preferences settings") },
                        label = { Text("Settings", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFEC407A),
                            indicatorColor = Color(0xFFFFD1DC)
                        )
                    )
                } else {
                    // Manager Navigation panel
                    NavigationBarItem(
                        selected = viewModel.currentScreen == "manager_dashboard",
                        onClick = { viewModel.currentScreen = "manager_dashboard" },
                        icon = { Icon(Icons.Default.Analytics, contentDescription = "Analytics cockpit") },
                        label = { Text("Dashboard", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFEC407A),
                            indicatorColor = Color(0xFFFFD1DC)
                        )
                    )

                    NavigationBarItem(
                        selected = viewModel.currentScreen == "notification_center",
                        onClick = { viewModel.currentScreen = "notification_center" },
                        icon = { Icon(Icons.Default.Notifications, contentDescription = "Global alerts log") },
                        label = { Text("Alerts", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFEC407A),
                            indicatorColor = Color(0xFFFFD1DC)
                        )
                    )

                    NavigationBarItem(
                        selected = viewModel.currentScreen == "settings",
                        onClick = { viewModel.currentScreen = "settings" },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Settings", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFEC407A),
                            indicatorColor = Color(0xFFFFD1DC)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Core screen dispatch based on router location
            when (viewModel.currentScreen) {
                "customer_home" -> HomeScreen(viewModel)
                "manager_dashboard" -> ManagerScreen(viewModel)
                "transaction_history" -> TransactionHistoryScreen(viewModel)
                "notification_center" -> NotificationCenterScreen(viewModel)
                "settings" -> SettingsScreen(viewModel)
                else -> HomeScreen(viewModel)
            }

            // Animated Simulated Overlay Slide-Down Push Bulletin Banner!
            AnimatedVisibility(
                visible = viewModel.activePushNotification != null,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(100f)
            ) {
                val notificationItem = viewModel.activePushNotification
                if (notificationItem != null) {
                    PushNotificationBanner(notificationItem) {
                        viewModel.dismissPushBanner()
                    }
                }
            }
        }
    }
}

@Composable
fun PushNotificationBanner(appNotification: com.example.data.entity.AppNotification, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .shadow(16.dp, RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFFFD1DC), RoundedCornerShape(16.dp))
            .clickable { onDismiss() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFFFF0F5), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Simulated Push Notification Brand Beacon",
                    tint = Color(0xFFEC407A),
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "DISPATCH ALERTS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFEC407A)
                    )
                    Text(
                        text = "Dismiss",
                        fontSize = 9.sp,
                        color = Color.Gray,
                        modifier = Modifier.clickable { onDismiss() }
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = appNotification.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A1225)
                )
                Text(
                    text = appNotification.body,
                    fontSize = 11.sp,
                    color = Color(0xFF8C5867),
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}

fun triggerLocalSystemNotification(context: android.content.Context, title: String, body: String) {
    val builder = androidx.core.app.NotificationCompat.Builder(context, "store_alerts")
        .setSmallIcon(android.R.drawable.stat_notify_chat)
        .setContentTitle(title)
        .setContentText(body)
        .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)

    try {
        val notificationManager = androidx.core.app.NotificationManagerCompat.from(context)
        // System tray notifications do not fail compiled flows even if permissions are queried dynamically at runtime
        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    } catch (e: Throwable) {
        e.printStackTrace()
    }
}

