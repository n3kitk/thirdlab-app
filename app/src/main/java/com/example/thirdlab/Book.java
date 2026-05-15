package com.example.thirdlab;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "books")
public class Book
{
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String author;
    public int year;
    public int pages;


    public Book()
    {

    }

    public Book(String newTitle, String newAuthor, int newYear, int newPages)
    {
        title = newTitle;
        author = newAuthor;
        year = newYear;
        pages = newPages;
    }
}
