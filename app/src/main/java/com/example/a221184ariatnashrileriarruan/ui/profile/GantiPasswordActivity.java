package com.example.a221184ariatnashrileriarruan.ui.profile;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.a221184ariatnashrileriarruan.databinding.ActivityGantiPasswordBinding;
import com.example.a221184ariatnashrileriarruan.model.User;

public class GantiPasswordActivity extends AppCompatActivity {

    private ActivityGantiPasswordBinding binding;
    private EditProfileViewModel viewModel;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGantiPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(EditProfileViewModel.class);

        currentUser = (User) getIntent().getSerializableExtra("CURRENT_USER");
        if (currentUser == null) {
            Toast.makeText(this, "User tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.btnChangePassword.setOnClickListener(v -> changePassword());
    }

    private void changePassword() {
        String oldPass = binding.etOldPassword.getText().toString().trim();
        String newPass = binding.etNewPassword.getText().toString().trim();
        String confirmPass = binding.etConfirmPassword.getText().toString().trim();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            Toast.makeText(this, "Password baru tidak cocok", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = viewModel.changePassword(currentUser.getUsername(), oldPass, newPass);
        if (success) {
            Toast.makeText(this, "Password berhasil diubah", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Password lama salah", Toast.LENGTH_SHORT).show();
        }
    }
}