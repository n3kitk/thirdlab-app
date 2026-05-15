package com.example.thirdlab;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookDetailsActivity extends AppCompatActivity
{

    private EditText inTitle, inAuthor, inYear, inPages;
    private Button deleteBtn;
    private AppDatabase db;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private int bookId = -1;
    private Book currentBook;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.book_details);

        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "books-database").build();

        inTitle = findViewById(R.id.editTextTitle);
        inAuthor = findViewById(R.id.editTextAuthor);
        inYear = findViewById(R.id.editTextYear);
        inPages = findViewById(R.id.editTextPages);
        deleteBtn = findViewById(R.id.buttonDelete);

        bookId = getIntent().getIntExtra("BOOK_ID", -1);

        if (bookId != -1)
        {
            loadBook();
        }
        else
        {
            deleteBtn.setVisibility(View.GONE);
        }

        findViewById(R.id.buttonSave).setOnClickListener(v -> prepareSave());
        deleteBtn.setOnClickListener(v -> deleteBook());
    }

    private void loadBook()
    {
        executor.execute(() -> {
            currentBook = db.bookDao().getById(bookId);
            if (currentBook != null)
            {
                runOnUiThread(() -> {
                    inTitle.setText(currentBook.title);
                    inAuthor.setText(currentBook.author);
                    inYear.setText(String.valueOf(currentBook.year));
                    inPages.setText(String.valueOf(currentBook.pages));
                });
            }
        });
    }

    private void prepareSave()
    {
        String title = inTitle.getText().toString().trim();
        String author = inAuthor.getText().toString().trim();

        if (title.isEmpty() || author.isEmpty())
        {
            Toast.makeText(this, "Заповніть назву та автора", Toast.LENGTH_SHORT).show();
            return;
        }
        saveBook(title, author);
    }

    private void saveBook(String title, String author)
    {
        try
        {
            int year = Integer.parseInt(inYear.getText().toString().trim());
            int pages = Integer.parseInt(inPages.getText().toString().trim());

            executor.execute(() -> {
                try
                {
                    if (bookId == -1)
                    {
                        db.bookDao().insert(new Book(title, author, year, pages));
                    } else
                    {
                        currentBook.title = title;
                        currentBook.author = author;
                        currentBook.year = year;
                        currentBook.pages = pages;
                        db.bookDao().update(currentBook);
                    }
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Збережено успішно",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
                catch (Exception e)
                {
                    runOnUiThread(() -> Toast.makeText(this, "Помилка в опрацюванні запиту",
                            Toast.LENGTH_LONG).show());
                }
            });
        }
        catch (Exception e)
        {
            Toast.makeText(this, "Некоректний формат числових даних",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteBook()
    {
        executor.execute(() -> {
            if (currentBook != null)
            {
                db.bookDao().delete(currentBook);
                runOnUiThread(this::finish);
            }
        });
    }
}