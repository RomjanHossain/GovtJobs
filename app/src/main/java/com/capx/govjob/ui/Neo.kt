package com.capx.govjob.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.capx.govjob.ui.theme.NeoCyan
import com.capx.govjob.ui.theme.NeoGreen
import com.capx.govjob.ui.theme.NeoInk
import com.capx.govjob.ui.theme.NeoMuted
import com.capx.govjob.ui.theme.NeoWhite
import com.capx.govjob.ui.theme.NeoYellow

private const val SHADOW_DP = 5f

/** Chunky offset-black-shadow surface - the core neobrutalist building block. */
@Composable
fun NeoCard(
    modifier: Modifier = Modifier,
    color: Color = NeoWhite,
    padding: Dp = 12.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier.padding(end = 5.dp, bottom = 5.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(NeoInk, topLeft = Offset(SHADOW_DP.dp.toPx(), SHADOW_DP.dp.toPx()))
                }
                .background(color)
                .border(3.dp, NeoInk)
                .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
                .padding(padding),
            content = content
        )
    }
}

@Composable
fun NeoButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = NeoYellow,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(modifier.padding(end = 4.dp, bottom = 4.dp)) {
        Box(
            Modifier
                .drawBehind {
                    if (enabled) drawRect(NeoInk, topLeft = Offset(4.dp.toPx(), 4.dp.toPx()))
                }
                .background(if (enabled) color else NeoMuted)
                .border(3.dp, NeoInk)
                .clickable(enabled = enabled) { onClick() }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text.uppercase(),
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                letterSpacing = 1.sp,
                color = NeoInk
            )
        }
    }
}

@Composable
fun NeoTag(text: String, color: Color = NeoCyan) {
    Box(
        Modifier
            .background(color)
            .border(2.dp, NeoInk)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
    }
}

@Composable
fun NeoField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    onChange: (String) -> Unit
) {
    Column(modifier) {
        Text(label.uppercase(), fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.sp)
        Box(Modifier.padding(top = 6.dp, end = 4.dp, bottom = 4.dp)) {
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(fontSize = 15.sp, color = NeoInk, fontWeight = FontWeight.Medium),
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                cursorBrush = SolidColor(NeoInk),
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind { drawRect(NeoInk, topLeft = Offset(4.dp.toPx(), 4.dp.toPx())) }
                    .background(NeoWhite)
                    .border(3.dp, NeoInk)
                    .padding(12.dp)
            )
        }
    }
}

/** Chunky bordered progress bar with the percentage drawn on top of the fill. */
@Composable
fun NeoProgressBar(
    percent: Int,
    modifier: Modifier = Modifier,
    color: Color = NeoYellow
) {
    val clamped = percent.coerceIn(0, 100)
    val fraction by animateFloatAsState(
        targetValue = clamped / 100f,
        animationSpec = tween(durationMillis = 250),
        label = "progress"
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(30.dp)
            .background(NeoWhite)
            .border(3.dp, NeoInk),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction)
                .background(if (clamped >= 100) NeoGreen else color)
        )
        Text(
            text = if (percent >= 0) "$clamped%" else "PLEASE WAIT",
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            letterSpacing = 1.sp,
            color = NeoInk
        )
    }
}

@Composable
fun NeoSectionTitle(text: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text.uppercase(),
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            letterSpacing = 0.5.sp
        )
    }
}
