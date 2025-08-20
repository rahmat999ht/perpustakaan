package com.example.a221184ariatnashrileriarruan.ui.book;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.a221184ariatnashrileriarruan.model.Book;
import com.example.a221184ariatnashrileriarruan.service.BookService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class BookViewModel extends AndroidViewModel {
    private static final String TAG = "BookViewModel";

    private final BookService bookService;
    private final ExecutorService executor;

    // LiveData untuk UI
    private final MutableLiveData<List<Book>> booksLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Book>> filteredBooksLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<String>> categoriesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> messageStateData = new MutableLiveData<>();
    private final MutableLiveData<Integer> bookCountLiveData = new MutableLiveData<>();

    // Data untuk filter dan pencarian
    private String currentSearchQuery = "";
    private String currentCategory = "Semua";
    private List<Book> allBooks = new ArrayList<>();

    // Loading counter untuk handle multiple concurrent operations
    private final AtomicInteger loadingCounter = new AtomicInteger(0);

    // Flags untuk track initialization
    private boolean booksLoaded = false;
    private boolean categoriesLoaded = false;

    public BookViewModel(@NonNull Application application) {
        super(application);
        bookService = new BookService(application);
        executor = Executors.newFixedThreadPool(2);

        // Initialize default values
        bookCountLiveData.setValue(0);
        messageStateData.setValue("");

        // Load initial data
        initializeData();
    }

    private void initializeData() {
        Log.d(TAG, "Starting initialization...");
        loadBooks();
        loadCategories();
    }

    private void setLoading(boolean loading) {
        if (loading) {
            if (loadingCounter.incrementAndGet() == 1) {
                loadingLiveData.setValue(true);
                Log.d(TAG, "Loading started");
            }
        } else {
            if (loadingCounter.decrementAndGet() == 0) {
                loadingLiveData.setValue(false);
                Log.d(TAG, "Loading finished");
            }
        }
    }

    // Getter methods untuk LiveData
    public LiveData<List<Book>> getBooksLiveData() {
        return filteredBooksLiveData;
    }

    public LiveData<List<String>> getCategoriesLiveData() {
        return categoriesLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public LiveData<String> getMessageStateLiveData() {
        return messageStateData;
    }

    public LiveData<Integer> getBookCountLiveData() {
        return bookCountLiveData;
    }

    // Load semua buku dari database
    public void loadBooks() {
        setLoading(true);
        Log.d(TAG, "Starting loadBooks...");

        executor.execute(() -> {
            try {
                bookService.open();
                List<Book> books = bookService.getAllBooks();
                Log.d(TAG, "Retrieved " + books.size() + " books from database");

                // Update data di main thread
                getApplication().getMainExecutor().execute(() -> {
                    try {
                        allBooks.clear();
                        allBooks.addAll(books);
                        booksLiveData.setValue(books);
                        booksLoaded = true;
                        applyFilters();

                        Log.d(TAG, "Books loaded successfully: " + books.size() + " books");

                    } catch (Exception e) {
                        Log.e(TAG, "Error updating UI with books", e);
                        handleError("updating books UI", e);
                    } finally {
                        setLoading(false);
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error loading books from database", e);
                getApplication().getMainExecutor().execute(() -> {
                    handleError("loading books", e);
                    setLoading(false);
                });
            } finally {
                try {
                    bookService.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing book service", e);
                }
            }
        });
    }

    // Load hanya buku yang tersedia (stok > 0)
    public void loadAvailableBooks() {
        setLoading(true);
        Log.d(TAG, "Starting loadAvailableBooks...");

        executor.execute(() -> {
            try {
                bookService.open();
                List<Book> books = bookService.getAvailableBooks();
                Log.d(TAG, "Retrieved " + books.size() + " available books");

                getApplication().getMainExecutor().execute(() -> {
                    try {
                        allBooks.clear();
                        allBooks.addAll(books);
                        booksLiveData.setValue(books);
                        booksLoaded = true;
                        applyFilters();

                    } catch (Exception e) {
                        Log.e(TAG, "Error updating UI with available books", e);
                        handleError("updating available books UI", e);
                    } finally {
                        setLoading(false);
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error loading available books", e);
                getApplication().getMainExecutor().execute(() -> {
                    handleError("loading available books", e);
                    setLoading(false);
                });
            } finally {
                try {
                    bookService.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing book service", e);
                }
            }
        });
    }

    // Load kategori buku
    public void loadCategories() {
        setLoading(true);
        Log.d(TAG, "Starting loadCategories...");

        executor.execute(() -> {
            try {
                bookService.open();
                List<String> categories = bookService.getAllCategories();
                Log.d(TAG, "Retrieved " + categories.size() + " categories");

                // Tambahkan option "Semua" di awal
                List<String> allCategories = new ArrayList<>();
                allCategories.add("Semua");
                allCategories.addAll(categories);

                getApplication().getMainExecutor().execute(() -> {
                    try {
                        categoriesLiveData.setValue(allCategories);
                        categoriesLoaded = true;
                        Log.d(TAG, "Categories loaded successfully");

                    } catch (Exception e) {
                        Log.e(TAG, "Error updating categories UI", e);
                        handleError("updating categories UI", e);
                    } finally {
                        setLoading(false);
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error loading categories", e);
                getApplication().getMainExecutor().execute(() -> {
                    handleError("loading categories", e);
                    setLoading(false);
                });
            } finally {
                try {
                    bookService.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing book service for categories", e);
                }
            }
        });
    }

    // Search buku berdasarkan query
    public void searchBooks(String query) {
        currentSearchQuery = query != null ? query.trim() : "";
        Log.d(TAG, "Search query: '" + currentSearchQuery + "'");
        applyFilters();
    }

    // Filter berdasarkan kategori
    public void filterByCategory(String category) {
        currentCategory = category != null ? category : "Semua";
        Log.d(TAG, "Filter category: '" + currentCategory + "'");
        applyFilters();
    }

    // Apply filter dan search secara bersamaan
    private void applyFilters() {
        if (allBooks == null) {
            Log.w(TAG, "allBooks is null, skipping filter application");
            return;
        }

        List<Book> filteredBooks = new ArrayList<>();

        for (Book book : allBooks) {
            boolean matchesSearch = true;
            boolean matchesCategory = true;

            // Check search query
            if (!currentSearchQuery.isEmpty()) {
                String query = currentSearchQuery.toLowerCase();
                String title = book.getJudul() != null ? book.getJudul().toLowerCase() : "";
                String author = book.getPengarang() != null ? book.getPengarang().toLowerCase() : "";
                String isbn = book.getIsbn() != null ? book.getIsbn().toLowerCase() : "";

                matchesSearch = title.contains(query) || author.contains(query) || isbn.contains(query);
            }

            // Check category
            if (!"Semua".equals(currentCategory)) {
                String bookCategory = book.getKategori() != null ? book.getKategori() : "";
                matchesCategory = currentCategory.equals(bookCategory);
            }

            if (matchesSearch && matchesCategory) {
                filteredBooks.add(book);
            }
        }

        filteredBooksLiveData.setValue(filteredBooks);
        bookCountLiveData.setValue(filteredBooks.size());

        // Update message state
        updateMessageState(filteredBooks.isEmpty());

        Log.d(TAG, "Filtered " + filteredBooks.size() + " books from " + allBooks.size() + " total books");
    }

    private void updateMessageState(boolean isEmpty) {
        if (isEmpty) {
            if (!currentSearchQuery.isEmpty() || !"Semua".equals(currentCategory)) {
                messageStateData.setValue("Tidak ada buku yang sesuai dengan kriteria pencarian");
            } else {
                messageStateData.setValue("Belum ada buku dalam perpustakaan");
            }
        } else {
            messageStateData.setValue("");
        }
    }

    // Get book by ID
    public void getBookById(int bookId, BookCallback callback) {
        setLoading(true);

        executor.execute(() -> {
            try {
                bookService.open();
                Book book = bookService.getBookById(bookId);

                getApplication().getMainExecutor().execute(() -> {
                    try {
                        if (callback != null) {
                            callback.onResult(book);
                        }
                    } finally {
                        setLoading(false);
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error getting book by ID: " + bookId, e);
                getApplication().getMainExecutor().execute(() -> {
                    if (callback != null) {
                        callback.onError("Gagal memuat detail buku: " + e.getMessage());
                    }
                    setLoading(false);
                });
            } finally {
                try {
                    bookService.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing book service", e);
                }
            }
        });
    }

    private void handleError(String operation, Exception e) {
        String errorMsg = "Gagal " + operation + ": " + e.getMessage();
        Log.e(TAG, errorMsg, e);
        errorLiveData.setValue(errorMsg);
    }

    // Update stock buku (dipanggil setelah peminjaman/pengembalian)
    public void updateBookStock(int bookId, int newStock) {
        setLoading(true);

        executor.execute(() -> {
            try {
                bookService.open();
                int result = bookService.updateBookStock(bookId, newStock);

                getApplication().getMainExecutor().execute(() -> {
                    try {
                        if (result > 0) {
                            updateBookInList(bookId, newStock);
                            messageStateData.setValue("Stok buku berhasil diperbarui");
                        } else {
                            errorLiveData.setValue("Gagal memperbarui stok buku");
                        }
                    } finally {
                        setLoading(false);
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error updating book stock", e);
                getApplication().getMainExecutor().execute(() -> {
                    handleError("memperbarui stok buku", e);
                    setLoading(false);
                });
            } finally {
                try {
                    bookService.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing book service", e);
                }
            }
        });
    }

    // Update book in local list
    private void updateBookInList(int bookId, int newStock) {
        for (Book book : allBooks) {
            if (book.getId() == bookId) {
                book.setStok(newStock);
                break;
            }
        }
        applyFilters(); // Refresh filtered list
    }

    // Get statistics
    public void loadBookStatistics(StatisticsCallback callback) {
        setLoading(true);

        executor.execute(() -> {
            try {
                bookService.open();
                int totalBooks = bookService.getTotalBookCount();
                int totalStock = bookService.getTotalBookStock();
                int availableBooks = bookService.getAvailableBookCount();

                getApplication().getMainExecutor().execute(() -> {
                    try {
                        if (callback != null) {
                            callback.onStatisticsLoaded(totalBooks, totalStock, availableBooks);
                        }
                    } finally {
                        setLoading(false);
                    }
                });

            } catch (Exception e) {
                Log.e(TAG, "Error loading statistics", e);
                getApplication().getMainExecutor().execute(() -> {
                    if (callback != null) {
                        callback.onError("Gagal memuat statistik: " + e.getMessage());
                    }
                    setLoading(false);
                });
            } finally {
                try {
                    bookService.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing book service", e);
                }
            }
        });
    }

    // Clear error message
    public void clearError() {
        errorLiveData.setValue(null);
    }

    // Clear message state
    public void clearMessage() {
        messageStateData.setValue("");
    }

    // Refresh data
    public void refreshData() {
        Log.d(TAG, "Refreshing data...");
        booksLoaded = false;
        categoriesLoaded = false;

        // Reset counter untuk fresh start
        loadingCounter.set(0);

        loadBooks();
        loadCategories();
    }

    // Check if data is ready
    public boolean isDataReady() {
        return booksLoaded && categoriesLoaded;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Log.d(TAG, "ViewModel cleared");

        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
        if (bookService != null) {
            try {
                bookService.close();
            } catch (Exception e) {
                Log.e(TAG, "Error closing book service in onCleared", e);
            }
        }
    }

    // Callback interfaces
    public interface BookCallback {
        void onResult(Book book);
        void onError(String error);
    }

    public interface StatisticsCallback {
        void onStatisticsLoaded(int totalBooks, int totalStock, int availableBooks);
        void onError(String error);
    }
}