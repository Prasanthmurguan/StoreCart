package com.storecart.android.feature.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.storecart.android.domain.model.CartItem
import com.storecart.android.domain.model.Order
import com.storecart.android.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class OrdersUiState(val orders: List<Order> = emptyList(), val error: String? = null)

@HiltViewModel
class OrdersViewModel @Inject constructor(private val repository: OrderRepository) : ViewModel() {
    private val _state = MutableStateFlow(OrdersUiState())
    val state = _state.asStateFlow()

    fun observe(username: String) {
        if (username.isBlank()) return
        viewModelScope.launch {
            repository.observeOrders(username).catch { _state.value = _state.value.copy(error = "Couldn't load orders.") }
                .collect { _state.value = OrdersUiState(orders = it) }
        }
    }

    suspend fun place(username: String, address: String, items: List<CartItem>, total: Double): Order =
        repository.placeOrder(username, address, items, total)

    suspend fun get(username: String, id: String): Order? = repository.findOrder(username, id)
}
