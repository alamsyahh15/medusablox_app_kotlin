package com.example.medusablox.ui.screens.orders

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medusablox.data.StoreRepository
import com.example.medusablox.domain.OrderDetails
import com.example.medusablox.domain.OrderStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ------------------------------------------------------------ order detail

data class OrderDetailUiState(val loaded: Boolean = false, val order: OrderDetails? = null)

class OrderDetailViewModel(private val repository: StoreRepository, orderId: Long) : ViewModel() {
    val state: StateFlow<OrderDetailUiState> = repository.observeOrder(orderId)
        .map { OrderDetailUiState(loaded = true, order = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrderDetailUiState())

    /** PoC "Simulasi Admin": changes the status the way the admin panel would. */
    fun simulateStatus(status: OrderStatus) {
        val id = state.value.order?.id ?: return
        viewModelScope.launch { repository.updateStatus(id, status) }
    }
}

// --------------------------------------------------------------- my orders

data class MyOrdersUiState(
    val loaded: Boolean = false,
    val all: List<OrderDetails> = emptyList(),
    val filter: OrderStatus? = null,
) {
    val visible: List<OrderDetails> get() = filter?.let { f -> all.filter { it.status == f } } ?: all
}

class MyOrdersViewModel(repository: StoreRepository) : ViewModel() {
    private val filter = MutableStateFlow<OrderStatus?>(null)

    val state: StateFlow<MyOrdersUiState> = combine(repository.observeMyOrders(), filter) { orders, f ->
        MyOrdersUiState(loaded = true, all = orders, filter = f)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyOrdersUiState())

    fun setFilter(status: OrderStatus?) { filter.value = status }
}

// ------------------------------------------------------------- check order

data class CheckOrderUiState(
    val number: String = "",
    val checking: Boolean = false,
    val error: String? = null,
    val foundOrderId: Long? = null,
)

class CheckOrderViewModel(private val repository: StoreRepository) : ViewModel() {
    // Snapshot state so the order-number TextField stays in sync while typing.
    var state by mutableStateOf(CheckOrderUiState())
        private set

    private inline fun update(block: (CheckOrderUiState) -> CheckOrderUiState) {
        state = block(state)
    }

    fun onNumberChange(value: String) =
        update { it.copy(number = value.take(30), error = null) }

    fun check() {
        val number = state.number.trim().uppercase()
        if (number.isEmpty()) {
            update { it.copy(error = "Nomor order wajib diisi") }
            return
        }
        viewModelScope.launch {
            update { it.copy(checking = true, error = null) }
            val id = repository.findOrderIdByNumber(number)
            update {
                if (id == null) it.copy(checking = false, error = "Order $number tidak ditemukan")
                else it.copy(checking = false, foundOrderId = id)
            }
        }
    }

    fun reset() { state = CheckOrderUiState() }
}
