package com.portosdev.intercomerce.di

import com.portosdev.intercomerce.data.repository.CartRepositoryImpl
import com.portosdev.intercomerce.data.repository.ProductRepositoryImpl
import com.portosdev.intercomerce.domain.repository.CartRepository
import com.portosdev.intercomerce.domain.repository.ProductRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(
        implementation: ProductRepositoryImpl
    ): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(
        implementation: CartRepositoryImpl
    ): CartRepository
}
