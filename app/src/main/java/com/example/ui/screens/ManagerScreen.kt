package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.User
import com.example.ui.viewmodel.LoyaltyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerScreen(viewModel: LoyaltyViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isDark = currentUser?.isDarkModeEnabled == true

    val customers by viewModel.customersList.collectAsState()
    val allTransactions by viewModel.allTransactionsList.collectAsState()

    // Form inputs for push announcements
    var promoTitleInput by remember { mutableStateOf("") }
    var promoBodyInput by remember { mutableStateOf("") }

    // Computations from real Database streams (robust analytics)
    val totalSpend = allTransactions.filter { it.category == "PURCHASE" }.sumOf { it.amount }
    val totalStampsGiven = allTransactions.filter { it.category == "PURCHASE" }.sumOf { it.stampAfter - it.stampBefore }
    val totalRedemptions = allTransactions.filter { it.category == "REDEMPTION" }.sumOf { it.amount }
    val customerCount = customers.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5))
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Analytics Title Block
        item {
            Column {
                Text(
                    text = "Manager Command Center",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color.White else Color(0xFF4A1225)
                )
                Text(
                    text = "Real-Time Stamp Metrics & Flash Promotion Control",
                    fontSize = 12.sp,
                    color = if (isDark) Color(0xFFFFC2CD) else Color(0xFF8C5867)
                )
            }
        }

        // Live KPI Grid Layout
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Gross Revenue",
                        value = "₹${String.format("%.0f", totalSpend)}",
                        icon = Icons.Default.TrendingUp,
                        color = Color(0xFF4CAF50),
                        isDark = isDark,
                        modifier = Modifier.weight(1f)
                    )

                    MetricCard(
                        title = "Stamps Distributed",
                        value = "$totalStampsGiven",
                        icon = Icons.Default.Stars,
                        color = Color(0xFFFFD700),
                        isDark = isDark,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Vouchers Redeemed",
                        value = "₹${String.format("%.0f", totalRedemptions)}",
                        icon = Icons.Default.LocalActivity,
                        color = Color(0xFFEC407A),
                        isDark = isDark,
                        modifier = Modifier.weight(1f)
                    )

                    MetricCard(
                        title = "Active Accounts",
                        value = "$customerCount",
                        icon = Icons.Default.PeopleOutline,
                        color = Color(0xFFEC407A),
                        isDark = isDark,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Customer Ledger & Selection Override Row
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF330C1A) else Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Customer List & Overrides",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color(0xFF4A1225)
                    )

                    OutlinedTextField(
                        value = viewModel.searchCustomerQuery,
                        onValueChange = { viewModel.searchCustomerQuery = it },
                        placeholder = { Text("Search by name or email...", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                        modifier = Modifier.fillMaxWidth().testTag("customer_search_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDark) Color.White else Color.Black,
                            unfocusedTextColor = if (isDark) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFFEC407A)
                        )
                    )

                    // Sync helper when search query has email pattern
                    val typedQuery = viewModel.searchCustomerQuery.trim()
                    val isEmailQuery = typedQuery.contains("@") && typedQuery.contains(".")
                    
                    if (isEmailQuery) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { viewModel.managerSyncCustomerByEmail(typedQuery) },
                                enabled = !viewModel.managerIsSyncing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) Color(0xFFE91E63) else Color(0xFFD81B60),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("sync_customer_button")
                            ) {
                                if (viewModel.managerIsSyncing) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Validating & Synchronizing...", fontSize = 12.sp)
                                } else {
                                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Sync / Import Account: $typedQuery", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            
                            if (viewModel.managerSyncStatusMessage.isNotEmpty()) {
                                Text(
                                    text = viewModel.managerSyncStatusMessage,
                                    color = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (viewModel.managerSyncErrorMessage.isNotEmpty()) {
                                Text(
                                    text = viewModel.managerSyncErrorMessage,
                                    color = Color(0xFFE57373),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Find selected customer object if chosen
                    val selectedUser = customers.find { it.email == viewModel.managerSelectedCustomerEmail }

                    if (selectedUser != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isDark) Color(0xFF260511) else Color(0xFFFFF0F5),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Adjust Progress: ${selectedUser.name}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else Color(0xFFEC407A)
                            )
                            Text(
                                text = "Status: ${selectedUser.stampCount}/8 stamps | Spent in cycle: ₹${selectedUser.spentProgress}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = viewModel.managerManualAwardAmount,
                                    onValueChange = { viewModel.managerManualAwardAmount = it },
                                    label = { Text("Rupees To Spend") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = if (isDark) Color.White else Color.Black,
                                        unfocusedTextColor = if (isDark) Color.White else Color.Black,
                                        focusedBorderColor = Color(0xFFEC407A)
                                    )
                                )

                                Button(
                                    onClick = { viewModel.managerSimulateSpendOnSelectedCustomer() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC407A)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Award")
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Direct quick-add 1 stamp button for admin
                            Button(
                                onClick = {
                                    viewModel.managerManualAwardAmount = "250.0"
                                    viewModel.managerSimulateSpendOnSelectedCustomer()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF4CAF50),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("add_stamp_button")
                            ) {
                                Icon(Icons.Default.Stars, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add 1 Stamp Directly (+₹250)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    // Simple list in column
                    val filteredCustomers = customers.filter {
                        it.name.contains(viewModel.searchCustomerQuery, ignoreCase = true) ||
                        it.email.contains(viewModel.searchCustomerQuery, ignoreCase = true)
                    }

                    if (filteredCustomers.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color(0xFF260511) else Color(0xFFFFECEF))
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Customer Not Found Locally",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else Color(0xFF4A1225)
                            )
                            Text(
                                text = "Ensure they are registered. Enter the email address below to sync their credentials directly from Firebase.",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )

                            var syncEmailText by remember { mutableStateOf("") }
                            LaunchedEffect(viewModel.searchCustomerQuery) {
                                if (viewModel.searchCustomerQuery.contains("@")) {
                                    syncEmailText = viewModel.searchCustomerQuery
                                }
                            }

                            OutlinedTextField(
                                value = syncEmailText,
                                onValueChange = { syncEmailText = it },
                                label = { Text("Customer Email to Sync") },
                                modifier = Modifier.fillMaxWidth().testTag("sync_customer_fallback_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = if (isDark) Color.White else Color.Black,
                                    unfocusedTextColor = if (isDark) Color.White else Color.Black,
                                    focusedBorderColor = Color(0xFFEC407A)
                                )
                            )

                            Button(
                                onClick = { viewModel.managerSyncCustomerByEmail(syncEmailText) },
                                enabled = !viewModel.managerIsSyncing && syncEmailText.contains("@"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC407A)),
                                modifier = Modifier.fillMaxWidth().testTag("sync_customer_fallback_button"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                if (viewModel.managerIsSyncing) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Searching & Syncing...", fontSize = 11.sp)
                                } else {
                                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sync & Register: $syncEmailText", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (viewModel.managerSyncStatusMessage.isNotEmpty()) {
                                Text(
                                    text = viewModel.managerSyncStatusMessage,
                                    color = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (viewModel.managerSyncErrorMessage.isNotEmpty()) {
                                Text(
                                    text = viewModel.managerSyncErrorMessage,
                                    color = Color(0xFFE57373),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        filteredCustomers.forEach { cust ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (viewModel.managerSelectedCustomerEmail == cust.email) {
                                            if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5)
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .clickable { viewModel.managerSelectedCustomerEmail = cust.email }
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = cust.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color.White else Color.Black
                                    )
                                    Text(text = "${cust.email} • Serial: ${cust.cardSerialNumber}", fontSize = 10.sp, color = Color.Gray)
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Badge(containerColor = Color(0xFFEC407A), contentColor = Color.White) {
                                        Text("${cust.stampCount}/8 Stamps")
                                    }
                                    Icon(
                                        imageVector = Icons.Default.EditCalendar,
                                        contentDescription = "Edit User Progress",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dispatch Promotion Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF330C1A) else Color.White
                ),
                border = BorderStroke(1.dp, Color(0xFFEC407A).copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = Color(0xFFEC407A))
                        Text(
                            text = "Push Campaign Broadcaster",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF4A1225)
                        )
                    }

                    Text(
                        text = "Fires a real-time promotion push notification immediately to all customer devices to boost engagement.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    OutlinedTextField(
                        value = promoTitleInput,
                        onValueChange = { promoTitleInput = it },
                        label = { Text("Promotion Tagline") },
                        placeholder = { Text("E.g. Diwali Flash Deal! 🪔") },
                        modifier = Modifier.fillMaxWidth().testTag("manager_promo_title_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDark) Color.White else Color.Black,
                            unfocusedTextColor = if (isDark) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFFEC407A)
                        )
                    )

                    OutlinedTextField(
                        value = promoBodyInput,
                        onValueChange = { promoBodyInput = it },
                        label = { Text("Marketing Description") },
                        placeholder = { Text("Claim double stamps on checks today! Valid till Dec 1.") },
                        modifier = Modifier.fillMaxWidth().testTag("manager_promo_body_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (isDark) Color.White else Color.Black,
                            unfocusedTextColor = if (isDark) Color.White else Color.Black,
                            focusedBorderColor = Color(0xFFEC407A)
                        )
                    )

                    Button(
                        onClick = {
                            if (promoTitleInput.isNotBlank() && promoBodyInput.isNotBlank()) {
                                viewModel.managerSendPromotionPushNotification(promoTitleInput, promoBodyInput)
                                promoTitleInput = ""
                                promoBodyInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC407A)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Broadcast Live Push", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF330C1A) else Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(text = title, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = if (isDark) Color.White else Color.Black)
        }
    }
}
