package com.example.smartshop1.data.remote

import com.example.smartshop1.domain.model.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Collection par utilisateur
    private fun getProductsCollection() =
        firestore.collection("users")
            .document(auth.currentUser?.uid ?: "")
            .collection("products")

    // CREATE
    suspend fun addProduct(product: Product): Result<String> {
        return try {
            val productWithId = if (product.id.isEmpty()) {
                product.copy(id = getProductsCollection().document().id)
            } else {
                product
            }

            getProductsCollection()
                .document(productWithId.id)
                .set(productWithId)
                .await()

            Result.success(productWithId.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // READ - Temps réel
    fun getProductsRealtime(): Flow<List<Product>> = callbackFlow {
        val listener = getProductsCollection()
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val products = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Product::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                trySend(products)
            }

        awaitClose { listener.remove() }
    }

    // READ - Une seule fois
    suspend fun getProducts(): Result<List<Product>> {
        return try {
            val snapshot = getProductsCollection()
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val products = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Product::class.java)?.copy(id = doc.id)
            }

            Result.success(products)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // UPDATE
    suspend fun updateProduct(product: Product): Result<Unit> {
        return try {
            val updatedProduct = product.copy(updatedAt = System.currentTimeMillis())
            getProductsCollection()
                .document(product.id)
                .set(updatedProduct)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // DELETE
    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            getProductsCollection()
                .document(productId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Synchronisation - Récupérer tous les produits du cloud
    suspend fun syncFromCloud(): Result<List<Product>> {
        return getProducts()
    }
}