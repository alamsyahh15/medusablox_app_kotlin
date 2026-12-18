package com.example.medusablox.ui.screens.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medusablox.ui.common.appViewModel
import com.example.medusablox.ui.components.CtaButton
import com.example.medusablox.ui.components.HelperTone
import com.example.medusablox.ui.components.MbTextField
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.PineCard2

/** Bottom-sheet version of CheckOrderDialog.tsx. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckOrderSheet(onDismiss: () -> Unit, onFound: (Long) -> Unit) {
    val vm = appViewModel(key = "check-order") { CheckOrderViewModel(it.repository) }
    val state = vm.state
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(state.foundOrderId) {
        state.foundOrderId?.let { id ->
            vm.reset()
            onFound(id)
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            vm.reset()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = PineCard2,
        contentColor = Cream,
        scrimColor = Color.Black.copy(alpha = 0.62f),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Cek Order 🔎", color = Cream, fontSize = 19.sp, fontWeight = FontWeight.Black)
            Text("Masukkan nomor order untuk melihat status pesanan.", color = Muted, fontSize = 13.sp)
            MbTextField(
                value = state.number,
                onValueChange = vm::onNumberChange,
                label = "Nomor Order",
                placeholder = "ORD-12345678",
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Search,
                onImeAction = vm::check,
                helper = state.error ?: "Contoh order dari website: ORD-SEED0000",
                helperTone = if (state.error != null) HelperTone.ERROR else HelperTone.NEUTRAL,
            )
            CtaButton("Cek Status", vm::check, Modifier.fillMaxWidth(), loading = state.checking)
            Text("Order tersimpan lokal (SQLite), belum terhubung ke server.", color = Gold.copy(alpha = 0.6f), fontSize = 11.sp)
        }
    }
}
