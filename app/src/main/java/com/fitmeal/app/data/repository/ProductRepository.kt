package com.fitmeal.app.data.repository

import com.fitmeal.app.data.local.dao.ScannedProductDao
import com.fitmeal.app.data.local.entity.toDomain
import com.fitmeal.app.data.local.entity.toEntity
import com.fitmeal.app.domain.model.ScannedProduct
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductRepository(
    private val productDao: ScannedProductDao
) {
    fun getAllProducts(): Flow<List<ScannedProduct>> {
        return productDao.getAllProducts().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    suspend fun getProductById(id: Long): ScannedProduct? {
        return productDao.getProductById(id)?.toDomain()
    }
    
    suspend fun saveProduct(product: ScannedProduct): Long {
        return productDao.insertProduct(product.toEntity())
    }
    
    suspend fun deleteProduct(product: ScannedProduct) {
        productDao.deleteProduct(product.toEntity())
    }
}
