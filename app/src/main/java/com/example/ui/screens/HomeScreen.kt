package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.data.entity.AppNotification
import com.example.ui.viewmodel.LoyaltyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: LoyaltyViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val user = currentUser ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (user.isDarkModeEnabled) Color(0xFF4A1225) else Color(0xFFFFF0F5)
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card with Welcome & Cardholder tier info
            item {
                HeaderCard(user, viewModel)
            }

            // Expiry/Engagement Banner Indicator
            item {
                ExpiryBanner(user)
            }

            // The main interactive 8-Stamp Board Deck
            item {
                StampBoardCard(user, viewModel)
            }

            // Reward Balance / Cashback Wallet
            item {
                VoucherWalletCard(user, viewModel)
            }

            // Social Sharing / Engagement multiplier card
            item {
                SharingEngagementCard(viewModel)
            }
        }

        // Checkout secure gateway dialog (overlay modal)
        CheckoutDialogOverlay(viewModel)

        // Social Share preview Dialog (overlay modal)
        ShareMessageDialog(viewModel)

        // Secure checkout receipt success overlay
        ReceiptSuccessOverlay(viewModel)
    }
}

@Composable
fun HeaderCard(user: com.example.data.entity.User, viewModel: LoyaltyViewModel) {
    val isDark = user.isDarkModeEnabled
    val primaryText = if (isDark) Color.White else Color(0xFF4A1225)
    val secondaryText = if (isDark) Color(0xFFFFC2CD) else Color(0xFF8C5867)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .padding(end = 12.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(if (isDark) Color(0xFFEC407A) else Color(0xFFFFD1DC))
                .clickable { viewModel.currentScreen = "settings" },
            contentAlignment = Alignment.Center
        ) {
            if (user.profilePictureUrl != null) {
                AsyncImage(
                    model = user.profilePictureUrl,
                    contentDescription = "User Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = (user.name.firstOrNull()?.toString() ?: "U").uppercase(),
                    color = if (isDark) Color(0xFFFFD700) else Color(0xFFEC407A),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        }

        val capitalizedName = remember(user.name) {
            user.name.split(" ", ".", "_")
                .filter { it.isNotEmpty() }
                .joinToString(" ") { word ->
                    word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }
                }
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Welcome, $capitalizedName 😊",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = primaryText
            )
            Text(
                text = "Premium Customer Account Profile",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = secondaryText
            )
        }

        IconButton(
            onClick = { viewModel.currentScreen = "notification_center" },
            modifier = Modifier
                .shadow(2.dp, CircleShape)
                .background(if (isDark) Color(0xFF1C2D26) else Color.White, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications View",
                tint = Color(0xFFFFD700)
            )
        }
    }
}

@Composable
fun ExpiryBanner(user: com.example.data.entity.User) {
    val isDark = user.isDarkModeEnabled
    val progressToGo = 250.0 - user.spentProgress

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF2C1E14) else Color(0xFFFFF7F2)
        ),
        border = BorderStroke(1.dp, Color(0xFFFF6F00).copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Timer,
                contentDescription = "Expiry Alert Clock",
                tint = Color(0xFFFF6F00),
                modifier = Modifier.size(24.dp)
            )

            Column {
                Text(
                    text = "STAMP EXPIRY DISPATCH ALERTS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF6F00),
                    letterSpacing = 1.sp
                )
                val expiryText = if (user.firstStampDate != null) {
                    val expiryTimeMs = user.firstStampDate + (120L * 24 * 60 * 60 * 1000)
                    val msLeft = expiryTimeMs - System.currentTimeMillis()
                    val daysLeft = (msLeft / (24L * 60 * 60 * 1000)).toInt().coerceAtLeast(0)
                    val formatter = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.ENGLISH)
                    val expiryDateStr = formatter.format(java.util.Date(expiryTimeMs))
                    "Your 8-stamp session expires in $daysLeft days on $expiryDateStr. spend ₹${String.format("%.2f", progressToGo)} to lock next stamp progress secure!"
                } else {
                    "Your stamp session expires 120 days after your first stamp. spend ₹${String.format("%.2f", progressToGo)} to earn your first stamp and start your session!"
                }
                Text(
                    text = expiryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = if (isDark) Color(0xFFE5C1B6) else Color(0xFF8F4533)
                )
            }
        }
    }
}

