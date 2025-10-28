package com.example.mobile_dev_project.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.entities.ReadingProgress
import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.dao.ChapterDao
import com.example.mobile_dev_project.data.dao.ReadingProgressDao

//database for the app
@Database(
    entities = [Book::class, Chapter::class, ReadingProgress::class],
    version = 1
)
abstract class BookReaderDatabase : RoomDatabase() {

    // DAO access methods (one for each dao interface)
    abstract fun bookDao(): BookDao         // Book DB operations
    abstract fun chapterDao(): ChapterDao   // Chapter DB operations
    abstract fun readingProgressDao(): ReadingProgressDao // Progress DB operations

    //holds singleton and makes it if its not made, handles returning it
    companion object {
        // Holds the singleton database instance, initially null.
        private var INSTANCE: BookReaderDatabase? = null

        //returns instance if made, makes one if not made
        fun getInstance(context: Context): BookReaderDatabase {
            // synchronizing on the companion object to make thread-safe for multi-threaded access
            synchronized(this) {
                var instance = INSTANCE
                if (instance == null) {
                    // build the database instance using Room's builder function.
                    instance = Room.databaseBuilder(
                        context.applicationContext,      // use app context - prevents memory leaks
                        BookReaderDatabase::class.java,  // database class (this class)
                        "BookReaderDatabase"           // database file name
                    )
                        //this allows the DB to be recreated/destroyed automatically ONLY if schema changes and no migrations are made
                        //we gotta remove this for production because it can delete all data which is fine in dev but not prod
                        .fallbackToDestructiveMigration()
                        .build()
                    // save the instance so all future calls get the same database
                    INSTANCE = instance
                }
                // return the database instance (existing or new)
                return instance
            }
        }
    }
}
