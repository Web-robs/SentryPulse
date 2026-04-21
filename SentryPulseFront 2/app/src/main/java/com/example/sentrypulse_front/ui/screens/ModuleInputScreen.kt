package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ModuleInputScreen(
    config: ModuleConfig,
    fieldValues: Map<String, String>,
    onFieldChange: (String, String) -> Unit,
    toggleValues: Map<String, Boolean>,
    onToggleChange: (String, Boolean) -> Unit,
    onScan: () -> Unit,
    onBack: () -> Unit,
    extraContent: (@Composable () -> Unit)? = null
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
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x38EF4444), Color.Transparent)
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            ModuleTopBar(config = config, onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { HeroCard(config) }
                item {
                    Text(
                        text = "NEW SCAN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0x59FFFFFF),
                        letterSpacing = 1.5.sp
                    )
                }
                config.fields.forEach { field ->
                    item(key = field.key) {
                        DarkField(
                            field = field,
                            value = fieldValues[field.key] ?: "",
                            onValueChange = { onFieldChange(field.key, it) }
                        )
                    }
                }
                if (config.options.isNotEmpty()) {
                    item {
                        ToggleGroup(
                            options = config.options,
                            values = toggleValues,
                            onToggle = onToggleChange
                        )
                    }
                }
                if (extraContent != null) {
                    item { extraContent() }
                }
                if (config.recent.isNotEmpty()) {
                    item {
                        Text(
                            text = "RECENT TARGETS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0x59FFFFFF),
                            letterSpacing = 1.5.sp
                        )
                    }
                    config.recent.forEach { target ->
                        item {
                            RecentTargetItem(
                                target = target,
                                onClick = {
                                    val firstField = config.fields.firstOrNull()
                                    if (firstField != null) onFieldChange(firstField.key, target.primary)
                                }
                            )
                        }
                    }
                }
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 20.dp,
                                shape = RoundedCornerShape(12.dp),
                                ambientColor = Color(0x59EF4444),
                                spotColor = Color(0x59EF4444)
                            )
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFEF4444), Color(0xFFB91C1C))
                                ),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onScan
                            )
                            .height(52.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = config.cta.uppercase(),
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
fun ModuleTopBar(config: ModuleConfig, onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0A0A))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Color(0x14FFFFFF), RoundedCornerShape(10.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack
                )
                .align(Alignment.CenterStart),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color(0xFFF0F0F0),
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = config.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF0F0F0)
            )
            Text(
                text = config.subtitle,
                fontSize = 11.sp,
                color = Color(0x80FFFFFF)
            )
        }

        Box(
            modifier = Modifier
                .size(52.dp)
                .align(Alignment.CenterEnd)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(listOf(Color(0x59EF4444), Color.Transparent))
                    )
            )
            RotatingGlobe(modifier = Modifier.fillMaxSize(), globeSize = 52.dp)
        }
    }
}

@Composable
fun HeroCard(config: ModuleConfig) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0x1AEF4444), Color(0x05FFFFFF))
                ),
                RoundedCornerShape(16.dp)
            )
            .border(1.dp, Color(0x38EF4444), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0x1AEF4444), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    config.icon,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = config.heroTitle,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF0F0F0)
            )
            Text(
                text = config.heroDescription,
                fontSize = 13.sp,
                color = Color(0x80FFFFFF),
                lineHeight = 20.sp
            )
            Text(
                text = "POWERED BY ${config.poweredBy.uppercase()}",
                fontSize = 10.sp,
                color = Color(0xFFEF4444),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp
            )
        }
    }
}
