package com.smartcar.remote.di

import android.content.Context
import com.smartcar.remote.data.network.TcpClient
import com.smartcar.remote.data.repository.ConnectionRepository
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
    fun provideTcpClient(): TcpClient {
        return TcpClient()
    }

    @Provides
    @Singleton
    fun provideConnectionRepository(
        @ApplicationContext context: Context
    ): ConnectionRepository {
        return ConnectionRepository(context)
    }
}
