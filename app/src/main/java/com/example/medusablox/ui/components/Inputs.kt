package com.example.medusablox.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.ui.theme.Cranberry
import com.example.medusablox.ui.theme.Cranberry3
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.Emerald
import com.example.medusablox.ui.theme.Emerald500
import com.example.medusablox.ui.theme.Emerald800
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.GoldPale
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.Muted2
import com.example.medusablox.ui.theme.Muted3
import com.example.medusablox.ui.theme.OutlineSoft
import com.example.medusablox.ui.theme.PineCard2
import com.example.medusablox.ui.theme.PineDeep
import com.example.medusablox.ui.theme.Rose300

enum class HelperTone { NEUTRAL, SUCCESS, ERROR }

@Composable
fun MbTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    optionalHint: String? = null,
    helper: String? = null,
    helperTone: HelperTone = HelperTone.NEUTRAL,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    suffix: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = GoldPale, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            if (optionalHint != null) {
                Text(" $optionalHint", color = Muted2, fontSize = 12.sp)
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            isError = helperTone == HelperTone.ERROR,
            placeholder = { Text(placeholder, color = Muted3, fontSize = 14.sp) },
            suffix = suffix?.let { { Text(it, color = Muted2, fontSize = 12.sp, fontWeight = FontWeight.Bold) } },
            trailingIcon = trailing,
            textStyle = TextStyle(color = Cream, fontSize = 14.sp),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                capitalization = capitalization,
                autoCorrectEnabled = false,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(onAny = { onImeAction?.invoke() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PineDeep.copy(alpha = 0.75f),
                unfocusedContainerColor = PineDeep.copy(alpha = 0.75f),
                disabledContainerColor = PineDeep.copy(alpha = 0.5f),
                errorContainerColor = PineDeep.copy(alpha = 0.75f),
                focusedBorderColor = Gold.copy(alpha = 0.6f),
                unfocusedBorderColor = Gold.copy(alpha = 0.16f),
                errorBorderColor = Rose300.copy(alpha = 0.7f),
                cursorColor = Gold,
                focusedTextColor = Cream,
                unfocusedTextColor = Cream,
                disabledTextColor = Muted,
            ),
        )
        if (helper != null) {
            Text(
                helper,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = when (helperTone) {
                    HelperTone.NEUTRAL -> Muted2
                    HelperTone.SUCCESS -> Emerald
                    HelperTone.ERROR -> Rose300
                },
            )
        }
    }
}

/** Rounded pill chips (Quick Robux presets, status filters). */
@Composable
fun <T> ChoiceChips(
    items: List<T>,
    selected: T?,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items.forEach { item ->
            val on = item == selected
            Text(
                label(item),
                color = if (on) Gold else Cream,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(PillShape)
                    .background(if (on) Gold.copy(alpha = 0.14f) else PineCard2.copy(alpha = 0.8f))
                    .border(1.dp, if (on) Gold.copy(alpha = 0.55f) else OutlineSoft, PillShape)
                    .clickable(role = Role.Tab) { onSelect(item) }
                    .padding(horizontal = 13.dp, vertical = 7.dp),
            )
        }
    }
}

/** Group Fund / Gamepass segmented switch used by the calculator, price list and payment tabs. */
@Composable
fun <T> Segmented(
    items: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    title: (T) -> String,
    modifier: Modifier = Modifier,
    subtitle: ((T) -> String?)? = null,
    activeBrush: (T) -> Brush = { Brush.linearGradient(listOf(Cranberry.copy(alpha = 0.55f), Cranberry3.copy(alpha = 0.45f))) },
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PineDeep.copy(alpha = 0.8f))
            .border(1.dp, OutlineSoft, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items.forEach { item ->
            val on = item == selected
            val shape = RoundedCornerShape(10.dp)
            var m = Modifier
                .weight(1f)
                .clip(shape)
            m = if (on) m.background(activeBrush(item)).border(1.dp, Gold.copy(alpha = 0.3f), shape) else m
            Column(
                m
                    .clickable(role = Role.Tab) { onSelect(item) }
                    .padding(vertical = 8.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    title(item),
                    color = if (on) Color.White else Muted,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                subtitle?.invoke(item)?.let {
                    Text(it, color = if (on) Color.White.copy(alpha = 0.8f) else Muted2, fontSize = 10.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

fun methodBrush(method: OrderMethod): Brush = when (method) {
    OrderMethod.GROUP_FUND -> Brush.linearGradient(listOf(Cranberry.copy(alpha = 0.55f), Cranberry3.copy(alpha = 0.45f)))
    OrderMethod.GAMEPASS -> Brush.linearGradient(listOf(Emerald800.copy(alpha = 0.7f), Emerald500.copy(alpha = 0.25f)))
}
