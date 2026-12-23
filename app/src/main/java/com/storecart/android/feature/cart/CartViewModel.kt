package com.storecart.android.feature.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.storecart.android.domain.model.AddToCartResult
import com.storecart.android.domain.model.CartItem
import com.storecart.android.domain.model.Product
import com.storecart.android.domain.usecase.AddToCartUseCase
import com.storecart.android.domain.usecase.CalculateCartSummaryUseCase
import com.storecart.android.domain.usecase.ObserveCartItemsUseCase
import com.storecart.android.domain.usecase.RemoveCartItemUseCase
import com.storecart.android.domain.usecase.UpdateCartQuantityUseCase
import com.storecart.android.domain.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val subtotal: Double = 0.0,
    val itemCount: Int = 0,
    val message: String? = null,
    val selectedProductIds: Set<Int> = emptySet()
)

@HiltViewModel
class CartViewModel @Inject constructor(
    observeCartItems: ObserveCartItemsUseCase,
    private val addToCart: AddToCartUseCase,
    private val updateQuantity: UpdateCartQuantityUseCase,
    private val removeItem: RemoveCartItemUseCase,
    private val calculateSummary: CalculateCartSummaryUseCase,
    private val cartRepository: CartRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CartUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeCartItems().catch {
                _uiState.update { state -> state.copy(message = "Couldn't load your cart.") }
            }.collect { items ->
                val summary = calculateSummary(items)
                _uiState.update {
                    val selected = if (it.selectedProductIds.isEmpty() && it.items.isEmpty()) items.map { item -> item.productId }.toSet()
                        else it.selectedProductIds.intersect(items.map { item -> item.productId }.toSet())
                    it.copy(items = items, subtotal = summary.subtotal, itemCount = summary.itemCount, selectedProductIds = selected)
                }
            }
        }
    }

    fun add(product: Product, quantity: Int = 1) {
        viewModelScope.launch {
            try {
                val message = when (addToCart(product, quantity)) {
                    AddToCartResult.ADDED -> "Added to cart"
                    AddToCartResult.OUT_OF_STOCK -> "This item is out of stock"
                    AddToCartResult.QUANTITY_LIMIT_REACHED -> "Cart quantity cannot exceed available stock"
                }
                _uiState.update { it.copy(message = message) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update { it.copy(message = "Couldn't update your cart. Try again.") }
            }
        }
    }

    fun setQuantity(productId: Int, quantity: Int) {
        viewModelScope.launch {
            try {
                updateQuantity(productId, quantity)
                _uiState.update { it.copy(message = null) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update { it.copy(message = "Couldn't update quantity. Try again.") }
            }
        }
    }

    fun remove(productId: Int) {
        viewModelScope.launch {
            try {
                removeItem(productId)
                _uiState.update { it.copy(message = "Item removed from cart") }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update { it.copy(message = "Couldn't remove this item. Try again.") }
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(message = null) }
    fun toggleSelected(productId: Int) = _uiState.update { state ->
        state.copy(selectedProductIds = if (productId in state.selectedProductIds) state.selectedProductIds - productId else state.selectedProductIds + productId)
    }
    fun selectAll(selected: Boolean) = _uiState.update { state -> state.copy(selectedProductIds = if (selected) state.items.map { it.productId }.toSet() else emptySet()) }
    fun clearAfterOrder() { viewModelScope.launch { cartRepository.clear() } }
    fun removePurchased(productIds: Set<Int>) { viewModelScope.launch { productIds.forEach { cartRepository.remove(it) } } }
}
