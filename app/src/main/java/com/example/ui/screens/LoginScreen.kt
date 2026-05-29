package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.res.painterResource
import com.example.R
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.LoyaltyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: LoyaltyViewModel) {
    val keyboardController = LocalSoftwareKeyboardController.current
    var showFingerprintAuthDialog by remember { mutableStateOf(false) }

    // Gradient elements reflecting premium secure pink and bubblegum palette
    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFC0CB), // Baby Pink
            Color(0xFFFFF0F5)  // Lavender Blush (soft creamy pink)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Logo
            Image(
                painter = painterResource(id = R.drawable.creamify_logo_1779879926606),
                contentDescription = "Creamify App Logo",
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .shadow(8.dp, CircleShape)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Creamify",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF4A1225),
                letterSpacing = 1.sp
            )

            Text(
                text = "Secure Digital Reward Card & Wallet",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF8C5867),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (viewModel.emailVerificationSentTo != null) {
                // Email Verification Screen with dynamic email and a Login button
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(24.dp))
                        .testTag("verification_screen_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF162521))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF2C1E12)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Verification Email Icon",
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Verify Your Email ✉️",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "We have sent you a verification email to ${viewModel.emailVerificationSentTo}. Please verify it and log in.",
                            color = Color(0xFFA2C4B1),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp,
                            modifier = Modifier.testTag("verification_message_text")
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        Button(
                            onClick = {
                                viewModel.emailVerificationSentTo = null
                                viewModel.authError = ""
                                viewModel.isSignUp = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("back_to_login_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1E513D),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Login",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                // Main Authentication Form Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (viewModel.isSignUp) "Create Loyalty Card" else "Loyalty Card Access",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4A1225)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (viewModel.isSignUp) {
                            OutlinedTextField(
                                value = viewModel.nameInput,
                                onValueChange = { viewModel.nameInput = it },
                                label = { Text("Your Registered Name", color = Color(0xFF8C5867)) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User Name Icon", tint = Color(0xFFEC407A)) },
                                modifier = Modifier.fillMaxWidth().testTag("username_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color(0xFF4A1225),
                                    unfocusedTextColor = Color(0xFF4A1225),
                                    focusedBorderColor = Color(0xFFEC407A),
                                    unfocusedBorderColor = Color(0xFFFFD1DC)
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        OutlinedTextField(
                            value = viewModel.emailInput,
                            onValueChange = { viewModel.emailInput = it },
                            label = { Text("Email Address", color = Color(0xFF8C5867)) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email Access Icon", tint = Color(0xFFEC407A)) },
                            modifier = Modifier.fillMaxWidth().testTag("email_input"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF4A1225),
                                unfocusedTextColor = Color(0xFF4A1225),
                                focusedBorderColor = Color(0xFFEC407A),
                                unfocusedBorderColor = Color(0xFFFFD1DC)
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = viewModel.pinInput,
                            onValueChange = { viewModel.pinInput = it },
                            label = { Text("Card Security PIN", color = Color(0xFF8C5867)) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "PIN Lock Icon", tint = Color(0xFFEC407A)) },
                            modifier = Modifier.fillMaxWidth().testTag("pin_input"),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF4A1225),
                                unfocusedTextColor = Color(0xFF4A1225),
                                focusedBorderColor = Color(0xFFEC407A),
                                unfocusedBorderColor = Color(0xFFFFD1DC)
                            )
                        )

                        if (viewModel.authError.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = viewModel.authError,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    keyboardController?.hide()
                                    if (viewModel.isSignUp) {
                                        viewModel.performSignUp()
                                    } else {
                                        viewModel.performLogin()
                                    }
                                },
                                modifier = Modifier
                                    .weight(if (viewModel.isSignUp) 1f else 3.5f)
                                    .height(50.dp)
                                    .testTag("submit_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFEC407A),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = if (viewModel.isSignUp) "Initialize Reward Card" else "Access Card",
                                    fontSize = if (viewModel.isSignUp) 14.sp else 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (!viewModel.isSignUp) {
                                OutlinedButton(
                                    onClick = {
                                        keyboardController?.hide()
                                        showFingerprintAuthDialog = true
                                    },
                                    modifier = Modifier
                                        .size(50.dp)
                                        .testTag("fingerprint_signin_button"),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color(0xFFEC407A)
                                    ),
                                    border = BorderStroke(1.dp, Color(0xFFFFD1DC)),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Fingerprint,
                                        contentDescription = "Sign in using Phone Fingerprint",
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        if (!viewModel.isSignUp) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Forgot PIN / Sign-In Code? 🔑",
                                color = Color(0xFF8C5867),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable {
                                        viewModel.resetEmailInput = viewModel.emailInput
                                        viewModel.resetNewPinInput = ""
                                        viewModel.showResetPinDialog = true
                                    }
                                    .padding(4.dp)
                                    .testTag("forgot_pin_button")
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (viewModel.isSignUp) "Already have a card? Sign In" else "New to Creamify? Create Card",
                            color = Color(0xFFEC407A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable {
                                    viewModel.isSignUp = !viewModel.isSignUp
                                    viewModel.authError = ""
                                }
                                .padding(8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Two-Factor Authentication Modal Simulation (Slides up smoothly)
        AnimatedVisibility(
            visible = viewModel.isVerifying2FA,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .clickable(enabled = false) {}, // intercept clicks
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(24.dp, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF13221E))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(28.dp)
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF2C1E12)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Sms, contentDescription = null, tint = Color(0xFFFFA500), modifier = Modifier.size(36.dp))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "2-Factor Security Challenge",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "We sent a security dispatch to your trusted registered email. Enter the 6-digit cryptographic PIN to verify login.",
                            color = Color(0xFFA2C4B1),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Visual indicator of SMS/Push simulator
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF233A33)),
                            modifier = Modifier.padding(8.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "SIMULATED EMAIL DISPATCH: Code is 🔑 ${viewModel.generated2FACode}",
                                color = Color(0xFFFFD700),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = viewModel.verificationCodeInput,
                            onValueChange = { if (it.length <= 6) viewModel.verificationCodeInput = it },
                            label = { Text("6-Digit Code", color = Color(0xFF88AB9C)) },
                            placeholder = { Text("E.g. 123456", color = Color(0xFF5D7B6C)) },
                            leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = Color(0xFFFFD700)) },
                            modifier = Modifier.fillMaxWidth().testTag("2fa_input"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF1E513D),
                                unfocusedBorderColor = Color(0xFF1C2C27)
                            )
                        )

                        if (viewModel.authError.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = viewModel.authError,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.isVerifying2FA = false
                                    viewModel.authError = ""
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFA2C4B1))
                            ) {
                                Text("Abort")
                            }

                            Button(
                                onClick = { viewModel.verify2FACode() },
                                modifier = Modifier.weight(1.5f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E513D))
                            ) {
                                Text("Verify Identity")
                            }
                        }
                    }
                }
            }
        }

        if (showFingerprintAuthDialog) {
            FingerprintAuthDialog(
                email = viewModel.emailInput,
                viewModel = viewModel,
                onDismiss = { showFingerprintAuthDialog = false }
            )
        }

        if (viewModel.showResetPinDialog) {
            PinRecoveryDialog(
                viewModel = viewModel,
                onDismiss = { viewModel.showResetPinDialog = false }
            )
        }
    }
}

