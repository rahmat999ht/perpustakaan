package com.example.a221184ariatnashrileriarruan;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.a221184ariatnashrileriarruan.model.User;
import com.example.a221184ariatnashrileriarruan.service.UserService;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    // UI Components
    private TextInputLayout fullNameInputLayout;
    private TextInputLayout usernameInputLayout;
    private TextInputLayout passwordInputLayout;
    private TextInputLayout confirmPasswordInputLayout;

    private TextInputEditText fullNameEditText;
    private TextInputEditText usernameEditText;
    private TextInputEditText passwordEditText;
    private TextInputEditText confirmPasswordEditText;

    private CheckBox termsCheckBox;
    private Button registerButton;
    private TextView loginLinkTextView;
    private TextView termsTextView;

    // Service
    private UserService userService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        initViews();

        // Initialize UserService
        userService = new UserService(this);

        // Set up event listeners
        setupEventListeners();
    }

    private void initViews() {
        // TextInputLayouts
        fullNameInputLayout = findViewById(R.id.fullNameInputLayout);
        usernameInputLayout = findViewById(R.id.usernameInputLayout);
        passwordInputLayout = findViewById(R.id.passwordInputLayout);
        confirmPasswordInputLayout = findViewById(R.id.confirmPasswordInputLayout);

        // TextInputEditTexts
        fullNameEditText = findViewById(R.id.fullNameEditText);
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);

        // Other components
        termsCheckBox = findViewById(R.id.termsCheckBox);
        registerButton = findViewById(R.id.registerButton);
        loginLinkTextView = findViewById(R.id.loginLinkTextView);
        termsTextView = findViewById(R.id.termsTextView);
    }

    private void setupEventListeners() {
        // Register button click listener
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performRegistration();
            }
        });

        // Login link click listener
        loginLinkTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToLogin();
            }
        });

        // Terms and conditions click listener
        termsTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Toggle checkbox when text is clicked
                termsCheckBox.setChecked(!termsCheckBox.isChecked());
                showTermsDialog();
            }
        });

        // Username field focus change listener (untuk real-time validation)
        usernameEditText.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    String username = usernameEditText.getText().toString().trim();
                    if (!TextUtils.isEmpty(username) && username.length() >= 3) {
                        checkUsernameAvailability(username);
                    }
                }
            }
        });
    }

    private void performRegistration() {
        // Clear previous error messages
        clearErrors();

        // Get input values
        String fullName = fullNameEditText.getText().toString().trim();
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();
        boolean isTermsAccepted = termsCheckBox.isChecked();

        // Validate inputs
        if (!validateInputs(fullName, username, password, confirmPassword, isTermsAccepted)) {
            return;
        }

        // Disable register button to prevent multiple clicks
        registerButton.setEnabled(false);
        registerButton.setText("Mendaftar...");

        // Perform registration in background thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Open database connection
                    userService.open();

                    // Check if username already exists
                    boolean usernameExists = userService.isUsernameExists(username);

                    if (usernameExists) {
                        // Username already exists
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                resetRegisterButton();
                                usernameInputLayout.setError("Username sudah digunakan");
                                usernameEditText.requestFocus();
                            }
                        });
                        return;
                    }

                    // Create new user
                    User newUser = new User(fullName, username, password);
                    long userId = userService.registerUser(newUser);

                    // Close database connection
                    userService.close();

                    // Update UI on main thread
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            resetRegisterButton();

                            if (userId != -1) {
                                // Registration successful
                                showToast("Registrasi berhasil! Silakan login dengan akun Anda.");
                                navigateToLogin();
                            } else {
                                // Registration failed
                                showToast("Registrasi gagal. Silakan coba lagi.");
                            }
                        }
                    });

                } catch (Exception e) {
                    // Handle any errors
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            resetRegisterButton();
                            showToast("Terjadi kesalahan. Silakan coba lagi.");
                        }
                    });
                }
            }
        }).start();
    }

    private boolean validateInputs(String fullName, String username, String password,
                                   String confirmPassword, boolean isTermsAccepted) {
        boolean isValid = true;

        // Validate full name
        if (TextUtils.isEmpty(fullName)) {
            fullNameInputLayout.setError("Nama lengkap tidak boleh kosong");
            isValid = false;
        } else if (fullName.length() < 2) {
            fullNameInputLayout.setError("Nama lengkap minimal 2 karakter");
            isValid = false;
        } else if (!fullName.matches("[a-zA-Z\\s]+")) {
            fullNameInputLayout.setError("Nama lengkap hanya boleh berisi huruf dan spasi");
            isValid = false;
        }

        // Validate username
        if (TextUtils.isEmpty(username)) {
            usernameInputLayout.setError("Username tidak boleh kosong");
            isValid = false;
        } else if (username.length() < 3) {
            usernameInputLayout.setError("Username minimal 3 karakter");
            isValid = false;
        } else if (username.length() > 20) {
            usernameInputLayout.setError("Username maksimal 20 karakter");
            isValid = false;
        } else if (!username.matches("[a-zA-Z0-9_]+")) {
            usernameInputLayout.setError("Username hanya boleh berisi huruf, angka, dan underscore");
            isValid = false;
        }

        // Validate password
        if (TextUtils.isEmpty(password)) {
            passwordInputLayout.setError("Password tidak boleh kosong");
            isValid = false;
        } else if (password.length() < 6) {
            passwordInputLayout.setError("Password minimal 6 karakter");
            isValid = false;
        } else if (password.length() > 50) {
            passwordInputLayout.setError("Password maksimal 50 karakter");
            isValid = false;
        }

        // Validate confirm password
        if (TextUtils.isEmpty(confirmPassword)) {
            confirmPasswordInputLayout.setError("Konfirmasi password tidak boleh kosong");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            confirmPasswordInputLayout.setError("Password tidak cocok");
            isValid = false;
        }

        // Validate terms acceptance
        if (!isTermsAccepted) {
            showToast("Anda harus menyetujui syarat dan ketentuan");
            isValid = false;
        }

        return isValid;
    }

    private void checkUsernameAvailability(String username) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    userService.open();
                    boolean exists = userService.isUsernameExists(username);
                    userService.close();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (exists) {
                                usernameInputLayout.setError("Username sudah digunakan");
                            } else {
                                usernameInputLayout.setError(null);
                                // You can add a green checkmark icon here if desired
                            }
                        }
                    });
                } catch (Exception e) {
                    // Handle error silently for real-time check
                }
            }
        }).start();
    }

    private void clearErrors() {
        fullNameInputLayout.setError(null);
        usernameInputLayout.setError(null);
        passwordInputLayout.setError(null);
        confirmPasswordInputLayout.setError(null);
    }

    private void resetRegisterButton() {
        registerButton.setEnabled(true);
        registerButton.setText("DAFTAR");
    }

    private void showTermsDialog() {
        // Simple terms dialog
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Syarat dan Ketentuan")
                .setMessage("Dengan mendaftar, Anda setuju untuk:\n\n" +
                        "1. Menggunakan aplikasi sesuai dengan aturan yang berlaku\n" +
                        "2. Tidak menyalahgunakan sistem perpustakaan\n" +
                        "3. Menjaga kerahasiaan akun Anda\n" +
                        "4. Bertanggung jawab atas semua aktivitas dengan akun Anda\n\n" +
                        "Aplikasi ini akan menyimpan data pribadi Anda sesuai dengan kebijakan privasi kami.")
                .setPositiveButton("Setuju", (dialog, which) -> {
                    termsCheckBox.setChecked(true);
                    dialog.dismiss();
                })
                .setNegativeButton("Tidak Setuju", (dialog, which) -> {
                    termsCheckBox.setChecked(false);
                    dialog.dismiss();
                })
                .show();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, MainActivity.class);
        // Clear the back stack so user can't come back to register
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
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
        // Navigate back to login when back is pressed
        navigateToLogin();
        super.onBackPressed();
    }
}