@Composable
fun StampBoardCard(user: com.example.data.entity.User, viewModel: LoyaltyViewModel) {
    val isDark = user.isDarkModeEnabled
    val cardBg = if (isDark) Color(0xFF330C1A) else Color.White
    val themeText = if (isDark) Color.White else Color(0xFF4A1225)
    val textMuted = if (isDark) Color(0xFFFFC2CD) else Color(0xFF8C5867)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Your Stamp Deck",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeText
                    )
                    Text(
                        text = "${user.stampCount}/8 Stamps Earned",
                        fontSize = 13.sp,
                        color = textMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Card Serial",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = textMuted.copy(alpha = 0.8f),
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = user.cardSerialNumber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFEC407A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 8-Stamps responsive grid (2 rows of 4 stamps)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (i in 1..4) {
                        StampCircleSlot(index = i, isActive = i <= user.stampCount, isDark)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (i in 5..8) {
                        StampCircleSlot(index = i, isActive = i <= user.stampCount, isDark)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Sub-Progress Linear Gauge to next stamp
            val progressPercent = (user.spentProgress / 250.0).toFloat().coerceIn(0f, 1f)
            val leftAmount = 250.0 - user.spentProgress

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Next Stamp Progress: ₹${String.format("%.2f", user.spentProgress)} spent",
                    fontSize = 11.sp,
                    color = textMuted,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "₹${String.format("%.2f", leftAmount)} to go",
                    fontSize = 11.sp,
                    color = Color(0xFFEC407A),
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progressPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFFFFD700),
                trackColor = if (isDark) Color(0xFF5E172F) else Color(0xFFFFD1DC)
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Each ₹250 spent awards 1 stamp. Completing 8 stamps automatically unlocks an immediate ₹250 instant cashback discount! 🎉",
                fontSize = 10.sp,
                color = textMuted.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                lineHeight = 13.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun StampCircleSlot(index: Int, isActive: Boolean, isDark: Boolean) {
    val colorPrimary = if (isActive) Color(0xFFFFD700) else (if (isDark) Color(0xFF3B0E1D) else Color(0xFFFFF0F5))
    val coinBorder = if (isActive) Color(0xFFFF9E00) else (if (isDark) Color(0xFF6B1B35) else Color(0xFFFFD1DC))

    Box(
        modifier = Modifier
            .size(64.dp)
            .shadow(if (isActive) 6.dp else 1.dp, CircleShape)
            .clip(CircleShape)
            .background(colorPrimary)
            .border(2.dp, coinBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (isActive) {
            // Shiny Golden Coin representation
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Stars,
                    contentDescription = "Active Stamp",
                    tint = Color(0xFFFF8500),
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "STAMP $index",
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFAC5D00)
                )
            }
        } else {
            // Unearned stamp slot
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Circle,
                    contentDescription = "Open Stamp Slot",
                    tint = if (isDark) Color(0xFF5E172F) else Color(0xFFFFC0CB),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "$index",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFFFFC2CD) else Color(0xFF8C5867)
                )
            }
        }
    }
}

