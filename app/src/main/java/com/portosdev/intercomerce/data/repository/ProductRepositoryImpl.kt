package com.portosdev.intercomerce.data.repository

import com.portosdev.intercomerce.core.network.safeApiCall
import com.portosdev.intercomerce.data.local.dao.ProductDao
import com.portosdev.intercomerce.data.mapper.toDomain
import com.portosdev.intercomerce.data.mapper.toEntity
import com.portosdev.intercomerce.data.remote.api.ProductApiService
import com.portosdev.intercomerce.domain.model.Product
import com.portosdev.intercomerce.domain.repository.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val apiService: ProductApiService,
    private val productDao: ProductDao
) : ProductRepository {

    override suspend fun getProducts(limit: Int, skip: Int): Result<List<Product>> = withContext(Dispatchers.IO) {
        val remoteResult = safeApiCall {
            apiService.getProducts(limit = limit, skip = skip).products
        }

        remoteResult.fold(
            onSuccess = { remoteProducts ->
                productDao.upsertProducts(remoteProducts.map { it.toEntity() })
                Result.success(remoteProducts.map { it.toDomain() })
            },
            onFailure = { throwable ->
                val cachedProducts = productDao.getProducts(limit = limit, skip = skip).map { it.toDomain() }
                if (cachedProducts.isNotEmpty()) {
                    Result.success(cachedProducts)
                } else {
                    Result.failure(throwable)
                }
            }
        )
    }

    override suspend fun searchProducts(query: String, limit: Int, skip: Int): Result<List<Product>> = withContext(Dispatchers.IO) {
        val normalizedQuery = query.trim()
        val remoteResult = safeApiCall {
            apiService.searchProducts(query = normalizedQuery, limit = limit, skip = skip).products
        }

        remoteResult.fold(
            onSuccess = { remoteProducts ->
                productDao.upsertProducts(remoteProducts.map { it.toEntity() })
                Result.success(remoteProducts.map { it.toDomain() })
            },
            onFailure = { throwable ->
                val cachedProducts = productDao.searchProducts(
                    query = normalizedQuery,
                    limit = limit,
                    skip = skip
                ).map { it.toDomain() }

                if (cachedProducts.isNotEmpty()) {
                    Result.success(cachedProducts)
                } else {
                    Result.failure(throwable)
                }
            }
        )
    }

    override suspend fun getProductById(id: Int): Result<Product> = withContext(Dispatchers.IO) {
        val remoteResult = safeApiCall {
            apiService.getProductById(id = id)
        }

        remoteResult.fold(
            onSuccess = { remoteProduct ->
                productDao.upsertProduct(remoteProduct.toEntity())
                Result.success(remoteProduct.toDomain())
            },
            onFailure = { throwable ->
                val cachedProduct = productDao.getProductById(id = id)?.toDomain()
                if (cachedProduct != null) {
                    Result.success(cachedProduct)
                } else {
                    Result.failure(throwable)
                }
            }
        )
    }
}
