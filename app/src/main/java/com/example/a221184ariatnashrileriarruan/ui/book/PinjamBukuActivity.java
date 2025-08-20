package com.example.a221184ariatnashrileriarruan.ui.book;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.a221184ariatnashrileriarruan.R;
import com.example.a221184ariatnashrileriarruan.model.Book;
import com.example.a221184ariatnashrileriarruan.model.User;
import com.example.a221184ariatnashrileriarruan.service.BookService;
import com.example.a221184ariatnashrileriarruan.service.LoanService;
import com.example.a221184ariatnashrileriarruan.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class PinjamBukuActivity extends AppCompatActivity {

    private static final String TAG = "PinjamBukuActivity";

    private TextView tvBookTitle, tvBookAuthor, tvBookPublisher, tvBookYear, tvBookStock, tvReturnDate, tvBorrowStatus;
    private Button btnBorrowBook, btnSelectReturnDate;
    private Book book;
    private LoanService loanService;
    private BookService bookService;
    private SessionManager sessionManager;
    private String returnDate;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pinjam_buku);

        Log.d(TAG, "=== PinjamBukuActivity Started ===");

        // Initialize session manager
        sessionManager = new SessionManager(this);

        // Debug session data
        sessionManager.debugSessionData();

        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            Log.e(TAG, "User not logged in!");
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Get current user
        currentUser = sessionManager.getUser();
        if (currentUser == null) {
            Log.e(TAG, "Current user is NULL!");
            Toast.makeText(this, "User tidak ditemukan. Silakan login kembali.", Toast.LENGTH_SHORT).show();
            sessionManager.clearSession();
            finish();
            return;
        }

        if (currentUser.getId() <= 0) {
            Log.e(TAG, "Current user ID is invalid: " + currentUser.getId());
            Toast.makeText(this, "User ID tidak valid. Silakan login kembali.", Toast.LENGTH_SHORT).show();
            sessionManager.clearSession();
            finish();
            return;
        }

        Log.d(TAG, "Current user validated: " + currentUser.getFullName() + " (ID: " + currentUser.getId() + ")");

        // Initialize services - hanya perlu LoanService
        loanService = new LoanService(this);
        bookService = new BookService(this); // Tetap perlu untuk update stock display

        try {
            // Open database connections
            loanService.open();
            bookService.open(); // Tetap buka untuk keperluan display
            Log.d(TAG, "Services opened successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error opening services", e);
            Toast.makeText(this, "Error membuka database: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Get book data from intent
        book = (Book) getIntent().getSerializableExtra("book");
        if (book == null) {
            Log.e(TAG, "Book data is NULL from intent");
            Toast.makeText(this, "Data buku tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Log.d(TAG, "Book loaded: " + book.getJudul() + " (ID: " + book.getId() + ", Stock: " + book.getStok() + ")");

        // Initialize views
        initViews();

        // Display book information
        displayBookInfo();

        // Set click listeners
        setClickListeners();

        Log.d(TAG, "PinjamBukuActivity initialized successfully");
    }

    private void initViews() {
        tvBookTitle = findViewById(R.id.tvBookTitle);
        tvBookAuthor = findViewById(R.id.tvBookAuthor);
        tvBookPublisher = findViewById(R.id.tvBookPublisher);
        tvBookYear = findViewById(R.id.tvBookYear);
        tvBookStock = findViewById(R.id.tvBookStock);
        tvReturnDate = findViewById(R.id.tvReturnDate);
        tvBorrowStatus = findViewById(R.id.tvBorrowStatus);
        btnBorrowBook = findViewById(R.id.btnBorrowBook);
        btnSelectReturnDate = findViewById(R.id.btnSelectReturnDate);

        // Show current user info in title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Pinjam Buku");
            getSupportActionBar().setSubtitle("User: " + currentUser.getFullName());
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void displayBookInfo() {
        tvBookTitle.setText(book.getJudul());
        tvBookAuthor.setText("Pengarang: " + book.getPengarang());
        tvBookPublisher.setText("Penerbit: " + book.getPenerbit());
        tvBookYear.setText("Tahun: " + String.valueOf(book.getTahunTerbit()));

        // Update stock info and check availability
        updateBookStock();
    }

    private void updateBookStock() {
        try {
            Log.d(TAG, "Updating book stock...");
            // Get fresh book data from database
            Book freshBook = bookService.getBookById(book.getId());
            if (freshBook != null) {
                Log.d(TAG, "Fresh book data - Stock: " + freshBook.getStok());
                book = freshBook; // Update local book object
                tvBookStock.setText("Stok: " + String.valueOf(book.getStok()));

                // Enable/disable borrow button based on stock
                if (book.getStok() <= 0) {
                    btnBorrowBook.setEnabled(false);
                    tvBorrowStatus.setText("❌ Buku tidak tersedia (stok habis)");
                    tvBorrowStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    tvBorrowStatus.setVisibility(View.VISIBLE);
                    Log.d(TAG, "Book out of stock");
                } else {
                    btnBorrowBook.setEnabled(true);
                    tvBorrowStatus.setVisibility(View.GONE);
                    Log.d(TAG, "Book available for borrowing");
                }
            } else {
                Log.e(TAG, "Failed to get fresh book data from database");
                Toast.makeText(this, "Gagal mengambil data buku terbaru", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating book stock", e);
            Toast.makeText(this, "Error mengupdate stok buku: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setClickListeners() {
        btnSelectReturnDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });

        btnBorrowBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                borrowBook();
            }
        });
    }

    private void showDatePickerDialog() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Set minimum date to tomorrow
        calendar.add(Calendar.DAY_OF_MONTH, 1);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Format date as yyyy-MM-dd for database compatibility
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(selectedYear, selectedMonth, selectedDay);

                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    returnDate = sdf.format(selectedDate.getTime());

                    // Display formatted date to user
                    SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMMM yyyy", new Locale("id", "ID"));
                    String displayDate = displayFormat.format(selectedDate.getTime());

                    tvReturnDate.setText("Tanggal Kembali: " + displayDate);

                    Log.d(TAG, "Return date selected: " + returnDate + " (display: " + displayDate + ")");
                },
                year, month, day);

        // Set minimum date to tomorrow
        datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
        datePickerDialog.show();
    }

    private void borrowBook() {
        Log.d(TAG, "=== BORROW BOOK PROCESS STARTED ===");

        try {
            // Validate all required data
            Log.d(TAG, "Validating borrow book data...");
            Log.d(TAG, "User ID: " + currentUser.getId());
            Log.d(TAG, "User Name: " + currentUser.getFullName());
            Log.d(TAG, "Book ID: " + book.getId());
            Log.d(TAG, "Book Title: " + book.getJudul());
            Log.d(TAG, "Book Stock: " + book.getStok());
            Log.d(TAG, "Return Date: " + returnDate);

            // Validate stock
            if (book.getStok() <= 0) {
                Log.e(TAG, "Book out of stock");
                Toast.makeText(this, "Buku tidak tersedia (stok habis)", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate return date selection
            if (returnDate == null || returnDate.isEmpty()) {
                Log.e(TAG, "Return date not selected");
                Toast.makeText(this, "Silakan pilih tanggal kembali", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate current user
            if (currentUser.getId() <= 0) {
                Log.e(TAG, "Invalid user ID: " + currentUser.getId());
                Toast.makeText(this, "User ID tidak valid. Silakan login kembali.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Disable button to prevent double submission
            btnBorrowBook.setEnabled(false);
            btnBorrowBook.setText("Memproses...");

            Log.d(TAG, "Calling LoanService.borrowBook()...");

            // Call LoanService borrowBook method
            long result = loanService.borrowBook(currentUser.getId(), book.getId(), returnDate);

            Log.d(TAG, "LoanService.borrowBook() result: " + result);

            if (result > 0) {
                // Success
                Log.d(TAG, "Book borrowed successfully with loan ID: " + result);
                tvBorrowStatus.setText("✅ Buku berhasil dipinjam!");
                tvBorrowStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                tvBorrowStatus.setVisibility(View.VISIBLE);
                Toast.makeText(this, "Buku berhasil dipinjam dengan ID: " + result, Toast.LENGTH_SHORT).show();

                // Update stock display
                updateBookStock();

                Intent returnIntent = new Intent();
                setResult(RESULT_OK, returnIntent);
                finish();
            } else if (result == -2) {
                // User already has active loan for this book
                Log.w(TAG, "User already has active loan for this book");
                tvBorrowStatus.setText("❌ Anda sudah meminjam buku ini");
                tvBorrowStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                tvBorrowStatus.setVisibility(View.VISIBLE);
                Toast.makeText(this, "Anda sudah meminjam buku ini", Toast.LENGTH_SHORT).show();

            } else if (result == -1) {
                // Book not available or out of stock
                Log.e(TAG, "Book not available or out of stock");
                tvBorrowStatus.setText("❌ Buku tidak tersedia");
                tvBorrowStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                tvBorrowStatus.setVisibility(View.VISIBLE);
                Toast.makeText(this, "Buku tidak tersedia atau stok habis", Toast.LENGTH_SHORT).show();

            } else {
                // Other error
                Log.e(TAG, "Unknown error occurred, result: " + result);
                tvBorrowStatus.setText("❌ Gagal meminjam buku");
                tvBorrowStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                tvBorrowStatus.setVisibility(View.VISIBLE);
                Toast.makeText(this, "Gagal meminjam buku. Silakan coba lagi.", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Exception in borrowBook()", e);
            tvBorrowStatus.setText("❌ Terjadi kesalahan sistem");
            tvBorrowStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            tvBorrowStatus.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Terjadi kesalahan sistem: " + e.getMessage(), Toast.LENGTH_LONG).show();

        } finally {
            // Re-enable button
            btnBorrowBook.setEnabled(book.getStok() > 0);
            btnBorrowBook.setText("Pinjam Buku");
            Log.d(TAG, "=== BORROW BOOK PROCESS FINISHED ===");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Closing services...");
        // Close database connections
        try {
            if (loanService != null) {
                loanService.close();
            }
            if (bookService != null) {
                bookService.close();
            }
            Log.d(TAG, "Services closed successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error closing services", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "Activity resumed, refreshing book stock");
        // Refresh book stock when returning to activity
        if (book != null) {
            updateBookStock();
        }
    }
}