package com.storecart.android.feature.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.storecart.android.domain.model.Product
import com.storecart.android.domain.model.ProductCategory
import com.storecart.android.domain.usecase.GetProductCategoriesUseCase
import com.storecart.android.domain.usecase.GetProductsByCategoryUseCase
import com.storecart.android.domain.usecase.GetProductsUseCase
import com.storecart.android.domain.usecase.SearchProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductCatalogUiState(
    val products: List<Product> = emptyList(),
    val categories: List<ProductCategory> = emptyList(),
    val selectedCategory: String? = null,
    val query: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ProductCatalogViewModel @Inject constructor(
    private val getProducts: GetProductsUseCase,
    private val getCategories: GetProductCategoriesUseCase,
    private val getProductsByCategory: GetProductsByCategoryUseCase,
    private val searchProducts: SearchProductsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProductCatalogUiState())
    val uiState = _uiState.asStateFlow()
    private var productsJob: Job? = null
    private var searchJob: Job? = null

    init {
        loadCategories()
        loadProducts()
    }

    fun onQueryChanged(query: String) {
        _uiState.update { it.copy(query = query, selectedCategory = null) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadProducts()
        }
    }

    fun onCategorySelected(category: ProductCategory?) {
        searchJob?.cancel()
        _uiState.update { it.copy(query = "", selectedCategory = category?.slug) }
        loadProducts()
    }

    fun retry() = loadProducts()

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                val categories = getCategories()
                _uiState.update { it.copy(categories = categories) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                // Product browsing remains available when the categories endpoint is down.
            }
        }
    }

    private fun loadProducts() {
        productsJob?.cancel()
        productsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val state = _uiState.value
                val products = when {
                    state.query.isNotBlank() -> searchProducts(state.query.trim())
                    state.selectedCategory != null -> getProductsByCategory(state.selectedCategory)
                    else -> getProducts()
                }
                _uiState.update { it.copy(products = products, isLoading = false) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Couldn't load products. Check your connection and try again.")
                }
            }
        }
    }
}