@Composable
fun VoucherWalletCard(user: com.example.data.entity.User, viewModel: LoyaltyViewModel) {
    val isDark = user.isDarkModeEnabled
    val cardBg = if (isDark) Color(0xFF330C1A) else Color(0xFFFFF4F6)
    val textPrimary = if (isDark) Color.White else Color(0xFF4A1225)
    val textMuted = if (isDark) Color(0xFFFFC2CD) else Color(0xFF8C5867)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, Color(0xFFEC407A).copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.LocalActivity, contentDescription = null, tint = Color(0xFFEC407A))
                        Text(
                            text = "Cashback Voucher Wallet",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }
                    Text(
                        text = "Accumulated earnings from complete cards",
                        fontSize = 12.sp,
                        color = textMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEC407A).copy(alpha = 0.15f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "SECURED",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFEC407A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Available Discount Balance",
                        fontSize = 11.sp,
                        color = textMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "₹${String.format("%.2f", user.discountBalance)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFEC407A)
                    )
                }

                if (user.discountBalance >= 250.0) {
                    Button(
                        onClick = { viewModel.processRedeemDiscount(250.0) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC407A)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Apply ₹250 Discount", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                } else {
                    OutlinedButton(
                        onClick = { },
                        enabled = false,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors()
                    ) {
                        Text("Need 8 stamps", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SharingEngagementCard(viewModel: LoyaltyViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF4A1225))
    ) {
        Row(
            modifier = Modifier
                .clickable { viewModel.triggerProgressShare() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFF330C1A), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Social Sharing Icons",
                        tint = Color(0xFFFFD700)
                    )
                }

                Column {
                    Text(
                        text = "Share Stamp Success",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Showcase your loyalty tier and earn rewards!",
                        fontSize = 11.sp,
                        color = Color(0xFFFFC2CD)
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFFFD700)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutDialogOverlay(viewModel: LoyaltyViewModel) {
    if (viewModel.showCheckoutDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showCheckoutDialog = false },
            confirmButton = {},
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFFEC407A))
                    Text(
                        text = "SECURE PAYMENT GATEWAY",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF4A1225)
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "AES-256 Bit Transaction Channel Encryption Active",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEC407A),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFF0F5))
                            .padding(vertical = 4.dp)
                    )

                    OutlinedTextField(
                        value = viewModel.payAmountInput,
                        onValueChange = { viewModel.payAmountInput = it },
                        label = { Text("Spent Amount (Rupees, Min ₹250)", color = Color(0xFF8C5867)) },
                        leadingIcon = { Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = Color(0xFFEC407A)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("payment_amount_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF4A1225),
                            unfocusedTextColor = Color(0xFF4A1225),
                            focusedBorderColor = Color(0xFFEC407A),
                            unfocusedBorderColor = Color(0xFFFFD1DC)
                        )
                    )

                    OutlinedTextField(
                        value = viewModel.cardNumberInput,
                        onValueChange = { if (it.length <= 16) viewModel.cardNumberInput = it },
                        label = { Text("Debit/Credit Card Number", color = Color(0xFF8C5867)) },
                        leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color(0xFFEC407A)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("4111 2222 3333 4444", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth().testTag("payment_card_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF4A1225),
                            unfocusedTextColor = Color(0xFF4A1225),
                            focusedBorderColor = Color(0xFFEC407A),
                            unfocusedBorderColor = Color(0xFFFFD1DC)
                        )
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = viewModel.cardExpiryInput,
                            onValueChange = { if (it.length <= 5) viewModel.cardExpiryInput = it },
                            label = { Text("Expiry (MM/YY)", color = Color(0xFF8C5867)) },
                            placeholder = { Text("12/28", color = Color.Gray) },
                            modifier = Modifier.weight(1f).testTag("payment_expiry_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF4A1225),
                                unfocusedTextColor = Color(0xFF4A1225),
                                focusedBorderColor = Color(0xFFEC407A),
                                unfocusedBorderColor = Color(0xFFFFD1DC)
                            )
                        )

                        OutlinedTextField(
                            value = viewModel.cardCvvInput,
                            onValueChange = { if (it.length <= 4) viewModel.cardCvvInput = it },
                            label = { Text("Secure CVV", color = Color(0xFF8C5867)) },
                            placeholder = { Text("123", color = Color.Gray) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("payment_cvv_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF4A1225),
                                unfocusedTextColor = Color(0xFF4A1225),
                                focusedBorderColor = Color(0xFFEC407A),
                                unfocusedBorderColor = Color(0xFFFFD1DC)
                            )
                        )
                    }

                    OutlinedTextField(
                        value = viewModel.cardholderNameInput,
                        onValueChange = { viewModel.cardholderNameInput = it },
                        label = { Text("Cardholder Name", color = Color(0xFF8C5867)) },
                        placeholder = { Text("Manish Rana", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth().testTag("payment_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF4A1225),
                            unfocusedTextColor = Color(0xFF4A1225),
                            focusedBorderColor = Color(0xFFEC407A),
                            unfocusedBorderColor = Color(0xFFFFD1DC)
                        )
                    )

                    if (viewModel.authError.isNotEmpty()) {
                        Text(
                            text = viewModel.authError,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.showCheckoutDialog = false },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEC407A)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = { viewModel.processCheckoutPayment() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC407A)),
                            modifier = Modifier.weight(1.5f),
                            enabled = !viewModel.checkoutProcessing,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (viewModel.checkoutProcessing) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                            } else {
                                Text("Complete Checkout")
                            }
                        }
                    }
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
fun ShareMessageDialog(viewModel: LoyaltyViewModel) {
    if (viewModel.showShareSuccessDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showShareSuccessDialog = false },
            confirmButton = {},
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color(0xFFEC407A))
                    Text("Secure Progression Dispatch", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF4A1225))
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Your accomplishments were converted to a shared visual link! Post this to WhatsApp or and claim double stamps on promotion event cycles.",
                        fontSize = 12.sp,
                        color = Color(0xFF8C5867)
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0F5)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFD1DC))
                    ) {
                        Text(
                            text = viewModel.sharedContentMessage,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFFEC407A),
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    Button(
                        onClick = { viewModel.showShareSuccessDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC407A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Confirm Broadcast")
                    }
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
fun ReceiptSuccessOverlay(viewModel: LoyaltyViewModel) {
    if (viewModel.showSuccessReceipt) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { } // Intercept keys
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFFFD1DC).copy(alpha = 0.8f), RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(Color(0xFFFFF0F5), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFFEC407A), modifier = Modifier.size(36.dp))
                    }

                    Text(
                        text = "TRANSACTION SECURE & COMPLETE",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF4A1225)
                    )

                    Text(
                        text = "A secure gateway receipt has been loaded to your transaction ledger. Stamps have been appended securely in local Room instance.",
                        fontSize = 11.sp,
                        color = Color(0xFF8C5867),
                        textAlign = TextAlign.Center
                    )

                    HorizontalDivider(color = Color(0xFFFFD1DC))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Gateway Status", fontSize = 11.sp, color = Color.Gray)
                            Text("Success (256-SSL)", fontSize = 11.sp, color = Color(0xFFEC407A), fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Encrypted Hash Fingerprint", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                text = viewModel.checkoutResultHash.take(16) + "...",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF4A1225)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.showSuccessReceipt = false
                            viewModel.showCheckoutDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC407A)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Awesome! Back to Stamps")
                    }
                }
            }
        }
    }
}
