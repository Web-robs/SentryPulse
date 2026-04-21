package com.example.sentrypulse_front.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sentrypulse_front.data.preferences.UserPreferences
import com.example.sentrypulse_front.ui.theme.*
import com.example.sentrypulse_front.viewmodel.AuthViewModel
import com.example.sentrypulse_front.viewmodel.UiState

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit
) {
    // ── Preserved: original state & logic ──────────────────────────────────
    val state by viewModel.loginState.collectAsState()
    val baseUrl = UserPreferences.DEFAULT_BASE_URL
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(state) {
        if (state is UiState.Success) {
            viewModel.resetState()
            onLoginSuccess()
        }
    }
    // ────────────────────────────────────────────────────────────────────────

    var rememberMe by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Globe sits in the top-right corner, ~1/3 clipped off-screen
        RotatingGlobe(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 90.dp, y = (-50).dp),
            globeSize = 260.dp
        )

        // Scrollable content column
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Spacer(Modifier.height(60.dp))

            // "Secure Access" pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(LoginPillFill)
                    .border(1.dp, LoginPillBorder, RoundedCornerShape(100.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = LoginPrimaryRed,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    "SECURE ACCESS",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Medium,
                    color = LoginPrimaryRed,
                    letterSpacing = 1.2.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            // Headline: "Welcome to\nSentryPulse"
            Text(
                text = buildAnnotatedString {
                    append("Welcome to\n")
                    withStyle(SpanStyle(color = LoginPrimaryRed)) {
                        append("SentryPulse")
                    }
                },
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = (-0.8).sp,
                lineHeight = 40.sp
            )

            Spacer(Modifier.height(12.dp))

            // Subheadline
            Text(
                text = "Sign in to continue monitoring your network.",
                fontSize = 14.sp,
                color = LoginTextSecondary,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(36.dp))

            // Username field
            LoginTextField(
                value = username,
                onValueChange = { username = it },
                placeholder = "Username or email",
                leadingIcon = {
                    Icon(
                        Icons.Outlined.Person,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )

            Spacer(Modifier.height(12.dp))

            // Password field
            LoginTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Password",
                leadingIcon = {
                    Icon(
                        Icons.Outlined.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = LoginTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None
                                       else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(Modifier.height(16.dp))

            // Remember me + Forgot password row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { rememberMe = !rememberMe },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (rememberMe) LoginPrimaryRed else Color.Transparent)
                            .border(
                                1.5.dp,
                                if (rememberMe) LoginPrimaryRed else LoginInputBorderIdle,
                                RoundedCornerShape(3.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (rememberMe) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Text(
                        "Remember me",
                        fontSize = 13.sp,
                        color = LoginTextSecondary
                    )
                }

                Text(
                    "Forgot password?",
                    fontSize = 13.sp,
                    color = LoginPrimaryRed,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* no-op: wire up separately */ }
                )
            }

            // Error message (preserved)
            if (state is UiState.Error) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = (state as UiState.Error).message,
                    color = LoginPrimaryRed,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(28.dp))

            // Primary gradient "Sign In" button
            GradientSignInButton(
                isLoading = state is UiState.Loading,
                onClick = { viewModel.login(baseUrl.trim(), username.trim(), password) }
            )

            Spacer(Modifier.height(24.dp))

            // OR divider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = LoginInputBorderIdle
                )
                Text(
                    "OR",
                    fontSize = 12.sp,
                    color = LoginTextTertiary,
                    letterSpacing = 1.2.sp
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = LoginInputBorderIdle
                )
            }

            Spacer(Modifier.height(20.dp))

            // Biometric button
            OutlinedButton(
                onClick = { /* biometric handler — wired externally */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x59EF4444)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LoginPrimaryRed)
            ) {
                Icon(
                    Icons.Outlined.Fingerprint,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Use biometric login",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(40.dp))

            // Footer
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = LoginTextTertiary)) {
                        append("New to SentryPulse? ")
                    }
                    withStyle(SpanStyle(color = LoginPrimaryRed)) {
                        append("Request access")
                    }
                },
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ── Login-specific text field with animated focus border + glow ring ────────

@Composable
private fun LoginTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: @Composable () -> Unit,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (focused) LoginPrimaryRed else LoginInputBorderIdle,
        animationSpec = tween(200),
        label = "inputBorder"
    )

    // Outer Box: adds 4dp space on all sides for the glow ring
    Box(modifier = Modifier.fillMaxWidth()) {
        // Focus glow ring (drawn behind the text field)
        if (focused) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)   // 52dp field + 4dp top + 4dp bottom
                    .offset(y = (-4).dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LoginFocusRing)
            )
        }

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .onFocusChanged { focused = it.isFocused },
            shape = RoundedCornerShape(12.dp),
            placeholder = {
                Text(placeholder, color = LoginTextTertiary, fontSize = 14.sp)
            },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            singleLine = true,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = borderColor,
                unfocusedBorderColor = LoginInputBorderIdle,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = LoginPrimaryRed,
                focusedContainerColor = LoginInputFill,
                unfocusedContainerColor = LoginInputFill,
                focusedLeadingIconColor = LoginPrimaryRed,
                unfocusedLeadingIconColor = LoginTextSecondary,
                focusedTrailingIconColor = LoginPrimaryRed,
                unfocusedTrailingIconColor = LoginTextSecondary
            )
        )
    }
}

// ── Gradient "Sign In" button with red glow shadow ──────────────────────────

@Composable
private fun GradientSignInButton(
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val gradientColors = if (isPressed)
        listOf(Color(0xFFD63030), Color(0xFFA01818))
    else
        listOf(Color(0xFFEF4444), Color(0xFFB91C1C))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(12.dp),
                ambientColor = LoginGlow,
                spotColor = LoginGlow
            )
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(gradientColors))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                enabled = !isLoading,
                onClick = onClick
            )
            .height(52.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Sign In",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ── Preserved: shared text field colors used by other screens ───────────────

@Composable
fun sentryTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Primary,
    unfocusedBorderColor = Divider,
    focusedLabelColor = Primary,
    unfocusedLabelColor = OnSurfaceVariant,
    focusedTextColor = OnBackground,
    unfocusedTextColor = OnBackground,
    cursorColor = Primary
)
