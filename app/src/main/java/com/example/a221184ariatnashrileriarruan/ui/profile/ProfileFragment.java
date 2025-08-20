package com.example.a221184ariatnashrileriarruan.ui.profile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.a221184ariatnashrileriarruan.MainActivity;
import com.example.a221184ariatnashrileriarruan.R;
import com.example.a221184ariatnashrileriarruan.databinding.FragmentProfileBinding;
import com.example.a221184ariatnashrileriarruan.model.User;
import com.example.a221184ariatnashrileriarruan.ui.profile.EditProfileActivity;
import com.example.a221184ariatnashrileriarruan.ui.profile.GantiPasswordActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel profileViewModel;

    // UI
    private TextView fullNameTextView;
    private TextView usernameTextView;
    private TextView statusTextView;
    private TextView userIdTextView;
    private TextView joinDateTextView;
    private TextView lastUpdateTextView;
    private Button editProfileButton;
    private Button changePasswordButton;
    private Button logoutButton;
    private ProgressBar loadingProgressBar;

    // Data
    private int currentUserId;
    private User currentUser;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        getCurrentUserData();
        initViews();
        setupObservers();
        setupEventListeners();

        if (currentUserId != -1) {
            profileViewModel.loadUserData(requireContext(), currentUserId);
        } else {
            showError("Data pengguna tidak ditemukan");
        }
        return root;
    }

    private void getCurrentUserData() {
        SharedPreferences sp = requireActivity()
                .getSharedPreferences("LoginPrefs", requireContext().MODE_PRIVATE);
        currentUserId = sp.getInt("userId", -1);
    }

    private void initViews() {
        fullNameTextView   = binding.fullNameTextView;
        usernameTextView   = binding.usernameTextView;
        statusTextView     = binding.statusTextView;
        userIdTextView     = binding.userIdTextView;
        joinDateTextView   = binding.joinDateTextView;
        lastUpdateTextView = binding.lastUpdateTextView;
        editProfileButton  = binding.editProfileButton;
        changePasswordButton = binding.changePasswordButton;
        logoutButton       = binding.logoutButton;
        loadingProgressBar = binding.loadingProgressBar;
    }

    private void setupObservers() {
        profileViewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                currentUser = user;
                displayUserData(user);
            }
        });

        profileViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            loadingProgressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            editProfileButton.setEnabled(!isLoading);
            changePasswordButton.setEnabled(!isLoading);
            logoutButton.setEnabled(!isLoading);
        });

        profileViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) showError(error);
        });
    }

    private void setupEventListeners() {
        editProfileButton.setOnClickListener(v -> {
            if (currentUser != null) {
                Intent intent = new Intent(requireContext(), EditProfileActivity.class);
                intent.putExtra("CURRENT_USER", currentUser);
                startActivityForResult(intent, 1001);
            } else {
                Toast.makeText(requireContext(), "User belum login", Toast.LENGTH_SHORT).show();
            }
        });

        changePasswordButton.setOnClickListener(v -> {
            if (currentUser != null) {
                Intent intent = new Intent(requireContext(), GantiPasswordActivity.class);
                intent.putExtra("CURRENT_USER", currentUser);
                startActivity(intent);
            } else {
                Toast.makeText(requireContext(), "User belum login", Toast.LENGTH_SHORT).show();
            }
        });

        logoutButton.setOnClickListener(v -> showLogoutConfirmation());
    }

    private void displayUserData(User user) {
        fullNameTextView.setText(user.getFullName());
        usernameTextView.setText("@" + user.getUsername());
        userIdTextView.setText(String.valueOf(user.getId()));
        joinDateTextView.setText(formatDate(user.getCreatedAt()));
        lastUpdateTextView.setText(formatDate(user.getUpdatedAt()));
        statusTextView.setText("Anggota Aktif");
    }

    private String formatDate(String dateString) {
        if (dateString == null || dateString.isEmpty()) return "Tidak diketahui";
        try {
            SimpleDateFormat input  = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            SimpleDateFormat output = new SimpleDateFormat("d MMMM yyyy", new Locale("id", "ID"));
            Date date = input.parse(dateString);
            return output.format(date);
        } catch (ParseException e) {
            return dateString;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == requireActivity().RESULT_OK && data != null) {
            User updatedUser = (User) data.getSerializableExtra("UPDATED_USER");
            if (updatedUser != null) {
                currentUser = updatedUser;
                displayUserData(updatedUser);
                Toast.makeText(requireContext(), "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah Anda yakin ingin keluar dari aplikasi?")
                .setPositiveButton("Ya, Logout", (dialog, which) -> performLogout())
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .setCancelable(true) // Allow dismiss dengan back button
                .show();
    }

    private void performLogout() {
        // Check if fragment is still attached to avoid crashes
        if (!isAdded() || getActivity() == null || getActivity().isFinishing()) {
            return;
        }

        // Show loading state
        setLoadingState(true);

        // Clear SharedPreferences immediately
        SharedPreferences sp = requireActivity()
                .getSharedPreferences("LoginPrefs", requireContext().MODE_PRIVATE);
        sp.edit().clear().apply();

        // Perform logout with slight delay for better UX
        new Thread(() -> {
            try {
                Thread.sleep(500); // Reduced delay
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            // Check again if fragment is still attached
            if (isAdded() && getActivity() != null && !getActivity().isFinishing()) {
                requireActivity().runOnUiThread(this::navigateToLogin);
            }
        }).start();
    }

    private void setLoadingState(boolean isLoading) {
        if (loadingProgressBar != null) {
            loadingProgressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
        if (editProfileButton != null) {
            editProfileButton.setEnabled(!isLoading);
        }
        if (changePasswordButton != null) {
            changePasswordButton.setEnabled(!isLoading);
        }
        if (logoutButton != null) {
            logoutButton.setEnabled(!isLoading);
        }
    }

    private void navigateToLogin() {
        try {
            // Show success message
            Toast.makeText(requireContext(), "Berhasil logout", Toast.LENGTH_SHORT).show();

            // Navigate based on MainActivity method availability
            if (getActivity() instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) getActivity();
                // Check if the method exists and call it
                try {
                    MainActivity.logout(mainActivity);
                } catch (Exception e) {
                    // Fallback if MainActivity.logout() doesn't exist or fails
                    navigateToLoginActivity();
                }
            } else {
                navigateToLoginActivity();
            }
        } catch (Exception e) {
            // Fallback navigation
            navigateToLoginActivity();
        }
    }

    private void navigateToLoginActivity() {
        try {
            // Navigate to Login Activity (adjust class name as needed)
            Intent intent = new Intent(requireContext(), com.example.a221184ariatnashrileriarruan.MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            // Finish current activity
            if (getActivity() != null) {
                getActivity().finish();
            }
        } catch (Exception e) {
            // Last resort - just finish the activity
            if (getActivity() != null) {
                getActivity().finish();
            }
        }
    }

    private void showError(String msg) {
        if (isAdded() && getContext() != null) {
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}