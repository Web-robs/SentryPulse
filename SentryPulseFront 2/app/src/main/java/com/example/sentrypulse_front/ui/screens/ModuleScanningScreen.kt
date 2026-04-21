package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ModuleScanningScreen(
    config: ModuleConfig,
    target: String,
    error: String? = null,
    onCancel: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A))
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.TopEnd)
                .background(Brush.radialGradient(listOf(Color(0x38EF4444), Color.Transparent)))
        )

        Column(modifier = Modifier.fillMaxSize()) {
            ModuleTopBar(config = config, onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (error != null) {
                    ErrorCard(error)
                } else {
                    ScanProgressCard(
                        target = target,
                        scanLogs = config.scanLogs
                    )

                    LiveFindingsPlaceholder()
                }

                Spacer(Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0x59EF4444), RoundedCornerShape(12.dp))
                        .background(Color.Transparent, RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onCancel
                        )
                        .height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cancel Scan",
                        color = Color(0xFFEF4444),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x1AEF4444), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0x59EF4444), RoundedCornerShape(12.dp))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Scan Failed",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFEF4444)
            )
            Text(
                text = message,
                fontSize = 13.sp,
                color = Color(0x80FFFFFF),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun LiveFindingsPlaceholder() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "LIVE FINDINGS",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0x59FFFFFF),
            letterSpacing = 1.5.sp
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x07FFFFFF), RoundedCornerShape(10.dp))
                .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(10.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "scanning… more findings will stream in",
                fontSize = 12.sp,
                color = Color(0x40FFFFFF),
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
            )
        }
    }
}
