package com.example.smartshop1.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartshop1.data.remote.FirestoreRepository
import com.example.smartshop1.domain.model.Product
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProductUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val totalProducts: Int = 0,
    val totalStockValue: Double = 0.0
)

class ProductViewModel : ViewModel() {

    private val firestoreRepository = FirestoreRepository()

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                firestoreRepository.getProductsRealtime().collect { products ->
                    _uiState.update {
                        it.copy(
                            products = products,
                            totalProducts = products.size,
                            totalStockValue = products.sumOf { p -> p.getTotalValue() },
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Erreur de chargement: ${e.message}"
                    )
                }
            }
        }
    }

    fun addProduct(name: String, quantity: Int, price: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val product = Product(
                name = name.trim(),
                quantity = quantity,
                price = price
            )

            if (!product.isValid()) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Données invalides"
                    )
                }
                return@launch
            }

            val result = firestoreRepository.addProduct(product)

            _uiState.update {
                if (result.isSuccess) {
                    it.copy(
                        isLoading = false,
                        successMessage = "Produit ajouté avec succès"
                    )
                } else {
                    it.copy(
                        isLoading = false,
                        error = result.exceptionOrNull()?.message ?: "Erreur lors de l'ajout"
                    )
                }
            }
        }
    }

    fun updateProduct(product: Product, name: String, quantity: Int, price: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val updatedProduct = product.copy(
                name = name.trim(),
                quantity = quantity,
                price = price,
                updatedAt = System.currentTimeMillis()
            )

            if (!updatedProduct.isValid()) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Données invalides"
                    )
                }
                return@launch
            }

            val result = firestoreRepository.updateProduct(updatedProduct)

            _uiState.update {
                if (result.isSuccess) {
                    it.copy(
                        isLoading = false,
                        successMessage = "Produit modifié avec succès"
                    )
                } else {
                    it.copy(
                        isLoading = false,
                        error = result.exceptionOrNull()?.message ?: "Erreur lors de la modification"
                    )
                }
            }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val result = firestoreRepository.deleteProduct(product.id)

            _uiState.update {
                if (result.isSuccess) {
                    it.copy(
                        isLoading = false,
                        successMessage = "Produit supprimé avec succès"
                    )
                } else {
                    it.copy(
                        isLoading = false,
                        error = result.exceptionOrNull()?.message ?: "Erreur lors de la suppression"
                    )
                }
            }
        }
    }

    fun syncWithCloud() {
        _uiState.update {
            it.copy(successMessage = "Synchronisation automatique active")
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}