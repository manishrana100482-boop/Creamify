package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AppNotification
import com.example.ui.viewmodel.LoyaltyViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterScreen(viewModel: LoyaltyViewModel) {
    val rawNotifications by viewModel.userNotifications.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isDark = currentUser?.isDarkModeEnabled == true

    val now = remember { System.currentTimeMillis() }
    val notifications = remember(rawNotifications, currentUser) {
        if (currentUser?.role == "admin" || currentUser?.role == "manager") {
            rawNotifications // stays forever for admin and manager
        } else {
            rawNotifications.filter { notif ->
                if (notif.type == "BROADCAST" || notif.type == "PROMOTION") {
                    (now - notif.timestamp) <= 48 * 60 * 60 * 1000 // 48 hours limits
                } else {
                    true
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5))
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { viewModel.currentScreen = if (currentUser?.role == "manager" || currentUser?.role == "admin") "manager_dashboard" else "customer_home" },
                modifier = Modifier
                    .background(if (isDark) Color(0xFF330C1A) else Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = if (isDark) Color.White else Color.Black
                )
            }

            Column {
                Text(
                    text = "Notification Center",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color.White else Color(0xFF4A1225)
                )
                Text(
                    text = "In-App Bulletins & Promotion Dispatch Logs",
                    fontSize = 12.sp,
                    color = if (isDark) Color(0xFFFFC2CD) else Color(0xFF8C5867)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Admin alert composer panel
        if (currentUser?.role == "admin" || currentUser?.role == "manager") {
            var alertTitle by remember { mutableStateOf("") }
            var alertBody by remember { mutableStateOf("") }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(16.dp))
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF330C1A) else Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Broadcast New Store Alert 📣",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color(0xFF4A1225)
                    )

                    OutlinedTextField(
                        value = alertTitle,
                        onValueChange = { alertTitle = it },
                        placeholder = { Text("E.g. System Maintenance Notice 🔔", fontSize = 12.sp, color = Color.Gray) },
                        label = { Text("Alert Title") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_alert_title_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDark) Color.White else Color.Black,
                            unfocusedTextColor = if (isDark) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFFEC407A)
                        )
                    )

                    OutlinedTextField(
                        value = alertBody,
                        onValueChange = { alertBody = it },
                        placeholder = { Text("E.g. Closed this Friday for regular hardware checks. Your stamps remain safe.", fontSize = 12.sp, color = Color.Gray) },
                        label = { Text("Alert Message") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_alert_body_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDark) Color.White else Color.Black,
                            unfocusedTextColor = if (isDark) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFFEC407A)
                        )
                    )

                    Button(
                        onClick = {
                            if (alertTitle.isNotBlank() && alertBody.isNotBlank()) {
                                viewModel.broadcastAlertFromAdmin(alertTitle, alertBody)
                                alertTitle = ""
                                alertBody = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC407A)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Broadcast Alert to All Customers", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = "Default empty state",
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "Your inbox is empty",
                        fontSize = 15.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Dispatches regarding stamps and coupons will display here.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notifications) { notif ->
                    NotificationItemRow(notif, isDark)
                }
            }
        }
    }
}

@Composable
fun NotificationItemRow(notif: AppNotification, isDark: Boolean) {
    val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val dateString = formatter.format(Date(notif.timestamp))

    // Select color based on notification archetype
    val (icon, tintBg, tintColor) = when (notif.type) {
        "STAMP_EARNED" -> Triple(Icons.Default.Stars, if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5), Color(0xFFEC407A))
        "DISCOUNT_REDEEMED" -> Triple(Icons.Default.CardGiftcard, if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5), Color(0xFFEC407A))
        "EXPIRY_WARNING" -> Triple(Icons.Default.ReportProblem, if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5), Color(0xFFEC407A))
        "SECURITY_CODE" -> Triple(Icons.Default.VpnKey, if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5), Color(0xFFEC407A))
        else -> Triple(Icons.Default.Campaign, if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5), Color(0xFFEC407A)) // PROMOTION
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF330C1A) else Color.White
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tintBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notif.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color(0xFF4A1225)
                    )
                    Text(
                        text = dateString,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = notif.body,
                    fontSize = 12.sp,
                    color = if (isDark) Color(0xFFFFC2CD) else Color(0xFF8C5867),
                    lineHeight = 16.sp
                )
            }
        }
    }
}
