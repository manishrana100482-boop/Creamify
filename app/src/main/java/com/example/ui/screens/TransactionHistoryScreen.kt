package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.Transaction
import com.example.ui.viewmodel.LoyaltyViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(viewModel: LoyaltyViewModel) {
    val transactions by viewModel.userTransactions.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isDark = currentUser?.isDarkModeEnabled == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5))
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Receipts & Audits",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isDark) Color.White else Color(0xFF4A1225)
        )
        Text(
            text = "Secure SHA-256 Ledger of Card Transactions",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (isDark) Color(0xFFFFC2CD) else Color(0xFF8C5867)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (transactions.isEmpty()) {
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
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = "No receipts",
                        tint = Color.Gray,
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "No recorded transactions yet.",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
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
                items(transactions) { tx ->
                    TransactionItemRow(tx, isDark)
                }
            }
        }
    }
}

@Composable
fun TransactionItemRow(tx: Transaction, isDark: Boolean) {
    var expanded by remember { mutableStateOf(false) }

    val formatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val dateString = formatter.format(Date(tx.timestamp))

    val isPurchase = tx.category == "PURCHASE"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF330C1A) else Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isDark) Color(0xFF4A1225) else Color(0xFFFFF0F5)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPurchase) Icons.Default.AddCard else Icons.Default.LocalOffer,
                            contentDescription = null,
                            tint = Color(0xFFEC407A),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = if (isPurchase) "Gateway Purchase" else "Voucher Cash Redeem",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF4A1225)
                        )
                        Text(
                            text = dateString,
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = if (isPurchase) "₹${String.format("%.2f", tx.amount)}" else "-₹${String.format("%.2f", tx.amount)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFEC407A)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Encrypted",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = "ENCRYPTED",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .background(
                            if (isDark) Color(0xFF260511) else Color(0xFFFFF7F9),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = if (isDark) Color(0xFF5E172F) else Color(0xFFFFD1DC))

                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Stamps Transition", fontSize = 11.sp, color = Color.Gray)
                        Text("${tx.stampBefore} ➔ ${tx.stampAfter} Stamps", fontSize = 11.sp, color = if (isDark) Color.White else Color.Black, fontWeight = FontWeight.Bold)
                    }

                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Discount Balance Updated", fontSize = 11.sp, color = Color.Gray)
                        Text("+₹${String.format("%.2f", tx.discountApplied)}", fontSize = 11.sp, color = Color(0xFFEC407A), fontWeight = FontWeight.Bold)
                    }

                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Secure Connection", fontSize = 11.sp, color = Color.Gray)
                        Text("SSL Secure Handshake", fontSize = 11.sp, color = Color(0xFFEC407A), fontWeight = FontWeight.SemiBold)
                    }

                    Column {
                        Text("Cryptographic Verification Digest (SHA-256)", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tx.transactionHash,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFFF9E00),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isDark) Color(0xFF260511) else Color(0xFFFFEFF2))
                                .padding(8.dp),
                            lineHeight = 13.sp
                        )
                    }

                    if (tx.notes.isNotEmpty()) {
                        Text(
                            text = "Notes: ${tx.notes}",
                            fontSize = 11.sp,
                            color = if (isDark) Color(0xFFFFC2CD) else Color(0xFF8C5867)
                        )
                    }
                }
            }
        }
    }
}
