package com.example.mobile_dev_project.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

//table for chapters
//one to many relationship book --> chapter
//many chapters in one book
@Entity(
    tableName = "chapters",

    //setup foreign key
    foreignKeys = [
        ForeignKey(
            entity = Book::class, //table it references
            parentColumns = ["book_id"], //column in the referenced (book) table that it references
            childColumns = ["book_id"], //column in this table that represents the book id
            onDelete = ForeignKey.CASCADE, // if book deleted, delete all chapters
            onUpdate = ForeignKey.CASCADE // if book updated, update all chapters
        )
    ],

    //makes querying for all chapters in a book way quicker
    indices = [Index("book_id")]
)
data class Chapter(

    //primary key so each chapter has its own id
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "chapter_id")
    val chapterId: Int = 0,

    //our foreign key to find all chapters with the same book id (in the same book)
    @ColumnInfo(name = "book_id")
    val bookId: Int,

    // different chapter number for each.
    //this is different from chapter id which is the id of all chapters uniquely
    // two books can have different chapter id but both chapter ones if that makes sense
    @ColumnInfo(name = "chapter_number")
    val chapterNumber: Int,

    //chapter title for each chapter
    @ColumnInfo(name = "chapter_title")
    val chapterTitle: String,

    //each chapter will be stored in separate files, this is the path to it
    @ColumnInfo(name = "html_file_path")
    val htmlFilePath: String
)
