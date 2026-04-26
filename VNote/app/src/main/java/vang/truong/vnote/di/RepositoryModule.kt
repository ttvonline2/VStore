package vang.truong.vnote.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import vang.truong.vnote.data.repository.NoteRepositoryImpl
import vang.truong.vnote.data.repository.TagRepositoryImpl
import vang.truong.vnote.domain.repository.NoteRepository
import vang.truong.vnote.domain.repository.TagRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): NoteRepository

    @Binds
    @Singleton
    abstract fun bindTagRepository(impl: TagRepositoryImpl): TagRepository
}
