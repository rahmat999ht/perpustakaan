package com.example.a221184ariatnashrileriarruan.model;

import androidx.annotation.NonNull;
import java.io.Serializable; // Tambahkan ini

public class User implements Serializable {
    private int id;
    private String fullName;
    private String username;
    private String password;
    private String createdAt;
    private String updatedAt;

    // Constructor kosong
    public User() {
    }

    // Constructor untuk create user baru (tanpa ID) - konsisten dengan Book dan Loan
    public User(String fullName, String username, String password) {
        this.fullName = fullName;
        this.username = username;
        this.password = password;
    }

    // Constructor lengkap dengan ID (untuk data dari database)
    public User(int id, String fullName, String username, String password, String createdAt, String updatedAt) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getter dan Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Utility methods untuk validasi
    public boolean isValidForRegistration() {
        return fullName != null && !fullName.trim().isEmpty() &&
                username != null && !username.trim().isEmpty() &&
                password != null && !password.isEmpty() &&
                username.length() >= 3 && password.length() >= 6;
    }

    public boolean isValidUsername() {
        return username != null && username.length() >= 3 &&
                username.matches("^[a-zA-Z0-9_]+$"); // Only alphanumeric and underscore
    }

    public boolean isValidPassword() {
        return password != null && password.length() >= 6;
    }

    // Method untuk mendapatkan display name yang aman
    public String getDisplayName() {
        return fullName != null && !fullName.trim().isEmpty() ? fullName : username;
    }

    @NonNull
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", username='" + username + '\'' +
                // Password intentionally excluded for security
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                '}';
    }

    // Method untuk membersihkan password dari memory (opsional untuk keamanan ekstra)
    public void clearPassword() {
        this.password = null;
    }
}