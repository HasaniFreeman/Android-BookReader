package com.example.mobile_dev_project.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// the table for reading progress
// we will keep track of the book, chapter and scroll position to allow "continue reading"
// this is one to one with book, one progress for one book
@Entity(
    tableName = "reading_progress",

    //two foreign keys
    // 1. bookId - Which book is being read
    // 2. chapterId - Which chapter within that book
    foreignKeys = [
        // fk one: book
        ForeignKey(
            entity = Book::class,
            parentColumns = ["book_id"],
            childColumns = ["book_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        ),
        //fk two: chapter
        ForeignKey(
            entity = Chapter::class,
            parentColumns = ["chapter_id"],
            childColumns = ["chapter_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    ],

    //indices: makes queries for specific chapters in books quicker
    indices = [Index("book_id"), Index("chapter_id")]
)
data class ReadingProgress(

    //pk for each progress reading spot
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "progress_id")
    val progressId: Int = 0,

    //fk for book
    @ColumnInfo(name = "book_id")
    val bookId: Int,

    //fk for chapter
    @ColumnInfo(name = "chapter_id")
    val chapterId: Int,

    //we can use launched effects to save the value
    // the int is the amount of pixels that the user has scrolled down
    @ColumnInfo(name = "scroll_position")
    val scrollPosition: Int = 0,

    //every time the user scrolls to a new spot we will update the scroll position
    // this will save when the scroll occured
    @ColumnInfo(name = "last_updated")
    val lastUpdated: String
)
