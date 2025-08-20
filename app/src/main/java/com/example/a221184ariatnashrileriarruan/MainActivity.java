package com.example.a221184ariatnashrileriarruan;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.a221184ariatnashrileriarruan.service.UserService;
import com.example.a221184ariatnashrileriarruan.model.User;
import com.example.a221184ariatnashrileriarruan.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    // UI Components
    private TextInputLayout usernameInputLayout;
    private TextInputLayout passwordInputLayout;
    private TextInputEditText usernameEditText;
    private TextInputEditText passwordEditText;
    private Button loginButton;
    private TextView registerLinkTextView;

    // Service
    private UserService userService;

    // Session Manager
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize SessionManager
        sessionManager = new SessionManager(this);

        // Check if user is already logged in
        if (sessionManager.isLoggedIn()) {
            navigateToDashboard();
            return;
        }

        // Initialize views
        initViews();

        // Initialize UserService
        userService = new UserService(this);

        // Set up event listeners
        setupEventListeners();
    }

    private void initViews() {
        usernameInputLayout = findViewById(R.id.usernameInputLayout);
        passwordInputLayout = findViewById(R.id.passwordInputLayout);
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerLinkTextView = findViewById(R.id.registerLinkTextView);
    }

    private void setupEventListeners() {
        // Login button click listener
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogin();
            }
        });

        // Register link click listener
        registerLinkTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToRegister();
            }
        });
    }

    private void performLogin() {
        // Clear previous error messages
        usernameInputLayout.setError(null);
        passwordInputLayout.setError(null);

        // Get input values
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        // Validate inputs
        if (!validateInputs(username, password)) {
            return;
        }

        // Disable login button to prevent multiple clicks
        loginButton.setEnabled(false);
        loginButton.setText("Memproses...");

        // Perform login in background thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Open database connection
                    userService.open();

                    // Attempt login
                    User user = userService.loginUser(username, password);

                    // Close database connection
                    userService.close();

                    // Update UI on main thread
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            // Reset button
                            loginButton.setEnabled(true);
                            loginButton.setText("MASUK");

                            if (user != null) {
                                // Login successful - save session using SessionManager
                                sessionManager.saveUserSession(user);
                                showToast("Login berhasil! Selamat datang, " + user.getFullName());
                                navigateToDashboard();
                            } else {
                                // Login failed
                                showToast("Username atau password salah!");
                                passwordEditText.setText(""); // Clear password field
                                usernameEditText.requestFocus();
                            }
                        }
                    });
                } catch (Exception e) {
                    // Handle any errors
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            loginButton.setEnabled(true);
                            loginButton.setText("MASUK");
                            showToast("Terjadi kesalahan. Silakan coba lagi.");
                        }
                    });
                }
            }
        }).start();
    }

    private boolean validateInputs(String username, String password) {
        boolean isValid = true;

        // Validate username
        if (TextUtils.isEmpty(username)) {
            usernameInputLayout.setError("Username tidak boleh kosong");
            isValid = false;
        } else if (username.length() < 3) {
            usernameInputLayout.setError("Username minimal 3 karakter");
            isValid = false;
        }

        // Validate password
        if (TextUtils.isEmpty(password)) {
            passwordInputLayout.setError("Password tidak boleh kosong");
            isValid = false;
        } else if (password.length() < 6) {
            passwordInputLayout.setError("Password minimal 6 karakter");
            isValid = false;
        }

        return isValid;
    }

    private void navigateToDashboard() {
        // Get current user from session
        User currentUser = sessionManager.getUser();

        Intent intent = new Intent(this, DashboardActivity.class);

        if (currentUser != null) {
            // Pass user data to dashboard
            intent.putExtra("userId", currentUser.getId());
            intent.putExtra("username", currentUser.getUsername());
            intent.putExtra("fullName", currentUser.getFullName());
        }

        startActivity(intent);
        finish(); // Close login activity
    }

    private void navigateToRegister() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    // Static method to logout using SessionManager
    public static void logout(AppCompatActivity activity) {
        SessionManager sessionManager = new SessionManager(activity);
        sessionManager.clearSession();

        Intent intent = new Intent(activity, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    // Static method to get current user using SessionManager
    public static User getCurrentUser(AppCompatActivity activity) {
        SessionManager sessionManager = new SessionManager(activity);
        return sessionManager.getUser();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Make sure to close database connection if still open
        if (userService != null) {
            userService.close();
        }
    }

    @Override
    public void onBackPressed() {
        // Close app when back pressed on login screen
        finishAffinity();
        super.onBackPressed();
    }
}