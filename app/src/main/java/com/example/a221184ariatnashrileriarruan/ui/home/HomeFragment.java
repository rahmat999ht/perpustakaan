package com.example.a221184ariatnashrileriarruan.ui.home;

//import android.content.Intent;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

//import com.example.a221184ariatnashrileriarruan.R;
import com.example.a221184ariatnashrileriarruan.adapter.RecentLoanAdapter;
import com.example.a221184ariatnashrileriarruan.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel homeViewModel;
    private RecentLoanAdapter recentLoanAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        // Initialize ViewModel
        homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        // Initialize ViewBinding
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        setupClickListeners();
        observeViewModel();
        setupSwipeRefresh();

        // Load initial data
        homeViewModel.loadAllData();
    }

    /**
     * Setup RecyclerView for recent loans
     */
    private void setupRecyclerView() {
        recentLoanAdapter = new RecentLoanAdapter();
        binding.rvRecentLoans.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvRecentLoans.setAdapter(recentLoanAdapter);
        binding.rvRecentLoans.setNestedScrollingEnabled(false);
    }

    /**
     * Setup click listeners for buttons and actions
     */
    private void setupClickListeners() {
        // See All Loans link
        binding.tvSeeAllLoans.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), RiwayatPinjamanActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Setup SwipeRefreshLayout (if you want to add pull-to-refresh functionality)
     */
    private void setupSwipeRefresh() {
        // You can wrap the ScrollView with SwipeRefreshLayout in XML if needed
        // For now, we'll handle refresh through ViewModel
    }

    /**
     * Observe ViewModel data and update UI
     */
    private void observeViewModel() {
        // Observe current date
        homeViewModel.getCurrentDate().observe(getViewLifecycleOwner(), date -> {
            binding.tvCurrentDate.setText(date);
        });

        // Observe welcome message
        binding.tvWelcomeMessage.setText(homeViewModel.getWelcomeMessage());

        // Observe book statistics
        homeViewModel.getTotalBooks().observe(getViewLifecycleOwner(), count -> {
            binding.tvTotalBooks.setText(String.valueOf(count != null ? count : 0));
        });

        homeViewModel.getAvailableBooks().observe(getViewLifecycleOwner(), count -> {
            binding.tvAvailableBooks.setText(String.valueOf(count != null ? count : 0));
        });

        // Observe loan statistics
        homeViewModel.getActiveLoans().observe(getViewLifecycleOwner(), count -> {
            binding.tvActiveLoans.setText(String.valueOf(count != null ? count : 0));
        });

        homeViewModel.getOverdueLoans().observe(getViewLifecycleOwner(), count -> {
            binding.tvOverdueLoans.setText(String.valueOf(count != null ? count : 0));

            // Change color if there are overdue loans
            if (count != null && count > 0) {
                binding.tvOverdueLoans.setTextColor(getResources().getColor(android.R.color.holo_red_dark, null));
            }
        });

        // Observe recent loans
        homeViewModel.getRecentLoans().observe(getViewLifecycleOwner(), loans -> {
            if (loans != null && !loans.isEmpty()) {
                binding.rvRecentLoans.setVisibility(View.VISIBLE);
                binding.tvNoRecentActivity.setVisibility(View.GONE);
                recentLoanAdapter.updateLoans(loans);
            } else {
                binding.rvRecentLoans.setVisibility(View.GONE);
                binding.tvNoRecentActivity.setVisibility(View.VISIBLE);
            }
        });

        // Observe loading state
        homeViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            // You can show/hide progress indicators here
            // For example, show a progress bar or shimmer effect
            if (isLoading != null && isLoading) {
                // Show loading state
            } else {
                // Hide loading state
            }
        });

        // Observe errors
        homeViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Refresh dashboard data
     */
    public void refreshData() {
        if (homeViewModel != null) {
            homeViewModel.refreshData();
        }
    }

    /**
     * Called when returning from other activities to refresh data
     */
    @Override
    public void onResume() {
        super.onResume();

        // Refresh data when fragment becomes visible again
        if (homeViewModel != null) {
            homeViewModel.loadBookStatisticsOnly();
            homeViewModel.loadLoanStatisticsOnly();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        recentLoanAdapter = null;
    }
}