@Composable
fun FingerprintAuthDialog(
    email: String,
    viewModel: LoyaltyViewModel,
    onDismiss: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var isScanning by remember { mutableStateOf(false) }
    var scanStatusMsg by remember { mutableStateOf("Touch the fingerprint sensor preview below to scan") }
    var scanCompleted by remember { mutableStateOf(false) }
    var isErrorState by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Creamify",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF4A1225),
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(
                            if (scanCompleted && !isErrorState) Color(0xFFE8F5E9)
                            else if (isErrorState) Color(0xFFFFEBEE)
                            else Color(0xFFFFF0F5)
                        )
                        .clickable(enabled = !scanCompleted && email.isNotBlank()) {
                            isScanning = true
                            isErrorState = false
                            scanStatusMsg = "Reaching Keystore secure gateway..."
                            
                            // Emulate scanning callback
                            coroutineScope.launch {
                                delay(1200)
                                viewModel.performBiometricLogin(
                                    email = email,
                                    onSuccess = {
                                        scanCompleted = true
                                        isScanning = false
                                        scanStatusMsg = "Unlocked successfully!"
                                        onDismiss()
                                    },
                                    onFailure = { error ->
                                        isErrorState = true
                                        isScanning = false
                                        scanStatusMsg = error
                                    }
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            color = Color(0xFFEC407A),
                            modifier = Modifier.size(80.dp),
                            strokeWidth = 3.dp
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Tap scanner",
                        tint = if (scanCompleted && !isErrorState) Color(0xFF4CAF50)
                               else if (isErrorState) Color(0xFFD32F2F)
                               else Color(0xFFEC407A),
                        modifier = Modifier.size(54.dp)
                    )
                }

                Text(
                    text = scanStatusMsg,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (scanCompleted && !isErrorState) Color(0xFF2E7D32)
                            else if (isErrorState) Color(0xFFC62828)
                            else Color(0xFF8C5867),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !scanCompleted && email.isNotBlank() && !isScanning,
                onClick = {
                    isScanning = true
                    isErrorState = false
                    scanStatusMsg = "Reaching Keystore secure gateway..."
                    
                    coroutineScope.launch {
                        delay(1200)
                        viewModel.performBiometricLogin(
                            email = email,
                            onSuccess = {
                                scanCompleted = true
                                isScanning = false
                                scanStatusMsg = "Unlocked successfully!"
                                onDismiss()
                            },
                            onFailure = { error ->
                                isErrorState = true
                                isScanning = false
                                scanStatusMsg = error
                            }
                        )
                    }
                }
            ) {
                Text("Sign-In", color = Color(0xFFEC407A), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray, fontWeight = FontWeight.Medium)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun PinRecoveryDialog(
    viewModel: LoyaltyViewModel,
    onDismiss: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var emailInput by remember { mutableStateOf(viewModel.resetEmailInput) }
    var resetCodeSentState by remember { mutableStateOf(false) }
    var resetCodeInput by remember { mutableStateOf("") }
    var newPinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var successMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.LockReset, contentDescription = null, tint = Color(0xFFEC407A))
                Text(
                    text = "PIN Secure Reset",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A1225)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!resetCodeSentState) {
                    Text(
                        text = "Enter your registered email address. We'll send a cryptographic recovery action confirmation dispatch to verify account ownership.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 16.sp
                    )

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Registered Email Address") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF4A1225),
                            unfocusedTextColor = Color(0xFF4A1225),
                            focusedBorderColor = Color(0xFFEC407A),
                            unfocusedBorderColor = Color(0xFFFFD1DC)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("recovery_email_input")
                    )

                    if (errorMsg.isNotEmpty()) {
                        Text(text = errorMsg, color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }

                    if (viewModel.isSendingResetLink) {
                        CircularProgressIndicator(
                            color = Color(0xFFEC407A),
                            modifier = Modifier.size(24.dp).align(Alignment.CenterHorizontally)
                        )
                    } else if (viewModel.resetLinkSuccessMsg.isNotEmpty()) {
                        Text(
                            text = viewModel.resetLinkSuccessMsg,
                            color = Color(0xFF2E7D32),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0F5)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "EMAIL RECOVERY DISPATCH ✉️",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEC407A)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Verification dispatch successfully sent to:\n$emailInput",
                                fontSize = 11.sp,
                                color = Color(0xFF4A1225)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Establish your new loyalty card Security PIN:",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    OutlinedTextField(
                        value = resetCodeInput,
                        onValueChange = { resetCodeInput = it },
                        label = { Text("E-mail Verification Token / PIN") },
                        placeholder = { Text("E.g. DISPATCH-CODE") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF4A1225),
                            unfocusedTextColor = Color(0xFF4A1225),
                            focusedBorderColor = Color(0xFFEC407A),
                            unfocusedBorderColor = Color(0xFFFFD1DC)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { newPinInput = it },
                        label = { Text("New Security PIN (6+ chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF4A1225),
                            unfocusedTextColor = Color(0xFF4A1225),
                            focusedBorderColor = Color(0xFFEC407A),
                            unfocusedBorderColor = Color(0xFFFFD1DC)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("recovery_new_pin_input")
                    )

                    if (errorMsg.isNotEmpty()) {
                        Text(text = errorMsg, color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                    if (successMsg.isNotEmpty()) {
                        Text(text = successMsg, color = Color(0xFF2E7D32), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            if (!resetCodeSentState) {
                Button(
                    onClick = {
                        if (emailInput.isBlank()) {
                            errorMsg = "Email address cannot be blank"
                        } else {
                            errorMsg = ""
                            viewModel.sendSecurityPinResetEmail(emailInput)
                            resetCodeSentState = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC407A)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Request Reset Link", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = {
                        if (newPinInput.length < 6) {
                            errorMsg = "PIN must be at least 6 characters"
                        } else if (resetCodeInput.isBlank()) {
                            errorMsg = "Verification Token details required"
                        } else {
                            errorMsg = ""
                            viewModel.resetPinWithCode(
                                email = emailInput,
                                newPin = newPinInput,
                                onSuccess = {
                                    successMsg = "Card Security PIN synchronized!"
                                    coroutineScope.launch {
                                        delay(1600)
                                        viewModel.pinInput = newPinInput
                                        viewModel.emailInput = emailInput
                                        onDismiss()
                                    }
                                },
                                onFailure = { error ->
                                    errorMsg = error
                                }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Apply & Sync PIN", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    viewModel.resetLinkSuccessMsg = ""
                    onDismiss()
                }
            ) {
                Text("Close", color = Color.Gray)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp)
    )
}
