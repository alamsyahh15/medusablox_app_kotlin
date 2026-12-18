package com.example.medusablox.ui.screens.payment

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medusablox.data.StoreRepository
import com.example.medusablox.domain.OrderDetails
import com.example.medusablox.domain.PaymentMethod
import com.example.medusablox.domain.PriceCalculator
import com.example.medusablox.domain.StoreSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PaymentUiState(
    val loaded: Boolean = false,
    val order: OrderDetails? = null,
    val settings: StoreSettings = StoreSettings(),
    val method: PaymentMethod? = null,
    val uploading: Boolean = false,
    val submitting: Boolean = false,
    val error: String? = null,
    val paid: Boolean = false,
) {
    val adminFee: Long get() = PriceCalculator.adminFee(order?.totalPrice ?: 0)
    val payable: Long get() = (order?.totalPrice ?: 0) + adminFee
    val hasProof: Boolean get() = order?.proofPath != null
}

class PaymentViewModel(
    private val repository: StoreRepository,
    private val orderId: Long,
) : ViewModel() {

    private val _state = MutableStateFlow(PaymentUiState())
    val state: StateFlow<PaymentUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(repository.observeOrder(orderId), repository.observeSettings()) { o, st -> o to st }.collect { (order, settings) ->
                _state.update { current ->
                    val defaultMethod = current.method ?: when {
                        settings.qrisAvailable -> PaymentMethod.QRIS
                        settings.bankAvailable -> PaymentMethod.BANK_TRANSFER
                        else -> null
                    }
                    current.copy(loaded = true, order = order, settings = settings, method = defaultMethod)
                }
            }
        }
    }

    fun selectMethod(method: PaymentMethod) = _state.update { it.copy(method = method, error = null) }

    fun onProofPicked(uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch {
            _state.update { it.copy(uploading = true, error = null) }
            try {
                repository.savePaymentProof(orderId, uri)
                _state.update { it.copy(uploading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(uploading = false, error = e.message ?: "Gagal menyimpan bukti") }
            }
        }
    }

    fun confirmPayment() {
        val method = _state.value.method ?: return
        viewModelScope.launch {
            _state.update { it.copy(submitting = true, error = null) }
            try {
                repository.confirmPayment(orderId, method)
                _state.update { it.copy(submitting = false, paid = true) }
            } catch (e: Exception) {
                _state.update { it.copy(submitting = false, error = e.message ?: "Gagal konfirmasi pembayaran") }
            }
        }
    }

    fun consumePaid() = _state.update { it.copy(paid = false) }
}
