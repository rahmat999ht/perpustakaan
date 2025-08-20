package com.example.a221184ariatnashrileriarruan.service;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.a221184ariatnashrileriarruan.DB.DatabaseHelper;
import com.example.a221184ariatnashrileriarruan.model.Book;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookService {
    private static final String TAG = "BookService";
    private final DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public BookService(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Buka koneksi database
    public void open() {
        try {
            if (database == null || !database.isOpen()) {
                database = dbHelper.getWritableDatabase();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error opening database", e);
            throw new RuntimeException("Database connection failed", e);
        }
    }

    // Tutup koneksi database
    public void close() {
        if (database != null && database.isOpen()) {
            database.close();
        }
    }

    // Get current timestamp
    private String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Tambah buku baru
    public long addBook(Book book) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_BOOK_TITLE, book.getJudul());
        values.put(DatabaseHelper.COLUMN_BOOK_AUTHOR, book.getPengarang());
        values.put(DatabaseHelper.COLUMN_BOOK_PUBLISHER, book.getPenerbit());
        values.put(DatabaseHelper.COLUMN_BOOK_YEAR, book.getTahunTerbit());
        values.put(DatabaseHelper.COLUMN_BOOK_ISBN, book.getIsbn());
        values.put(DatabaseHelper.COLUMN_BOOK_CATEGORY, book.getKategori());
        values.put(DatabaseHelper.COLUMN_BOOK_STOCK, book.getStok());
        values.put(DatabaseHelper.COLUMN_BOOK_DESCRIPTION, book.getDeskripsi());
        values.put(DatabaseHelper.COLUMN_BOOK_CREATED_AT, getCurrentTimestamp());
        values.put(DatabaseHelper.COLUMN_BOOK_UPDATED_AT, getCurrentTimestamp());

        try {
            long result = database.insert(DatabaseHelper.TABLE_BOOKS, null, values);
            if (result != -1) {
                Log.d(TAG, "Book added successfully with ID: " + result);
            } else {
                Log.e(TAG, "Failed to add book");
            }
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error adding book", e);
            return -1;
        }
    }

    // Update buku
    public int updateBook(Book book) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_BOOK_TITLE, book.getJudul());
        values.put(DatabaseHelper.COLUMN_BOOK_AUTHOR, book.getPengarang());
        values.put(DatabaseHelper.COLUMN_BOOK_PUBLISHER, book.getPenerbit());
        values.put(DatabaseHelper.COLUMN_BOOK_YEAR, book.getTahunTerbit());
        values.put(DatabaseHelper.COLUMN_BOOK_ISBN, book.getIsbn());
        values.put(DatabaseHelper.COLUMN_BOOK_CATEGORY, book.getKategori());
        values.put(DatabaseHelper.COLUMN_BOOK_STOCK, book.getStok());
        values.put(DatabaseHelper.COLUMN_BOOK_DESCRIPTION, book.getDeskripsi());
        values.put(DatabaseHelper.COLUMN_BOOK_UPDATED_AT, getCurrentTimestamp());

        String whereClause = DatabaseHelper.COLUMN_BOOK_ID + " = ?";
        String[] whereArgs = {String.valueOf(book.getId())};

        try {
            int result = database.update(DatabaseHelper.TABLE_BOOKS, values, whereClause, whereArgs);
            if (result > 0) {
                Log.d(TAG, "Book updated successfully");
            } else {
                Log.e(TAG, "Failed to update book");
            }
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error updating book", e);
            return -1;
        }
    }

    public int updateBookStock(int bookId, int newStock) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_BOOK_STOCK, newStock);
        values.put(DatabaseHelper.COLUMN_BOOK_UPDATED_AT, getCurrentTimestamp());

        String whereClause = DatabaseHelper.COLUMN_BOOK_ID + " = ?";
        String[] whereArgs = {String.valueOf(bookId)};

        try {
            int result = database.update(DatabaseHelper.TABLE_BOOKS, values, whereClause, whereArgs);
            if (result > 0) {
                Log.d(TAG, "Book stock updated successfully for book ID: " + bookId + ", new stock: " + newStock);
            } else {
                Log.e(TAG, "Failed to update book stock for book ID: " + bookId);
            }
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error updating book stock", e);
            return -1;
        }
    }

    // Hapus buku
    public int deleteBook(int bookId) {
        String whereClause = DatabaseHelper.COLUMN_BOOK_ID + " = ?";
        String[] whereArgs = {String.valueOf(bookId)};

        try {
            int result = database.delete(DatabaseHelper.TABLE_BOOKS, whereClause, whereArgs);
            if (result > 0) {
                Log.d(TAG, "Book deleted successfully");
            } else {
                Log.e(TAG, "Failed to delete book");
            }
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error deleting book", e);
            return -1;
        }
    }

    // Get buku by ID
    public Book getBookById(int bookId) {
        String selection = DatabaseHelper.COLUMN_BOOK_ID + " = ?";
        String[] selectionArgs = {String.valueOf(bookId)};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_BOOKS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        Book book = null;
        if (cursor != null && cursor.moveToFirst()) {
            book = cursorToBook(cursor);
        }

        if (cursor != null) {
            cursor.close();
        }

        return book;
    }

    // Get buku by ISBN
    public Book getBookByISBN(String isbn) {
        String selection = DatabaseHelper.COLUMN_BOOK_ISBN + " = ?";
        String[] selectionArgs = {isbn};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_BOOKS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        Book book = null;
        if (cursor != null && cursor.moveToFirst()) {
            book = cursorToBook(cursor);
        }

        if (cursor != null) {
            cursor.close();
        }

        return book;
    }

    // Get semua buku
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        Cursor cursor = null;

        try {
            Log.d(TAG, "Starting getAllBooks query");
            cursor = database.query(
                    DatabaseHelper.TABLE_BOOKS,
                    null, null, null, null, null,
                    DatabaseHelper.COLUMN_BOOK_TITLE + " ASC"
            );

            if (cursor != null && cursor.getCount() > 0) {
                Log.d(TAG, "Cursor returned " + cursor.getCount() + " rows");
                while (cursor.moveToNext()) {
                    Book book = cursorToBook(cursor);
                    books.add(book);
                }
            } else {
                Log.d(TAG, "No books found in database");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in getAllBooks", e);
            throw e;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        Log.d(TAG, "Returning " + books.size() + " books");
        return books;
    }

    // Get buku yang tersedia (stok > 0)
    public List<Book> getAvailableBooks() {
        List<Book> books = new ArrayList<>();

        String selection = DatabaseHelper.COLUMN_BOOK_STOCK + " > ?";
        String[] selectionArgs = {"0"};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_BOOKS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COLUMN_BOOK_TITLE + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Book book = cursorToBook(cursor);
                books.add(book);
            }
            cursor.close();
        }

        return books;
    }

    // Search buku berdasarkan judul atau pengarang
    public List<Book> searchBooks(String query) {
        List<Book> books = new ArrayList<>();

        String selection = DatabaseHelper.COLUMN_BOOK_TITLE + " LIKE ? OR " +
                DatabaseHelper.COLUMN_BOOK_AUTHOR + " LIKE ? OR " +
                DatabaseHelper.COLUMN_BOOK_ISBN + " LIKE ?";
        String searchPattern = "%" + query + "%";
        String[] selectionArgs = {searchPattern, searchPattern, searchPattern};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_BOOKS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COLUMN_BOOK_TITLE + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Book book = cursorToBook(cursor);
                books.add(book);
            }
            cursor.close();
        }

        return books;
    }

    // Get buku berdasarkan kategori
    public List<Book> getBooksByCategory(String category) {
        List<Book> books = new ArrayList<>();

        String selection = DatabaseHelper.COLUMN_BOOK_CATEGORY + " = ?";
        String[] selectionArgs = {category};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_BOOKS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COLUMN_BOOK_TITLE + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Book book = cursorToBook(cursor);
                books.add(book);
            }
            cursor.close();
        }

        return books;
    }

    // Get semua kategori buku
    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();

        String query = "SELECT DISTINCT " + DatabaseHelper.COLUMN_BOOK_CATEGORY +
                " FROM " + DatabaseHelper.TABLE_BOOKS +
                " WHERE " + DatabaseHelper.COLUMN_BOOK_CATEGORY + " IS NOT NULL " +
                " ORDER BY " + DatabaseHelper.COLUMN_BOOK_CATEGORY + " ASC";

        Cursor cursor = database.rawQuery(query, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String category = cursor.getString(0);
                if (category != null && !category.trim().isEmpty()) {
                    categories.add(category);
                }
            }
            cursor.close();
        }

        return categories;
    }

    // Get total jumlah buku
    public int getTotalBookCount() {
        Cursor cursor = database.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_BOOKS, null);

        int count = 0;
        if (cursor != null) {
            cursor.moveToFirst();
            count = cursor.getInt(0);
            cursor.close();
        }

        return count;
    }

    // Get total stok semua buku
    public int getTotalBookStock() {
        Cursor cursor = database.rawQuery("SELECT SUM(" + DatabaseHelper.COLUMN_BOOK_STOCK + ") FROM " + DatabaseHelper.TABLE_BOOKS, null);

        int totalStock = 0;
        if (cursor != null) {
            cursor.moveToFirst();
            totalStock = cursor.getInt(0);
            cursor.close();
        }

        return totalStock;
    }

    // Get jumlah buku yang tersedia (stok > 0)
    public int getAvailableBookCount() {
        String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_BOOKS +
                " WHERE " + DatabaseHelper.COLUMN_BOOK_STOCK + " > 0";
        Cursor cursor = database.rawQuery(query, null);

        int count = 0;
        if (cursor != null) {
            cursor.moveToFirst();
            count = cursor.getInt(0);
            cursor.close();
        }

        return count;
    }

    // Check apakah ISBN sudah ada
    public boolean isISBNExists(String isbn, int excludeBookId) {
        String selection;
        String[] selectionArgs;

        if (excludeBookId > 0) {
            selection = DatabaseHelper.COLUMN_BOOK_ISBN + " = ? AND " + DatabaseHelper.COLUMN_BOOK_ID + " != ?";
            selectionArgs = new String[]{isbn, String.valueOf(excludeBookId)};
        } else {
            selection = DatabaseHelper.COLUMN_BOOK_ISBN + " = ?";
            selectionArgs = new String[]{isbn};
        }

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_BOOKS,
                new String[]{DatabaseHelper.COLUMN_BOOK_ID},
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        boolean exists = false;
        if (cursor != null) {
            exists = cursor.getCount() > 0;
            cursor.close();
        }

        return exists;
    }

    // Convert cursor to Book object
    private Book cursorToBook(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_ID));
        String judul = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_TITLE));
        String pengarang = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_AUTHOR));
        String penerbit = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_PUBLISHER));
        int tahunTerbit = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_YEAR));
        String isbn = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_ISBN));
        String kategori = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_CATEGORY));
        int stok = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_STOCK));
        String deskripsi = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_DESCRIPTION));
        String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_CREATED_AT));
        String updatedAt = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_UPDATED_AT));

        return new Book(id, judul, pengarang, penerbit, tahunTerbit, isbn, kategori, stok, deskripsi, createdAt, updatedAt);
    }
}