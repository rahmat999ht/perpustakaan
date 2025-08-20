package com.example.a221184ariatnashrileriarruan.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a221184ariatnashrileriarruan.R;
import com.example.a221184ariatnashrileriarruan.model.Book;

import java.util.ArrayList;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private List<Book> books;
    private Context context;
    private OnBookClickListener listener;

    public interface OnBookClickListener {
        void onBorrowClick(Book book);
        void onBookClick(Book book);
    }

    public BookAdapter(Context context) {
        this.context = context;
        this.books = new ArrayList<>();
    }

    public void setOnBookClickListener(OnBookClickListener listener) {
        this.listener = listener;
    }

    public void updateBooks(List<Book> newBooks) {
        this.books.clear();
        if (newBooks != null) {
            this.books.addAll(newBooks);
        }
        notifyDataSetChanged();
    }

    public void addBooks(List<Book> newBooks) {
        if (newBooks != null) {
            int startPosition = this.books.size();
            this.books.addAll(newBooks);
            notifyItemRangeInserted(startPosition, newBooks.size());
        }
    }

    public void clearBooks() {
        this.books.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.bind(book);
    }

    @Override
    public int getItemCount() {
        return books != null ? books.size() : 0;
    }

    public class BookViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTitle;
        private TextView tvAuthor;
        private TextView tvPublisher;
        private TextView tvCategory;
        private TextView tvStockStatus;
        private TextView tvIsbn;
        private Button btnBorrow;
        private ImageView ivStockIcon;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_book_title);
            tvAuthor = itemView.findViewById(R.id.tv_book_author);
            tvPublisher = itemView.findViewById(R.id.tv_book_publisher);
            tvCategory = itemView.findViewById(R.id.tv_book_category);
            tvStockStatus = itemView.findViewById(R.id.tv_stock_status);
            tvIsbn = itemView.findViewById(R.id.tv_isbn);
            btnBorrow = itemView.findViewById(R.id.btn_borrow);
            ivStockIcon = itemView.findViewById(R.id.iv_stock_icon);

            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onBookClick(books.get(position));
                    }
                }
            });

            btnBorrow.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        Book book = books.get(position);
                        if (book.isAvailable()) {
                            listener.onBorrowClick(book);
                        }
                    }
                }
            });
        }

        public void bind(Book book) {
            // Set book information
            tvTitle.setText(book.getJudul());
            tvAuthor.setText(book.getPengarang());

            // Format publisher and year
            String publisherYear = book.getPenerbit();
            if (book.getTahunTerbit() > 0) {
                publisherYear += " • " + book.getTahunTerbit();
            }
            tvPublisher.setText(publisherYear);

            // Set category
            tvCategory.setText(book.getKategori() != null ? book.getKategori() : "Umum");

            // Set ISBN
            tvIsbn.setText("ISBN: " + (book.getIsbn() != null ? book.getIsbn() : "N/A"));

            // Set stock status and button state
            updateStockStatus(book);
        }

        private void updateStockStatus(Book book) {
            int stock = book.getStok();

            if (stock > 0) {
                // Available
                tvStockStatus.setText("Stok: " + stock + " tersedia");
                tvStockStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
                ivStockIcon.setImageResource(R.drawable.ic_inventory);
                ivStockIcon.setColorFilter(ContextCompat.getColor(context, android.R.color.holo_green_dark));

                // Enable borrow button
                btnBorrow.setEnabled(true);
                btnBorrow.setText("Pinjam");
                btnBorrow.setBackgroundResource(R.drawable.button_primary);
                btnBorrow.setTextColor(ContextCompat.getColor(context, android.R.color.white));

            } else {
                // Out of stock
                tvStockStatus.setText("Stok habis");
                tvStockStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
                ivStockIcon.setImageResource(R.drawable.ic_block);
                ivStockIcon.setColorFilter(ContextCompat.getColor(context, android.R.color.holo_red_dark));

                // Disable borrow button
                btnBorrow.setEnabled(false);
                btnBorrow.setText("Habis");
                btnBorrow.setBackgroundResource(R.drawable.button_secondary);
                btnBorrow.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray));
            }
        }
    }

    // Helper methods
    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    public Book getBookAtPosition(int position) {
        if (position >= 0 && position < books.size()) {
            return books.get(position);
        }
        return null;
    }

    public int getBookPosition(Book book) {
        return books.indexOf(book);
    }

    // Update single book (useful when stock changes)
    public void updateBook(Book updatedBook) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId() == updatedBook.getId()) {
                books.set(i, updatedBook);
                notifyItemChanged(i);
                break;
            }
        }
    }
}