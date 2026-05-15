package com.example.thirdlab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.function.Consumer;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder>
{

    private List<Book> listForDisplay;
    private Consumer<Book> clickAction;
    public BookAdapter(List<Book> initialBooks,
                       Consumer<Book> initialAction)
    {
        listForDisplay = initialBooks;
        clickAction = initialAction;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View rowLayout = inflater.inflate(R.layout.item_book, parent, false);

        return new BookViewHolder(rowLayout);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position)
    {
        Book currentItem = listForDisplay.get(position);
        holder.nameView.setText(currentItem.title);
        holder.authorView.setText(currentItem.author);

        String yearString = String.valueOf(currentItem.year);
        holder.yearView.setText(yearString);
        holder.itemView.setOnClickListener(v -> clickAction.accept(currentItem));
    }

    @Override
    public int getItemCount()
    {
        return listForDisplay.size();
    }

    public void refreshData(List<Book> updatedList)
    {
        listForDisplay = updatedList;
        notifyDataSetChanged();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder
    {
        TextView nameView;
        TextView authorView;
        TextView yearView;

        public BookViewHolder(@NonNull View root)
        {
            super(root);
            nameView = root.findViewById(R.id.textViewTitle);
            authorView = root.findViewById(R.id.textViewAuthor);
            yearView = root.findViewById(R.id.textViewYear);
        }
    }
}