package com.example.a221184ariatnashrileriarruan.ui.book;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.a221184ariatnashrileriarruan.adapter.BookAdapter;
import com.example.a221184ariatnashrileriarruan.databinding.FragmentBookBinding;
import com.example.a221184ariatnashrileriarruan.model.Book;

public class BookFragment extends Fragment implements BookAdapter.OnBookClickListener {
    private static final String TAG = "BookFragment";

    private FragmentBookBinding binding;
    private BookViewModel viewModel;
    private BookAdapter bookAdapter;
    private ArrayAdapter<String> categoryAdapter;

    // State untuk mencegah multiple refresh
    private boolean isInitialized = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentBookBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated called");

        try {
            // Initialize ViewModel
            viewModel = new ViewModelProvider(this).get(BookViewModel.class);

            // Setup UI components
            setupRecyclerView();
            setupSearchFunctionality();
            setupCategoryFilter();
            setupClickListeners();

            // Observe LiveData
            observeViewModel();

            isInitialized = true;
            Log.d(TAG, "Fragment initialized successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error initializing fragment", e);
            showErrorMessage("Gagal menginisialisasi halaman: " + e.getMessage());
        }
        
        viewModel.getBooksLiveData().observe(getViewLifecycleOwner(), books -> {
            Log.d(TAG, "Books observer triggered - Size: " + (books != null ? books.size() : "null"));
            if (books != null) {
                for (int i = 0; i < Math.min(3, books.size()); i++) {
                    Book book = books.get(i);
                    Log.d(TAG, "Book " + i + ": " + book.getJudul());
                }
            }

            if (books != null && bookAdapter != null) {
                bookAdapter.updateBooks(books);
                updateEmptyState(books.isEmpty());
            }
        });
    }

    private void setupRecyclerView() {
        try {
            bookAdapter = new BookAdapter(requireContext());
            bookAdapter.setOnBookClickListener(this);

            binding.rvBooks.setLayoutManager(new LinearLayoutManager(requireContext()));
            binding.rvBooks.setAdapter(bookAdapter);
            binding.rvBooks.setHasFixedSize(true);

            Log.d(TAG, "RecyclerView setup completed");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up RecyclerView", e);
            throw e;
        }
    }

    private void setupSearchFunctionality() {
        try {
            binding.etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    // Not needed
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    // Search dengan delay untuk menghindari terlalu banyak request
                    binding.etSearch.removeCallbacks(searchRunnable);
                    binding.etSearch.postDelayed(searchRunnable, 300);
                }

                @Override
                public void afterTextChanged(Editable s) {
                    // Not needed
                }
            });

            Log.d(TAG, "Search functionality setup completed");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up search functionality", e);
            throw e;
        }
    }

    private final Runnable searchRunnable = new Runnable() {
        @Override
        public void run() {
            try {
                if (viewModel != null && binding != null) {
                    String query = binding.etSearch.getText().toString().trim();
                    Log.d(TAG, "Executing search with query: '" + query + "'");
                    viewModel.searchBooks(query);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error executing search", e);
            }
        }
    };

    private void setupCategoryFilter() {
        try {
            // Setup category spinner
            categoryAdapter = new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_spinner_item);
            categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerCategory.setAdapter(categoryAdapter);

            binding.spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    try {
                        String selectedCategory = categoryAdapter.getItem(position);
                        if (selectedCategory != null && viewModel != null) {
                            Log.d(TAG, "Category selected: " + selectedCategory);
                            viewModel.filterByCategory(selectedCategory);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error handling category selection", e);
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    // Not needed
                }
            });

            Log.d(TAG, "Category filter setup completed");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up category filter", e);
            throw e;
        }
    }

    private void setupClickListeners() {
        try {
            // Refresh button
            binding.btnRefresh.setOnClickListener(v -> {
                try {
                    Log.d(TAG, "Refresh button clicked");
                    clearFilters();
                    if (viewModel != null) {
                        viewModel.refreshData();
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error handling refresh click", e);
                    showErrorMessage("Gagal memuat ulang data: " + e.getMessage());
                }
            });

            Log.d(TAG, "Click listeners setup completed");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
            throw e;
        }
    }

    private void observeViewModel() {
        if (viewModel == null) {
            Log.e(TAG, "ViewModel is null, cannot observe");
            return;
        }

        try {
            // Observe books data
            viewModel.getBooksLiveData().observe(getViewLifecycleOwner(), books -> {
                try {
                    Log.d(TAG, "Books data received: " + (books != null ? books.size() + " books" : "null"));

                    if (books != null && bookAdapter != null) {
                        bookAdapter.updateBooks(books);
                        updateEmptyState(books.isEmpty());
                        Log.d(TAG, "Books updated in adapter");
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error updating books in UI", e);
                }
            });

            // Observe categories data
            viewModel.getCategoriesLiveData().observe(getViewLifecycleOwner(), categories -> {
                try {
                    Log.d(TAG, "Categories data received: " + (categories != null ? categories.size() + " categories" : "null"));

                    if (categories != null && categoryAdapter != null) {
                        categoryAdapter.clear();
                        categoryAdapter.addAll(categories);
                        categoryAdapter.notifyDataSetChanged();
                        Log.d(TAG, "Categories updated in spinner");
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error updating categories in UI", e);
                }
            });

            // Observe loading state
            viewModel.getLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
                try {
                    if (isLoading != null && binding != null) {
                        Log.d(TAG, "Loading state: " + isLoading);
                        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);

                        // Disable refresh button saat loading
                        binding.btnRefresh.setEnabled(!isLoading);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error updating loading state", e);
                }
            });

            // Observe book count
            viewModel.getBookCountLiveData().observe(getViewLifecycleOwner(), count -> {
                try {
                    if (count != null && binding != null) {
                        String countText = "Total: " + count + " buku tersedia";
                        binding.tvBookCount.setText(countText);
                        Log.d(TAG, "Book count updated: " + count);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error updating book count", e);
                }
            });

            // Observe error messages
            viewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
                try {
                    if (error != null && !error.trim().isEmpty()) {
                        Log.e(TAG, "Error from ViewModel: " + error);
                        showErrorMessage(error);
                        viewModel.clearError();
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error handling error message", e);
                }
            });

            // Observe general messages
            viewModel.getMessageStateLiveData().observe(getViewLifecycleOwner(), message -> {
                try {
                    if (message != null && !message.trim().isEmpty()) {
                        Log.d(TAG, "Message from ViewModel: " + message);

                        // Hanya show toast jika bukan empty state message
                        if (!message.contains("Tidak ada buku") && !message.contains("Belum ada buku")) {
                            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error handling message", e);
                }
            });

            Log.d(TAG, "ViewModel observers setup completed");

        } catch (Exception e) {
            Log.e(TAG, "Error setting up ViewModel observers", e);
            showErrorMessage("Gagal menghubungkan dengan data: " + e.getMessage());
        }
    }

    private void updateEmptyState(boolean isEmpty) {
        try {
            if (binding != null) {
                if (isEmpty) {
                    binding.layoutEmptyState.setVisibility(View.VISIBLE);
                    binding.rvBooks.setVisibility(View.GONE);
                    Log.d(TAG, "Empty state shown");
                } else {
                    binding.layoutEmptyState.setVisibility(View.GONE);
                    binding.rvBooks.setVisibility(View.VISIBLE);
                    Log.d(TAG, "Books list shown");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating empty state", e);
        }
    }

    private void showErrorMessage(String error) {
        try {
            if (getContext() != null && isAdded()) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Error")
                        .setMessage(error)
                        .setPositiveButton("OK", null)
                        .setNeutralButton("Coba Lagi", (dialog, which) -> {
                            if (viewModel != null) {
                                viewModel.refreshData();
                            }
                        })
                        .show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error showing error dialog", e);
            // Fallback ke Toast
            try {
                if (getContext() != null) {
                    Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
                }
            } catch (Exception e2) {
                Log.e(TAG, "Error showing error toast", e2);
            }
        }
    }

    private void clearFilters() {
        try {
            if (binding != null) {
                binding.etSearch.setText("");
                binding.spinnerCategory.setSelection(0); // Select "Semua"
                Log.d(TAG, "Filters cleared");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error clearing filters", e);
        }
    }

    // BookAdapter.OnBookClickListener implementation
    @Override
    public void onBookClick(Book book) {
        try {
            Log.d(TAG, "Book clicked: " + (book != null ? book.getJudul() : "null"));
            // Implementasi detail buku jika diperlukan
        } catch (Exception e) {
            Log.e(TAG, "Error handling book click", e);
        }
    }

    @Override
    public void onBorrowClick(Book book) {
        try {
            if (book != null) {
                Log.d(TAG, "Borrow clicked for book: " + book.getJudul());

                // Cek apakah buku masih tersedia
                if (book.isAvailable()) {
                    Intent intent = new Intent(requireContext(), PinjamBukuActivity.class);
                    intent.putExtra("book", book);
                    startActivity(intent);
                } else {
                    Toast.makeText(requireContext(), "Buku tidak tersedia", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error handling borrow click", e);
            showErrorMessage("Gagal meminjam buku: " + e.getMessage());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Hanya refresh jika adapter kosong
        if (bookAdapter.getItemCount() == 0) {
            viewModel.refreshData(); // Mungkin dipanggil terlalu cepat
        }
    }

    @Override
    public void onDestroyView() {
        Log.d(TAG, "onDestroyView called");
        super.onDestroyView();

        try {
            // Remove callbacks to prevent memory leaks
            if (binding != null && binding.etSearch != null) {
                binding.etSearch.removeCallbacks(searchRunnable);
            }

            // Clear references
            bookAdapter = null;
            categoryAdapter = null;
            viewModel = null;
            binding = null;
            isInitialized = false;

            Log.d(TAG, "Fragment destroyed cleanly");

        } catch (Exception e) {
            Log.e(TAG, "Error in onDestroyView", e);
        }
    }
}