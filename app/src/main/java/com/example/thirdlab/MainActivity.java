package com.example.thirdlab;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity
{

    private BookAdapter adapter;
    private AppDatabase libraryDatabase;
    private List<Book> bookList = new ArrayList<>();
    private ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        libraryDatabase = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "books-database").build();

        initRecyclerView();
        initAddButton();
    }

    private void initRecyclerView()
    {
        RecyclerView recyclerView = findViewById(R.id.recyclerViewBooks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new BookAdapter(bookList, selectedBook -> {
            Intent intent = new Intent(this, BookDetailsActivity.class);
            intent.putExtra("BOOK_ID", selectedBook.id);
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);
    }

    private void initAddButton()
    {
        FloatingActionButton btnAdd = findViewById(R.id.fabAddBook);
        btnAdd.setOnClickListener(view -> {
            Intent intent = new Intent(this, BookDetailsActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        refreshBookList();
    }

    private void refreshBookList()
    {
        databaseExecutor.execute(() -> {
            List<Book> booksFromDb = libraryDatabase.bookDao().getAll();

            runOnUiThread(() -> {
                bookList = booksFromDb;
                adapter.refreshData(bookList);
            });
        });
    }
}