package com.example.sentrypulse_front.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DarkField(
    field: ScanField,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (focused) Color(0xFFEF4444) else Color(0x14FFFFFF),
        animationSpec = tween(200),
        label = "border"
    )
    val labelColor by animateColorAsState(
        targetValue = if (focused) Color(0xFFEF4444) else Color(0x80FFFFFF),
        animationSpec = tween(200),
        label = "label"
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = field.label.uppercase(),
            fontSize = 10.sp,
            color = labelColor,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x08FFFFFF), RoundedCornerShape(10.dp))
                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (field.prefix.isNotEmpty()) {
                Text(
                    text = field.prefix,
                    fontSize = 12.sp,
                    color = Color(0x59FFFFFF),
                    fontFamily = FontFamily.Monospace
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { focused = it.isFocused },
                singleLine = true,
                cursorBrush = SolidColor(Color(0xFFEF4444)),
                visualTransformation = if (field.isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                textStyle = TextStyle(
                    fontSize = 13.sp,
                    color = Color.White,
                    fontFamily = if (field.isMono) FontFamily.Monospace else FontFamily.Default
                ),
                keyboardOptions = KeyboardOptions.Default,
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                text = field.placeholder,
                                fontSize = 13.sp,
                                color = Color(0x40FFFFFF),
                                fontFamily = if (field.isMono) FontFamily.Monospace else FontFamily.Default
                            )
                        }
                        inner()
                    }
                }
            )
        }

        if (field.hint.isNotEmpty()) {
            Text(
                text = field.hint,
                fontSize = 11.sp,
                color = Color(0x59FFFFFF),
                lineHeight = 16.sp
            )
        }
    }
}
