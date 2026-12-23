package com.storecart.android.feature.products

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.storecart.android.domain.model.Product
import com.storecart.android.domain.usecase.GetProductDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductDetailsUiState(
    val product: Product? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val quantity: Int = 1
)

@HiltViewModel
class ProductDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProductDetails: GetProductDetailsUseCase
) : ViewModel() {
    private val productId: Int = checkNotNull(savedStateHandle["productId"])
    private val _uiState = MutableStateFlow(ProductDetailsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadProduct()
    }

    fun increaseQuantity() {
        val product = _uiState.value.product ?: return
        _uiState.value = _uiState.value.copy(
            quantity = (_uiState.value.quantity + 1).coerceAtMost(product.stock)
        )
    }

    fun decreaseQuantity() {
        _uiState.value = _uiState.value.copy(quantity = (_uiState.value.quantity - 1).coerceAtLeast(1))
    }

    fun retry() = loadProduct()

    private fun loadProduct() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val product = getProductDetails(productId)
                _uiState.value = _uiState.value.copy(
                    product = product,
                    quantity = if (product.stock > 0) 1 else 0,
                    isLoading = false
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Couldn't load this product. Check your connection and try again."
                )
            }
        }
    }
}
