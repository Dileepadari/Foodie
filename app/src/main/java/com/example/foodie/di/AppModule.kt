 
package com.example.foodie.di

import android.content.Context
import com.example.foodie.data.repository.HomeRepositoryImpl
import com.example.foodie.data.repository.LoginRepositoryImpl
import com.example.foodie.data.repository.UserDataRepositoryImpl
import com.example.foodie.domain.repository.HomeRepository
import com.example.foodie.domain.repository.LoginRepository
import com.example.foodie.domain.repository.UserDataRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideLoginRepository(
        @ApplicationContext context: Context
    ): LoginRepository = LoginRepositoryImpl(context = context)

    @Provides
    @Singleton
    fun providesHomeRepository(): HomeRepository = HomeRepositoryImpl()

    @Provides
    @Singleton
    fun providesUserDataRepository(): UserDataRepository = UserDataRepositoryImpl()




}