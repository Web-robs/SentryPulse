package com.example.sentrypulse_front.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.sentrypulse_front.ui.theme.*

@Composable
fun BiometricScreen(
    onSuccess: () -> Unit,
    onFallbackToLogin: () -> Unit
) {
    val context = LocalContext.current
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isAuthenticating by remember { mutableStateOf(false) }

    val biometricManager = BiometricManager.from(context)
    val canUseBiometric = biometricManager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
    ) == BiometricManager.BIOMETRIC_SUCCESS

    fun launchBiometric() {
        if (!canUseBiometric) { onSuccess(); return }
        isAuthenticating = true
        errorMsg = null

        val executor = ContextCompat.getMainExecutor(context)
        val activity = context as FragmentActivity

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                isAuthenticating = false
                onSuccess()
            }
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                isAuthenticating = false
                if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                    errorCode == BiometricPrompt.ERROR_USER_CANCELED
                ) {
                    onFallbackToLogin()
                } else {
                    errorMsg = errString.toString()
                }
            }
            override fun onAuthenticationFailed() {
                isAuthenticating = false
                errorMsg = "Authentication failed. Try again."
            }
        }

        val prompt = BiometricPrompt(activity, executor, callback)
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("SentryPulse")
            .setSubtitle("Verify your identity to continue")
            .setDescription("Use your fingerprint or Face ID")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        prompt.authenticate(info)
    }

    LaunchedEffect(Unit) { launchBiometric() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        ) {
            // App name
            Text(
                text = "SentryPulse",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Primary,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Biometric Authentication",
                fontSize = 14.sp,
                color = OnSurfaceVariant
            )

            Spacer(Modifier.height(48.dp))

            // Two method cards
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                BiometricMethodCard(
                    label = "Fingerprint",
                    isAuthenticating = isAuthenticating,
                    modifier = Modifier.weight(1f),
                    onClick = { launchBiometric() }
                ) { color, size, pulse ->
                    FingerprintIcon(color = color, size = size, pulse = pulse)
                }

                BiometricMethodCard(
                    label = "Face ID",
                    isAuthenticating = isAuthenticating,
                    modifier = Modifier.weight(1f),
                    onClick = { launchBiometric() }
                ) { color, size, pulse ->
                    FaceIdIcon(color = color, size = size, pulse = pulse)
                }
            }

            Spacer(Modifier.height(36.dp))

            // Authenticate button
            Button(
                onClick = { launchBiometric() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = OnPrimary
                )
            ) {
                Text(
                    text = if (isAuthenticating) "Authenticating…" else "Authenticate",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(16.dp))

            // Error message
            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    color = SeverityCritical,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
            }

            // Fallback
            TextButton(onClick = onFallbackToLogin) {
                Text(
                    text = "Use Password Instead",
                    color = OnSurfaceVariant,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun BiometricMethodCard(
    label: String,
    isAuthenticating: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: @Composable (color: Color, size: Dp, pulse: Float) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val iconColor = if (isAuthenticating) Primary else Primary.copy(alpha = 0.85f)
    val borderColor = Primary.copy(alpha = if (isAuthenticating) glowAlpha + 0.2f else glowAlpha)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceVariant)
            .border(
                width = 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 28.dp, horizontal = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.scale(if (isAuthenticating) pulse else 1f)
        ) {
            icon(iconColor, 64.dp, if (isAuthenticating) pulse else 1f)
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = OnSurface
        )
    }
}

@Composable
private fun FingerprintIcon(color: Color, size: Dp, pulse: Float) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = Stroke(width = w * 0.055f, cap = StrokeCap.Round)

        // 5 arcs — classic fingerprint ridges, each slightly wider
        val arcs = listOf(
            Pair(w * 0.18f, 195f to 150f),
            Pair(w * 0.28f, 200f to 140f),
            Pair(w * 0.38f, 205f to 130f),
            Pair(w * 0.47f, 210f to 120f),
            Pair(w * 0.56f, 215f to 110f),
        )

        arcs.forEach { (radius, sweepPair) ->
            val (startAngle, sweepAngle) = sweepPair
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(cx - radius, cy - radius),
                size = Size(radius * 2, radius * 2),
                style = stroke
            )
        }

        // Center dot
        drawCircle(
            color = color,
            radius = w * 0.055f,
            center = Offset(cx, cy)
        )
    }
}

@Composable
private fun FaceIdIcon(color: Color, size: Dp, pulse: Float) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cornerLen = w * 0.22f
        val cornerRadius = w * 0.12f
        val strokeW = w * 0.07f
        val stroke = Stroke(width = strokeW, cap = StrokeCap.Round)
        val innerStroke = Stroke(width = strokeW * 0.75f, cap = StrokeCap.Round)
        val pad = w * 0.06f

        // Corner brackets — top-left
        drawLine(color, Offset(pad, pad + cornerRadius), Offset(pad, pad + cornerLen), strokeW, StrokeCap.Round)
        drawLine(color, Offset(pad + cornerRadius, pad), Offset(pad + cornerLen, pad), strokeW, StrokeCap.Round)
        drawArc(color, 180f, 90f, false, Offset(pad, pad), Size(cornerRadius * 2, cornerRadius * 2), style = stroke)

        // top-right
        drawLine(color, Offset(w - pad, pad + cornerRadius), Offset(w - pad, pad + cornerLen), strokeW, StrokeCap.Round)
        drawLine(color, Offset(w - pad - cornerRadius, pad), Offset(w - pad - cornerLen, pad), strokeW, StrokeCap.Round)
        drawArc(color, 270f, 90f, false, Offset(w - pad - cornerRadius * 2, pad), Size(cornerRadius * 2, cornerRadius * 2), style = stroke)

        // bottom-left
        drawLine(color, Offset(pad, h - pad - cornerRadius), Offset(pad, h - pad - cornerLen), strokeW, StrokeCap.Round)
        drawLine(color, Offset(pad + cornerRadius, h - pad), Offset(pad + cornerLen, h - pad), strokeW, StrokeCap.Round)
        drawArc(color, 90f, 90f, false, Offset(pad, h - pad - cornerRadius * 2), Size(cornerRadius * 2, cornerRadius * 2), style = stroke)

        // bottom-right
        drawLine(color, Offset(w - pad, h - pad - cornerRadius), Offset(w - pad, h - pad - cornerLen), strokeW, StrokeCap.Round)
        drawLine(color, Offset(w - pad - cornerRadius, h - pad), Offset(w - pad - cornerLen, h - pad), strokeW, StrokeCap.Round)
        drawArc(color, 0f, 90f, false, Offset(w - pad - cornerRadius * 2, h - pad - cornerRadius * 2), Size(cornerRadius * 2, cornerRadius * 2), style = stroke)

        // Eyes
        val eyeY = h * 0.38f
        val eyeRadius = w * 0.055f
        drawCircle(color, eyeRadius, Offset(w * 0.36f, eyeY))
        drawCircle(color, eyeRadius, Offset(w * 0.64f, eyeY))

        // Nose line
        drawLine(
            color = color.copy(alpha = 0.6f),
            start = Offset(w * 0.5f, h * 0.44f),
            end = Offset(w * 0.5f, h * 0.54f),
            strokeWidth = strokeW * 0.6f,
            cap = StrokeCap.Round
        )

        // Smile
        drawArc(
            color = color,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(w * 0.3f, h * 0.52f),
            size = Size(w * 0.4f, h * 0.15f),
            style = innerStroke
        )
    }
}
