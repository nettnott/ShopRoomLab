package com.example.shoproomlab.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.shoproomlab.data.entity.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao : BaseDao<Category> {

    @Query("SELECT * FROM categories ORDER BY title")
    suspend fun getAll(): List<Category>

    @Query("SELECT * FROM categories ORDER BY title")
    fun getAllFlow(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Long): Category?

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int
}