package com.example.medusablox.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medusablox.ui.theme.Amber300
import com.example.medusablox.ui.theme.Cranberry
import com.example.medusablox.ui.theme.CtaBrush
import com.example.medusablox.ui.theme.Emerald
import com.example.medusablox.ui.theme.Emerald400
import com.example.medusablox.ui.theme.Emerald500
import com.example.medusablox.ui.theme.EmeraldSoft
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.Muted2

/** Guided "order quest" stepper (OrderQuestStepper on the website). */
@Composable
fun OrderStepper(steps: List<String>, current: Int, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        steps.forEachIndexed { index, label ->
            val done = index < current
            val active = index == current
            Column(Modifier.width(64.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                var dot = Modifier.size(26.dp)
                if (active) dot = dot.shadow(10.dp, CircleShape, ambientColor = Cranberry, spotColor = Cranberry)
                dot = dot.clip(CircleShape)
                dot = when {
                    done -> dot.background(Emerald500.copy(alpha = 0.25f)).border(1.dp, Emerald400.copy(alpha = 0.5f), CircleShape)
                    active -> dot.background(CtaBrush).border(1.dp, Gold.copy(alpha = 0.5f), CircleShape)
                    else -> dot.background(Color.White.copy(alpha = 0.04f)).border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                }
                Box(dot, contentAlignment = Alignment.Center) {
                    Text(
                        if (done) "✓" else "${index + 1}",
                        color = when {
                            done -> Emerald
                            active -> Color.White
                            else -> Muted2
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Text(
                    label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    color = when {
                        done -> EmeraldSoft
                        active -> Gold
                        else -> Muted2
                    },
                )
            }
            if (index < steps.lastIndex) {
                val connectorDone = index < current
                Box(
                    Modifier
                        .weight(1f)
                        .padding(top = 12.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (connectorDone) Brush.horizontalGradient(listOf(Emerald400, Amber300))
                            else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.1f)))
                        )
                )
            }
        }
    }
}
