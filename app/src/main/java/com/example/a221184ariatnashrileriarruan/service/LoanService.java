package com.example.a221184ariatnashrileriarruan.service;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.a221184ariatnashrileriarruan.DB.DatabaseHelper;
import com.example.a221184ariatnashrileriarruan.model.Book;
import com.example.a221184ariatnashrileriarruan.model.Loan;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LoanService {
    private static final String TAG = "LoanService";
    private final DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public LoanService(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Buka koneksi database
    public void open() {
        database = dbHelper.getWritableDatabase();
        Log.d(TAG, "Database opened successfully");
    }

    // Tutup koneksi database
    public void close() {
        if (database != null && database.isOpen()) {
            database.close();
            Log.d(TAG, "Database closed successfully");
        }
    }

    // Get current timestamp
    private String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Get current date
    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Get book by ID directly from database (tidak menggunakan BookService)
    private Book getBookByIdDirect(int bookId) {
        Log.d(TAG, "Getting book by ID directly: " + bookId);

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

            book = new Book(id, judul, pengarang, penerbit, tahunTerbit, isbn, kategori, stok, deskripsi, createdAt, updatedAt);
            Log.d(TAG, "Book found: " + book.getJudul() + " (Stock: " + book.getStok() + ")");
        } else {
            Log.e(TAG, "Book not found with ID: " + bookId);
        }

        if (cursor != null) {
            cursor.close();
        }

        return book;
    }

    // Update book stock directly (tidak menggunakan BookService)
    private int updateBookStockDirect(int bookId, int newStock) {
        Log.d(TAG, "Updating book stock directly - Book ID: " + bookId + ", New Stock: " + newStock);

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

    public long borrowBook(int userId, int bookId, String returnDate) {
        Log.d(TAG, "=== BORROW BOOK SERVICE STARTED ===");
        Log.d(TAG, "User ID: " + userId + ", Book ID: " + bookId + ", Return Date: " + returnDate);

        // Validasi input
        if (userId <= 0) {
            Log.e(TAG, "Invalid user ID: " + userId);
            return -1;
        }

        if (bookId <= 0) {
            Log.e(TAG, "Invalid book ID: " + bookId);
            return -1;
        }

        if (returnDate == null || returnDate.isEmpty()) {
            Log.e(TAG, "Return date is null or empty");
            return -1;
        }

        // Periksa apakah database terbuka
        if (database == null || !database.isOpen()) {
            Log.e(TAG, "Database is not open");
            return -1;
        }

        // Ambil data buku langsung dari database
        Book book = getBookByIdDirect(bookId);
        if (book == null) {
            Log.e(TAG, "Book not found with ID: " + bookId);
            return -1;
        }

        Log.d(TAG, "Book found: " + book.getJudul() + " (Current Stock: " + book.getStok() + ")");

        // Periksa stok buku
        if (book.getStok() <= 0) {
            Log.e(TAG, "Book out of stock: " + book.getJudul());
            return -1;
        }

        // Periksa apakah user sudah meminjam buku ini
        if (hasActiveLoanForBook(userId, bookId)) {
            Log.e(TAG, "User already has active loan for this book");
            return -2;
        }

        String loanDate = getCurrentDate();
        Log.d(TAG, "Loan date: " + loanDate);

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_LOAN_USER_ID, userId);
        values.put(DatabaseHelper.COLUMN_LOAN_BOOK_ID, bookId);
        values.put(DatabaseHelper.COLUMN_LOAN_DATE, loanDate);
        values.put(DatabaseHelper.COLUMN_LOAN_DUE_DATE, returnDate);
        values.put(DatabaseHelper.COLUMN_LOAN_STATUS, Loan.STATUS_DIPINJAM);
        values.put(DatabaseHelper.COLUMN_LOAN_FINE, 0.0);
        values.put(DatabaseHelper.COLUMN_LOAN_CREATED_AT, getCurrentTimestamp());
        values.put(DatabaseHelper.COLUMN_LOAN_UPDATED_AT, getCurrentTimestamp());

        // Mulai transaksi
        database.beginTransaction();

        // Insert loan record
        long result = database.insert(DatabaseHelper.TABLE_LOANS, null, values);

        try {
            Log.d(TAG, "Starting database transaction...");
            Log.d(TAG, "Loan insert result: " + result);

            if (result != -1) {
                // Update book stock
                int newStock = book.getStok() - 1;
                Log.d(TAG, "Updating book stock from " + book.getStok() + " to " + newStock);

                int updateResult = updateBookStockDirect(bookId, newStock);

                if (updateResult > 0) {
                    database.setTransactionSuccessful();
                    Log.d(TAG, "Transaction successful - Book borrowed with loan ID: " + result);
                } else {
                    result = -1;
                    Log.e(TAG, "Failed to update book stock, rolling back transaction");
                }
            } else {
                Log.e(TAG, "Failed to insert loan record");
            }

        } catch (Exception e) {
            Log.e(TAG, "Exception in borrowBook transaction", e);
            result = -1;
        } finally {
            try {
                database.endTransaction();
                Log.d(TAG, "Transaction ended");
            } catch (Exception e) {
                Log.e(TAG, "Error ending transaction", e);
            }
        }

        Log.d(TAG, "=== BORROW BOOK SERVICE FINISHED - Result: " + result + " ===");
        return result;
    }

    // Kembalikan buku
    public int returnBook(int loanId, String notes) {
        Loan loan = getLoanById(loanId);
        if (loan == null || !loan.isBorrowed()) {
            Log.e(TAG, "Loan not found or already returned");
            return -1;
        }

        String returnDate = getCurrentDate();
        String status = Loan.STATUS_DIKEMBALIKAN;
        double fine = calculateFine(loan.getTanggalKembali(), returnDate);

        // Check if overdue
        if (fine > 0) {
            status = Loan.STATUS_TERLAMBAT;
        }

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_LOAN_RETURN_DATE, returnDate);
        values.put(DatabaseHelper.COLUMN_LOAN_STATUS, status);
        values.put(DatabaseHelper.COLUMN_LOAN_FINE, fine);
        if (notes != null && !notes.trim().isEmpty()) {
            values.put(DatabaseHelper.COLUMN_LOAN_NOTES, notes);
        }
        values.put(DatabaseHelper.COLUMN_LOAN_UPDATED_AT, getCurrentTimestamp());

        String whereClause = DatabaseHelper.COLUMN_LOAN_ID + " = ?";
        String[] whereArgs = {String.valueOf(loanId)};

        try {
            // Start transaction
            database.beginTransaction();

            // Update loan record
            int result = database.update(DatabaseHelper.TABLE_LOANS, values, whereClause, whereArgs);

            if (result > 0) {
                // Update book stock
                Book book = getBookByIdDirect(loan.getBookId());
                if (book != null) {
                    int newStock = book.getStok() + 1;
                    int updateResult = updateBookStockDirect(loan.getBookId(), newStock);

                    if (updateResult > 0) {
                        database.setTransactionSuccessful();
                        Log.d(TAG, "Book returned successfully");
                    } else {
                        result = -1;
                        Log.e(TAG, "Failed to update book stock on return");
                    }
                }
            }

            database.endTransaction();
            return result;
        } catch (Exception e) {
            database.endTransaction();
            Log.e(TAG, "Error returning book", e);
            return -1;
        }
    }

    // Calculate fine based on overdue days
    private double calculateFine(String dueDate, String returnDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date due = sdf.parse(dueDate);
            Date returned = sdf.parse(returnDate);

            long diffInMillies = returned.getTime() - due.getTime();
            long overdueDays = diffInMillies / (1000 * 60 * 60 * 24);

            if (overdueDays > 0) {
                // Fine: Rp 1000 per day
                return overdueDays * 1000.0;
            }

            return 0.0;
        } catch (ParseException e) {
            Log.e(TAG, "Error calculating fine", e);
            return 0.0;
        }
    }

    // Cek apakah user memiliki pinjaman aktif untuk buku tertentu
    private boolean hasActiveLoanForBook(int userId, int bookId) {
        Log.d(TAG, "Checking active loan for user " + userId + " and book " + bookId);

        String selection = DatabaseHelper.COLUMN_LOAN_USER_ID + " = ? AND " +
                DatabaseHelper.COLUMN_LOAN_BOOK_ID + " = ? AND " +
                DatabaseHelper.COLUMN_LOAN_STATUS + " = ?";
        String[] selectionArgs = {String.valueOf(userId), String.valueOf(bookId), Loan.STATUS_DIPINJAM};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_LOANS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        boolean hasActiveLoan = false;
        if (cursor != null) {
            hasActiveLoan = cursor.getCount() > 0;
            cursor.close();
            Log.d(TAG, "Active loan check result: " + hasActiveLoan);
        }

        return hasActiveLoan;
    }

    // Get loan by ID
    public Loan getLoanById(int loanId) {
        String selection = DatabaseHelper.COLUMN_LOAN_ID + " = ?";
        String[] selectionArgs = {String.valueOf(loanId)};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_LOANS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        Loan loan = null;
        if (cursor != null && cursor.moveToFirst()) {
            loan = cursorToLoan(cursor);
        }

        if (cursor != null) {
            cursor.close();
        }

        return loan;
    }

    // Get loans by user ID
    public List<Loan> getLoansByUserId(int userId) {
        List<Loan> loans = new ArrayList<>();

        String selection = DatabaseHelper.COLUMN_LOAN_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_LOANS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COLUMN_LOAN_CREATED_AT + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Loan loan = cursorToLoan(cursor);
                loans.add(loan);
            }
            cursor.close();
        }

        return loans;
    }

    // Get active loans by user ID
    public List<Loan> getActiveLoansByUserId(int userId) {
        List<Loan> loans = new ArrayList<>();

        String selection = DatabaseHelper.COLUMN_LOAN_USER_ID + " = ? AND " +
                DatabaseHelper.COLUMN_LOAN_STATUS + " = ?";
        String[] selectionArgs = {String.valueOf(userId), Loan.STATUS_DIPINJAM};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_LOANS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COLUMN_LOAN_DUE_DATE + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Loan loan = cursorToLoan(cursor);
                loans.add(loan);
            }
            cursor.close();
        }

        return loans;
    }

    // Get all loans
    public List<Loan> getAllLoans() {
        List<Loan> loans = new ArrayList<>();

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_LOANS,
                null,
                null,
                null,
                null,
                null,
                DatabaseHelper.COLUMN_LOAN_CREATED_AT + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Loan loan = cursorToLoan(cursor);
                loans.add(loan);
            }
            cursor.close();
        }

        return loans;
    }

    // Get overdue loans
    public List<Loan> getOverdueLoans() {
        List<Loan> loans = new ArrayList<>();

        String currentDate = getCurrentDate();
        String selection = DatabaseHelper.COLUMN_LOAN_STATUS + " = ? AND " +
                DatabaseHelper.COLUMN_LOAN_DUE_DATE + " < ?";
        String[] selectionArgs = {Loan.STATUS_DIPINJAM, currentDate};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_LOANS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COLUMN_LOAN_DUE_DATE + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Loan loan = cursorToLoan(cursor);
                loans.add(loan);
            }
            cursor.close();
        }

        return loans;
    }

    // Get loans with detailed information (JOIN with users and books)
    public List<Loan> getLoansWithDetails() {
        List<Loan> loans = new ArrayList<>();

        String query = "SELECT " +
                "l." + DatabaseHelper.COLUMN_LOAN_ID + ", " +
                "l." + DatabaseHelper.COLUMN_LOAN_USER_ID + ", " +
                "l." + DatabaseHelper.COLUMN_LOAN_BOOK_ID + ", " +
                "l." + DatabaseHelper.COLUMN_LOAN_DATE + ", " +
                "l." + DatabaseHelper.COLUMN_LOAN_DUE_DATE + ", " +
                "l." + DatabaseHelper.COLUMN_LOAN_RETURN_DATE + ", " +
                "l." + DatabaseHelper.COLUMN_LOAN_STATUS + ", " +
                "l." + DatabaseHelper.COLUMN_LOAN_FINE + ", " +
                "l." + DatabaseHelper.COLUMN_LOAN_NOTES + ", " +
                "l." + DatabaseHelper.COLUMN_LOAN_CREATED_AT + ", " +
                "l." + DatabaseHelper.COLUMN_LOAN_UPDATED_AT + ", " +
                "u." + DatabaseHelper.COLUMN_USER_FULL_NAME + " as user_name, " +
                "b." + DatabaseHelper.COLUMN_BOOK_TITLE + " as book_title, " +
                "b." + DatabaseHelper.COLUMN_BOOK_AUTHOR + " as book_author " +
                "FROM " + DatabaseHelper.TABLE_LOANS + " l " +
                "JOIN " + DatabaseHelper.TABLE_USERS + " u ON l." + DatabaseHelper.COLUMN_LOAN_USER_ID + " = u." + DatabaseHelper.COLUMN_USER_ID + " " +
                "JOIN " + DatabaseHelper.TABLE_BOOKS + " b ON l." + DatabaseHelper.COLUMN_LOAN_BOOK_ID + " = b." + DatabaseHelper.COLUMN_BOOK_ID + " " +
                "ORDER BY l." + DatabaseHelper.COLUMN_LOAN_CREATED_AT + " DESC";

        Cursor cursor = database.rawQuery(query, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Loan loan = cursorToLoanWithDetails(cursor);
                loans.add(loan);
            }
            cursor.close();
        }

        return loans;
    }

    // Get total loan count
    public int getTotalLoanCount() {
        Cursor cursor = database.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_LOANS, null);

        int count = 0;
        if (cursor != null) {
            cursor.moveToFirst();
            count = cursor.getInt(0);
            cursor.close();
        }

        return count;
    }

    // Get active loan count
    public int getActiveLoanCount() {
        String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_LOANS +
                " WHERE " + DatabaseHelper.COLUMN_LOAN_STATUS + " = ?";
        Cursor cursor = database.rawQuery(query, new String[]{Loan.STATUS_DIPINJAM});

        int count = 0;
        if (cursor != null) {
            cursor.moveToFirst();
            count = cursor.getInt(0);
            cursor.close();
        }

        return count;
    }

    // Get overdue loan count
    public int getOverdueLoanCount() {
        String currentDate = getCurrentDate();
        String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_LOANS +
                " WHERE " + DatabaseHelper.COLUMN_LOAN_STATUS + " = ? AND " +
                DatabaseHelper.COLUMN_LOAN_DUE_DATE + " < ?";
        Cursor cursor = database.rawQuery(query, new String[]{Loan.STATUS_DIPINJAM, currentDate});

        int count = 0;
        if (cursor != null) {
            cursor.moveToFirst();
            count = cursor.getInt(0);
            cursor.close();
        }

        return count;
    }

    // Convert cursor to Loan object
    private Loan cursorToLoan(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_ID));
        int userId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_USER_ID));
        int bookId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_BOOK_ID));
        String tanggalPinjam = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_DATE));
        String tanggalKembali = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_DUE_DATE));
        String tanggalDikembalikan = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_RETURN_DATE));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_STATUS));
        double denda = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_FINE));
        String catatan = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_NOTES));
        String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_CREATED_AT));
        String updatedAt = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOAN_UPDATED_AT));

        return new Loan(id, userId, bookId, tanggalPinjam, tanggalKembali, tanggalDikembalikan,
                status, denda, catatan, createdAt, updatedAt);
    }

    // Convert cursor to Loan object with details
    private Loan cursorToLoanWithDetails(Cursor cursor) {
        Loan loan = cursorToLoan(cursor);

        // Set additional details
        loan.setUserFullName(cursor.getString(cursor.getColumnIndexOrThrow("user_name")));
        loan.setBookTitle(cursor.getString(cursor.getColumnIndexOrThrow("book_title")));
        loan.setBookAuthor(cursor.getString(cursor.getColumnIndexOrThrow("book_author")));

        return loan;
    }
}