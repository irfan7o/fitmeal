package com.fitmeal.app.data.local.dao

import androidx.room.*
import com.fitmeal.app.data.local.entity.ScannedProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScannedProductDao {
    @Query("SELECT * FROM scanned_products ORDER BY createdAt DESC")
    fun getAllProducts(): Flow<List<ScannedProductEntity>>
    
    @Query("SELECT * FROM scanned_products WHERE id = :id")
    suspend fun getProductById(id: Long): ScannedProductEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ScannedProductEntity): Long
    
    @Delete
    suspend fun deleteProduct(product: ScannedProductEntity)
    
    @Query("DELETE FROM scanned_products")
    suspend fun deleteAllProducts()
}
