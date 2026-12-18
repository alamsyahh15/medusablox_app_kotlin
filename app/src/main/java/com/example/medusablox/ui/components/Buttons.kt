package com.example.medusablox.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.size
import com.example.medusablox.ui.theme.Cranberry
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.CtaBrush
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.OutlineMid
import com.example.medusablox.ui.theme.PineCard3

val PillShape = RoundedCornerShape(50)
val SoftShape = RoundedCornerShape(14.dp)

/** Cranberry gradient call-to-action button (bg-gradient-to-r from-[#b91c1c] ...). */
@Composable
fun CtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    shape: Shape = SoftShape,
    height: Dp = 50.dp,
    fontSize: Int = 15,
) {
    val active = enabled && !loading
    Box(
        modifier = modifier
            .height(height)
            .shadow(if (active) 14.dp else 0.dp, shape, ambientColor = Cranberry, spotColor = Cranberry)
            .clip(shape)
            .background(CtaBrush)
            .border(1.dp, Gold.copy(alpha = 0.3f), shape)
            .alpha(if (active) 1f else 0.45f)
            .clickable(enabled = active, role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
            Text(text, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = fontSize.sp)
        }
    }
}

/** Dark pine outlined button with champagne border. */
@Composable
fun OutlineGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = SoftShape,
    height: Dp = 46.dp,
    textColor: Color = Cream,
    borderColor: Color = OutlineMid,
    background: Color = PineCard3.copy(alpha = 0.75f),
    fontSize: Int = 13,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(background)
            .border(BorderStroke(1.dp, borderColor), shape)
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = textColor, fontWeight = FontWeight.Bold, fontSize = fontSize.sp)
    }
}

/** Small cranberry pill, e.g. "Cek Order" in the top bar. */
@Composable
fun ChipCtaButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .shadow(10.dp, PillShape, ambientColor = Cranberry, spotColor = Cranberry)
            .clip(PillShape)
            .background(CtaBrush)
            .border(1.dp, Gold.copy(alpha = 0.25f), PillShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Muted) {
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(SoftShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(text, color = color, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}
