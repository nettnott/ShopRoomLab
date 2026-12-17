package com.example.shoproomlab.data.dao

import androidx.room.Insert
import androidx.room.Dao
import androidx.room.Query
import com.example.shoproomlab.data.entity.Product
import kotlinx.coroutines.flow.Flow

data class ProductWithCategory(
    val productId: Long,
    val productName: String,
    val price: Double,
    val quantity: Int,
    val categoryName: String
)

@Dao
interface ProductDao : BaseDao<Product> {

    @Query("SELECT * FROM products ORDER BY name")
    suspend fun getAll(): List<Product>

    @Query("SELECT * FROM products ORDER BY name")
    fun getAllFlow(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Long): Product?

    @Query("SELECT * FROM products WHERE categoryId = :categoryId AND price > :minPrice ORDER BY price DESC")
    suspend fun findExpensiveInCategory(categoryId: Long, minPrice: Double): List<Product>

    @Query("SELECT SUM(price * quantity) FROM products")
    suspend fun totalStockCost(): Double?

    @Query("""
        SELECT p.id AS productId, p.name AS productName, p.price, p.quantity, c.title AS categoryName
        FROM products p
        INNER JOIN categories c ON p.categoryId = c.id
        ORDER BY c.title, p.name
    """)
    suspend fun getProductsWithCategory(): List<ProductWithCategory>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int

    @Insert
    suspend fun insertBulk(items: List<Product>)
}