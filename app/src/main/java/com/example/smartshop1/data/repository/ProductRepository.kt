package com.example.smartshop1.data.repository

import com.example.smartshop1.data.local.ProductDao
import com.example.smartshop1.data.local.toDomain
import com.example.smartshop1.data.local.toEntity
import com.example.smartshop1.data.remote.FirestoreRepository
import com.example.smartshop1.domain.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductRepository(
    private val productDao: ProductDao,
    private val firestoreRepository: FirestoreRepository
) {

    // READ - Local avec synchronisation en temps réel du cloud
    fun getAllProducts(): Flow<List<Product>> {
        return productDao.getAllProducts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // Statistiques
    fun getProductCount(): Flow<Int> = productDao.getProductCount()

    fun getTotalStockValue(): Flow<Double> {
        return productDao.getTotalStockValue().map { it ?: 0.0 }
    }

    // CREATE
    suspend fun addProduct(product: Product): Result<Unit> {
        return try {
            // Validation
            if (!product.isValid()) {
                return Result.failure(Exception("Données invalides"))
            }

            // Ajouter au cloud
            val result = firestoreRepository.addProduct(product)

            if (result.isSuccess) {
                val productId = result.getOrThrow()
                val productWithId = product.copy(id = productId)

                // Ajouter en local
                productDao.insert(productWithId.toEntity())
                Result.success(Unit)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Erreur inconnue"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // UPDATE
    suspend fun updateProduct(product: Product): Result<Unit> {
        return try {
            // Validation
            if (!product.isValid()) {
                return Result.failure(Exception("Données invalides"))
            }

            // Mettre à jour dans le cloud
            val result = firestoreRepository.updateProduct(product)

            if (result.isSuccess) {
                // Mettre à jour en local
                productDao.update(product.toEntity())
                Result.success(Unit)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Erreur inconnue"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // DELETE
    suspend fun deleteProduct(product: Product): Result<Unit> {
        return try {
            // Supprimer du cloud
            val result = firestoreRepository.deleteProduct(product.id)

            if (result.isSuccess) {
                // Supprimer en local
                productDao.delete(product.toEntity())
                Result.success(Unit)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Erreur inconnue"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // SYNCHRONISATION
    suspend fun syncWithCloud(): Result<Unit> {
        return try {
            val result = firestoreRepository.syncFromCloud()

            if (result.isSuccess) {
                val products = result.getOrThrow()

                // Remplacer les données locales par les données du cloud
                productDao.deleteAll()
                productDao.insertAll(products.map { it.toEntity() })

                Result.success(Unit)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Erreur de synchronisation"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Écouter les changements en temps réel du cloud
    fun observeCloudChanges(): Flow<List<Product>> {
        return firestoreRepository.getProductsRealtime()
    }
}