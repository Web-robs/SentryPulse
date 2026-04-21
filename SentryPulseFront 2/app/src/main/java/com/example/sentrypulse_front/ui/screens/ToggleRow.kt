package com.example.sentrypulse_front.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ToggleGroup(
    options: List<ScanToggle>,
    values: Map<String, Boolean>,
    onToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0x07FFFFFF), RoundedCornerShape(10.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        options.forEachIndexed { index, toggle ->
            ToggleRow(
                toggle = toggle,
                checked = values[toggle.key] ?: toggle.defaultOn,
                onCheckedChange = { onToggle(toggle.key, it) }
            )
            if (index < options.lastIndex) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0x14FFFFFF))
                )
            }
        }
    }
}

@Composable
fun ToggleRow(
    toggle: ScanToggle,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = toggle.label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFF0F0F0)
            )
            Text(
                text = toggle.description,
                fontSize = 11.sp,
                color = Color(0x80FFFFFF),
                lineHeight = 15.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.scale(0.82f),
            colors = SwitchDefaults.colors(
                checkedTrackColor = Color(0xFFEF4444),
                checkedThumbColor = Color(0xFF0A0A0A),
                uncheckedTrackColor = Color(0x33FFFFFF),
                uncheckedThumbColor = Color(0xFFFFFFFF),
                checkedBorderColor = Color.Transparent,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
