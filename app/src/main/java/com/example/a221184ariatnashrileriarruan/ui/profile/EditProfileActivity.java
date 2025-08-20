package com.example.a221184ariatnashrileriarruan.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.a221184ariatnashrileriarruan.databinding.ActivityEditProfileBinding;
import com.example.a221184ariatnashrileriarruan.model.User;

public class EditProfileActivity extends AppCompatActivity {

    private ActivityEditProfileBinding binding;
    private EditProfileViewModel viewModel;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(EditProfileViewModel.class);

        currentUser = (User) getIntent().getSerializableExtra("CURRENT_USER");
        if (currentUser == null) {
            Toast.makeText(this, "User tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.etFullName.setText(currentUser.getFullName());
        binding.etUsername.setText(currentUser.getUsername());

        binding.btnSave.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        String fullName = binding.etFullName.getText().toString().trim();
        String username = binding.etUsername.getText().toString().trim();

        if (fullName.isEmpty() || username.isEmpty()) {
            Toast.makeText(this, "Nama lengkap dan username tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        currentUser.setFullName(fullName);
        currentUser.setUsername(username);

        int result = viewModel.updateUser(currentUser);
        if (result > 0) {
            Toast.makeText(this, "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show();
            Intent resultIntent = new Intent();
            resultIntent.putExtra("CURRENT_USER", currentUser);
            setResult(RESULT_OK, resultIntent);
            finish();
        } else {
            Toast.makeText(this, "Gagal memperbarui profil", Toast.LENGTH_SHORT).show();
        }
    }
}