package com.example.smartshop1.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.smartshop1.domain.model.Product

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val quantity: Int,
    val price: Double,
    val createdAt: Long,
    val updatedAt: Long
)

// Extensions pour convertir entre Entity et Domain Model
fun ProductEntity.toDomain(): Product {
    return Product(
        id = id,
        name = name,
        quantity = quantity,
        price = price,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Product.toEntity(): ProductEntity {
    return ProductEntity(
        id = id,
        name = name,
        quantity = quantity,
        price = price,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}