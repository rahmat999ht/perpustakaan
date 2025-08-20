package com.example.a221184ariatnashrileriarruan.service;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.a221184ariatnashrileriarruan.DB.DatabaseHelper;
import com.example.a221184ariatnashrileriarruan.model.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UserService {
    private static final String TAG = "UserService";
    private final DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public UserService(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Buka koneksi database
    public void open() {
        database = dbHelper.getWritableDatabase();
    }

    // Tutup koneksi database
    public void close() {
        if (database != null && database.isOpen()) {
            database.close();
        }
    }

    // Hash password menggunakan SHA-256
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            Log.e(TAG, "Error hashing password", e);
            return password; // Fallback (tidak disarankan untuk production)
        }
    }

    // Get current timestamp
    private String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Registrasi user baru
    public long registerUser(User user) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_USER_FULL_NAME, user.getFullName());
        values.put(DatabaseHelper.COLUMN_USER_USERNAME, user.getUsername());
        values.put(DatabaseHelper.COLUMN_USER_PASSWORD, hashPassword(user.getPassword()));
        values.put(DatabaseHelper.COLUMN_USER_CREATED_AT, getCurrentTimestamp());
        values.put(DatabaseHelper.COLUMN_USER_UPDATED_AT, getCurrentTimestamp());

        try {
            long result = database.insert(DatabaseHelper.TABLE_USERS, null, values);
            Log.d(TAG, "User registered with ID: " + result);
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error registering user", e);
            return -1;
        }
    }

    // Login user
    public User loginUser(String username, String password) {
        String hashedPassword = hashPassword(password);
        String selection = DatabaseHelper.COLUMN_USER_USERNAME + " = ? AND " +
                DatabaseHelper.COLUMN_USER_PASSWORD + " = ?";
        String[] selectionArgs = {username, hashedPassword};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_USERS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = cursorToUser(cursor);
            Log.d(TAG, "User login successful: " + username);
        } else {
            Log.d(TAG, "User login failed: " + username);
        }

        if (cursor != null) {
            cursor.close();
        }

        return user;
    }

    // Cek apakah username sudah ada
    public boolean isUsernameExists(String username) {
        String selection = DatabaseHelper.COLUMN_USER_USERNAME + " = ?";
        String[] selectionArgs = {username};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_USERS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        boolean exists = false;
        if (cursor != null) {
            exists = cursor.getCount() > 0;
            cursor.close();
        }

        return exists;
    }

    // Get user by ID
    public User getUserById(int userId) {
        String selection = DatabaseHelper.COLUMN_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_USERS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }

        if (cursor != null) {
            cursor.close();
        }

        return user;
    }

    // Get user by username
    public User getUserByUsername(String username) {
        String selection = DatabaseHelper.COLUMN_USER_USERNAME + " = ?";
        String[] selectionArgs = {username};

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_USERS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }

        if (cursor != null) {
            cursor.close();
        }

        return user;
    }

    // Update user
    public int updateUser(User user) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_USER_FULL_NAME, user.getFullName());
        values.put(DatabaseHelper.COLUMN_USER_USERNAME, user.getUsername());

        // Only update password if it's provided
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            values.put(DatabaseHelper.COLUMN_USER_PASSWORD, hashPassword(user.getPassword()));
        }

        values.put(DatabaseHelper.COLUMN_USER_UPDATED_AT, getCurrentTimestamp());

        String whereClause = DatabaseHelper.COLUMN_USER_ID + " = ?";
        String[] whereArgs = {String.valueOf(user.getId())};

        try {
            int result = database.update(DatabaseHelper.TABLE_USERS, values, whereClause, whereArgs);
            Log.d(TAG, "User updated: " + result + " rows affected");
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error updating user", e);
            return -1;
        }
    }

    // Delete user
    public int deleteUser(int userId) {
        String whereClause = DatabaseHelper.COLUMN_USER_ID + " = ?";
        String[] whereArgs = {String.valueOf(userId)};

        try {
            int result = database.delete(DatabaseHelper.TABLE_USERS, whereClause, whereArgs);
            Log.d(TAG, "User deleted: " + result + " rows affected");
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error deleting user", e);
            return -1;
        }
    }

    // Get all users
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_USERS,
                null,
                null,
                null,
                null,
                null,
                DatabaseHelper.COLUMN_USER_CREATED_AT + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                User user = cursorToUser(cursor);
                users.add(user);
            }
            cursor.close();
        }

        return users;
    }

    // Convert cursor to User object
    private User cursorToUser(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID));
        String fullName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_FULL_NAME));
        String username = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_USERNAME));
        String password = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PASSWORD));
        String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_CREATED_AT));
        String updatedAt = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_UPDATED_AT));

        return new User(id, fullName, username, password, createdAt, updatedAt);
    }

    // Validate user credentials (untuk keperluan change password, dll)
    public boolean validateUser(String username, String password) {
        User user = loginUser(username, password);
        return user != null;
    }

    // Change password
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        if (!validateUser(username, oldPassword)) {
            return false;
        }

        User user = getUserByUsername(username);
        if (user != null) {
            user.setPassword(newPassword);
            return updateUser(user) > 0;
        }

        return false;
    }

    // Get total user count
    public int getTotalUserCount() {
        Cursor cursor = database.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_USERS, null);

        int count = 0;
        if (cursor != null) {
            cursor.moveToFirst();
            count = cursor.getInt(0);
            cursor.close();
        }

        return count;
    }
}
