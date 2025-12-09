package com.example.mobile_dev_project.di

import android.content.Context
import androidx.room.Room
import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.dao.ChapterDao
import com.example.mobile_dev_project.data.dao.ReadingProgressDao
import com.example.mobile_dev_project.data.database.BookReaderDatabase
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.data.repository.ReadingProgressRepository
import com.example.mobile_dev_project.data.repository.SearchRepository
import com.example.mobile_dev_project.data.repository.TtsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DatabaseModule::class]
)
object TestDatabaseModule {

    @Provides
    @Singleton
    fun provideInMemoryDatabase(@ApplicationContext context: Context): BookReaderDatabase {
        return Room.inMemoryDatabaseBuilder(
            context,
            BookReaderDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
    }

    @Provides
    fun provideBookDao(database: BookReaderDatabase): BookDao {
        return database.bookDao()
    }

    @Provides
    fun provideChapterDao(database: BookReaderDatabase): ChapterDao {
        return database.chapterDao()
    }

    @Provides
    fun provideReadingProgressDao(database: BookReaderDatabase): ReadingProgressDao {
        return database.readingProgressDao()
    }

    @Provides
    @Singleton
    fun provideBookRepository(bookDao: BookDao): BookRepository {
        return BookRepository(bookDao)
    }

    @Provides
    @Singleton
    fun provideChapterRepository(chapterDao: ChapterDao): ChapterRepository {
        return ChapterRepository(chapterDao)
    }

    @Provides
    @Singleton
    fun provideReadingProgressRepository(readingProgressDao: ReadingProgressDao): ReadingProgressRepository {
        return ReadingProgressRepository(readingProgressDao)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder().build()
    }

    @Provides
    @Singleton
    fun provideFileRepository(@ApplicationContext context: Context): FileRepository {
        return FileRepository(context)
    }

    @Provides
    @Singleton
    fun provideBookParsingRepository(
        @ApplicationContext context: Context,
        bookRepository: BookRepository,
        chapterRepository: ChapterRepository,
        fileRepository: FileRepository
    ): BookParsingRepository {
        return BookParsingRepository(
            context = context,
            bookRepository = bookRepository,
            chapterRepository = chapterRepository,
            fileRepository = fileRepository
        )
    }

    @Provides
    @Singleton
    fun provideTtsRepository(
        @ApplicationContext context: Context,
        chapterRepository: ChapterRepository
    ): TtsRepository {
        return TtsRepository(context, chapterRepository)
    }

    @Provides
    @Singleton
    fun provideSearchRepository(
        chapterRepository: ChapterRepository,
        fileRepository: FileRepository
    ): SearchRepository {
        return SearchRepository(
            chapterRepository = chapterRepository,
            fileRepository = fileRepository
        )
    }
}