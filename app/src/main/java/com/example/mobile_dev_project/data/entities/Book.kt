package com.example.mobile_dev_project.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// table called books
@Entity(tableName = "books")
data class Book(
    //prim key bookid
    @PrimaryKey(autoGenerate = true) // makes the key for us
    @ColumnInfo(name = "book_id") // ColumnInfo lets us choose the name of the table, sql does snake case
    val bookId: Int = 0,  // Default 0 means "not yet assigned" - Room will generate actual ID

    //column title
    @ColumnInfo(name = "title")
    val title: String,

    //column for author
    @ColumnInfo(name = "author")
    val author: String,

    // path for cover image
    @ColumnInfo(name = "cover_image_path")
    val coverImagePath: String? = null,

    // path for where the book is kept
    @ColumnInfo(name = "folder_path")
    val folderPath: String,

    //url searched by user
    @ColumnInfo(name = "source_url")
    val sourceUrl: String,

    //date it was added
    @ColumnInfo(name = "date_added")
    val dateAdded: String,

    //date it was last accessed
    @ColumnInfo(name = "date_last_accessed")
    val dateLastAccessed: String? = null
)
