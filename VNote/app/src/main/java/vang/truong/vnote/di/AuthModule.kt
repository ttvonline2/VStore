package vang.truong.vnote.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import vang.truong.vnote.data.auth.GoogleAuthRepositoryImpl
import vang.truong.vnote.domain.repository.AuthRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: GoogleAuthRepositoryImpl): AuthRepository
}
