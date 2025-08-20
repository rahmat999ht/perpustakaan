package com.example.a221184ariatnashrileriarruan.ui.home;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.a221184ariatnashrileriarruan.model.Loan;
import com.example.a221184ariatnashrileriarruan.service.BookService;
import com.example.a221184ariatnashrileriarruan.service.LoanService;
import com.example.a221184ariatnashrileriarruan.service.UserService;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeViewModel extends AndroidViewModel {

    private static final String TAG = "HomeViewModel";
    private static final int RECENT_LOANS_LIMIT = 5;

    // Services
    private BookService bookService;
    private LoanService loanService;
    private UserService userService;
    private ExecutorService executor;

    // LiveData for UI
    private final MutableLiveData<Integer> totalBooks = new MutableLiveData<>();
    private final MutableLiveData<Integer> availableBooks = new MutableLiveData<>();
    private final MutableLiveData<Integer> activeLoans = new MutableLiveData<>();
    private final MutableLiveData<Integer> overdueLoans = new MutableLiveData<>();
    private final MutableLiveData<Integer> totalUsers = new MutableLiveData<>();
    private final MutableLiveData<Integer> totalLoans = new MutableLiveData<>();
    private final MutableLiveData<String> currentDate = new MutableLiveData<>();
    private final MutableLiveData<String> lastUpdate = new MutableLiveData<>();
    private final MutableLiveData<List<Loan>> recentLoans = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public HomeViewModel(@NonNull Application application) {
        super(application);

        // Initialize services
        bookService = new BookService(application);
        loanService = new LoanService(application);
        userService = new UserService(application);
        executor = Executors.newFixedThreadPool(2);

        // Initialize current date
        updateCurrentDate();

        // Load initial data
        loadAllData();
    }

    // Getter methods for LiveData
    public LiveData<Integer> getTotalBooks() { return totalBooks; }
    public LiveData<Integer> getAvailableBooks() { return availableBooks; }
    public LiveData<Integer> getActiveLoans() { return activeLoans; }
    public LiveData<Integer> getOverdueLoans() { return overdueLoans; }
    public LiveData<Integer> getTotalUsers() { return totalUsers; }
    public LiveData<Integer> getTotalLoans() { return totalLoans; }
    public LiveData<String> getCurrentDate() { return currentDate; }
    public LiveData<String> getLastUpdate() { return lastUpdate; }
    public LiveData<List<Loan>> getRecentLoans() { return recentLoans; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getError() { return error; }

    /**
     * Load all dashboard data
     */
    public void loadAllData() {
        isLoading.postValue(true);
        error.postValue(null);

        executor.execute(() -> {
            try {
                // Open database connections
                bookService.open();
                loanService.open();
                userService.open();

                // Load statistics
                loadBookStatistics();
                loadLoanStatistics();
                loadUserStatistics();
                loadRecentActivity();

                // Update last update time
                updateLastUpdateTime();

                isLoading.postValue(false);

            } catch (Exception e) {
                Log.e(TAG, "Error loading dashboard data", e);
                error.postValue("Gagal memuat data dashboard: " + e.getMessage());
                isLoading.postValue(false);
            } finally {
                // Close database connections
                bookService.close();
                loanService.close();
                userService.close();
            }
        });
    }

    /**
     * Load book statistics
     */
    private void loadBookStatistics() {
        try {
            int totalBooksCount = bookService.getTotalBookCount();
            int availableBooksCount = bookService.getAvailableBookCount();

            totalBooks.postValue(totalBooksCount);
            availableBooks.postValue(availableBooksCount);

            Log.d(TAG, "Book statistics loaded - Total: " + totalBooksCount + ", Available: " + availableBooksCount);
        } catch (Exception e) {
            Log.e(TAG, "Error loading book statistics", e);
        }
    }

    /**
     * Load loan statistics
     */
    private void loadLoanStatistics() {
        try {
            int activeLoansCount = loanService.getActiveLoanCount();
            int overdueLoansCount = loanService.getOverdueLoanCount();
            int totalLoansCount = loanService.getTotalLoanCount();

            activeLoans.postValue(activeLoansCount);
            overdueLoans.postValue(overdueLoansCount);
            totalLoans.postValue(totalLoansCount);

            Log.d(TAG, "Loan statistics loaded - Active: " + activeLoansCount +
                    ", Overdue: " + overdueLoansCount + ", Total: " + totalLoansCount);
        } catch (Exception e) {
            Log.e(TAG, "Error loading loan statistics", e);
        }
    }

    /**
     * Load user statistics
     */
    private void loadUserStatistics() {
        try {
            int totalUsersCount = userService.getTotalUserCount();
            totalUsers.postValue(totalUsersCount);

            Log.d(TAG, "User statistics loaded - Total: " + totalUsersCount);
        } catch (Exception e) {
            Log.e(TAG, "Error loading user statistics", e);
        }
    }

    /**
     * Load recent loan activity
     */
    private void loadRecentActivity() {
        try {
            List<Loan> loans = loanService.getLoansWithDetails();

            // Limit to recent loans only
            if (loans.size() > RECENT_LOANS_LIMIT) {
                loans = loans.subList(0, RECENT_LOANS_LIMIT);
            }

            recentLoans.postValue(loans);

            Log.d(TAG, "Recent activity loaded - " + loans.size() + " loans");
        } catch (Exception e) {
            Log.e(TAG, "Error loading recent activity", e);
        }
    }

    /**
     * Update current date display
     */
    private void updateCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        String formattedDate = sdf.format(new Date());
        currentDate.postValue("Hari ini: " + formattedDate);
    }

    /**
     * Update last update time
     */
    private void updateLastUpdateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        String formattedTime = sdf.format(new Date());
        lastUpdate.postValue(formattedTime);
    }

    /**
     * Refresh all data
     */
    public void refreshData() {
        updateCurrentDate();
        loadAllData();
    }

    /**
     * Load specific book statistics only
     */
    public void loadBookStatisticsOnly() {
        executor.execute(() -> {
            try {
                bookService.open();
                loadBookStatistics();
                updateLastUpdateTime();
            } catch (Exception e) {
                Log.e(TAG, "Error loading book statistics", e);
            } finally {
                bookService.close();
            }
        });
    }

    /**
     * Load specific loan statistics only
     */
    public void loadLoanStatisticsOnly() {
        executor.execute(() -> {
            try {
                loanService.open();
                loadLoanStatistics();
                loadRecentActivity();
                updateLastUpdateTime();
            } catch (Exception e) {
                Log.e(TAG, "Error loading loan statistics", e);
            } finally {
                loanService.close();
            }
        });
    }

    /**
     * Check if there are any overdue loans
     */
    public boolean hasOverdueLoans() {
        Integer overdue = overdueLoans.getValue();
        return overdue != null && overdue > 0;
    }

    /**
     * Get welcome message based on time of day
     */
    public String getWelcomeMessage() {
//        int hour = new Date().getHours();
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        if (hour < 12) {
            return "Selamat pagi! Mari mulai hari dengan membaca";
        } else if (hour < 17) {
            return "Selamat siang! Jelajahi koleksi buku terbaru kami";
        } else {
            return "Selamat sore! Waktu yang tepat untuk membaca pinjaman buku";
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();

        // Shutdown executor
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }

        // Close any open connections
        if (bookService != null) {
            bookService.close();
        }
        if (loanService != null) {
            loanService.close();
        }
        if (userService != null) {
            userService.close();
        }
    }
}