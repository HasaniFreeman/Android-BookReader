package com.example.mobile_dev_project.di

import android.content.Context
import com.example.mobile_dev_project.data.database.BookReaderDatabase
import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.dao.ChapterDao
import com.example.mobile_dev_project.data.dao.ReadingProgressDao
import com.example.mobile_dev_project.data.repository.BookRepository
import com.example.mobile_dev_project.data.repository.ChapterRepository
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.data.repository.ReadingProgressRepository
import com.example.mobile_dev_project.data.repository.BookParsingRepository
import com.example.mobile_dev_project.data.repository.SearchRepository
import com.example.mobile_dev_project.data.repository.TtsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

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

    // Provide the Room database as a singleton
    @Provides
    @Singleton
    fun provideBookReaderDatabase(@ApplicationContext context: Context): BookReaderDatabase {
        // uses central Room singleton builder pattern
        return BookReaderDatabase.getInstance(context)
    }

    // provide the BookDao
    @Provides
    fun provideBookDao(database: BookReaderDatabase): BookDao {
        return database.bookDao()
    }

    // provide the ChapterDao
    @Provides
    fun provideChapterDao(database: BookReaderDatabase): ChapterDao {
        return database.chapterDao()
    }

    // provide the ReadingProgressDao
    @Provides
    fun provideReadingProgressDao(database: BookReaderDatabase): ReadingProgressDao {
        return database.readingProgressDao()
    }

    // provide BookRepository as a singleton
    @Provides
    @Singleton
    fun provideBookRepository(bookDao: BookDao): BookRepository {
        return BookRepository(bookDao)
    }

    // provide ChapterRepository as a singleton
    @Provides
    @Singleton
    fun provideChapterRepository(chapterDao: ChapterDao): ChapterRepository {
        return ChapterRepository(chapterDao)
    }

    // provide ReadingProgressRepository as a singleton
    @Provides
    @Singleton
    fun provideReadingProgressRepository(readingProgressDao: ReadingProgressDao): ReadingProgressRepository {
        return ReadingProgressRepository(readingProgressDao)
    }

    // provide OkHttpClient for network operations
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .build()
    } // not sure if this will be needed but incase

    // provide FileRepository for file operations
    @Provides
    @Singleton
    fun provideFileRepository(
        @ApplicationContext context: Context
    ): FileRepository {
        return FileRepository(context)
    }

    // provide BookParsingRepository for HTML parsing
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

    // provide TtsRepository for text-to-speech functionality
    @Provides
    @Singleton
    fun provideTtsRepository(
        @ApplicationContext context: Context,
        chapterRepository: ChapterRepository
    ): TtsRepository {
        return TtsRepository(context, chapterRepository)
    }

}
