package com.example.smartshop1.domain.model

data class Product(
    val id: String = "",
    val name: String = "",
    val quantity: Int = 0,
    val price: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    // Calcul de la valeur totale pour ce produit
    fun getTotalValue(): Double = quantity * price

    // Validation
    fun isValid(): Boolean = name.isNotBlank() && price > 0 && quantity >= 0

}