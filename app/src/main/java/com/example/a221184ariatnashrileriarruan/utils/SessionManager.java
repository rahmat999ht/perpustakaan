package com.example.a221184ariatnashrileriarruan.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.a221184ariatnashrileriarruan.model.User;

public class SessionManager {
    private static final String TAG = "SessionManager";

    // Gunakan nama dan key yang sama dengan MainActivity
    private static final String PREF_NAME = "LoginPrefs";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_FULL_NAME = "fullName";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();

        // Debug log untuk memeriksa session
        Log.d(TAG, "SessionManager initialized");
        Log.d(TAG, "Is logged in: " + isLoggedIn());
        Log.d(TAG, "User ID: " + getUserId());
        Log.d(TAG, "Full name: " + getFullName());
    }

    // Save user session
    public void saveUserSession(User user) {
        Log.d(TAG, "Saving user session: " + user.getFullName() + " (ID: " + user.getId() + ")");

        editor.putInt(KEY_USER_ID, user.getId());
        editor.putString(KEY_FULL_NAME, user.getFullName());
        editor.putString(KEY_USERNAME, user.getUsername());
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        boolean success = editor.commit(); // Gunakan commit untuk memastikan data tersimpan

        Log.d(TAG, "Session saved successfully: " + success);

        // Verify saved data
        Log.d(TAG, "Verification - User ID: " + getUserId());
        Log.d(TAG, "Verification - Is logged in: " + isLoggedIn());
    }

    // Get user ID
    public int getUserId() {
        int userId = pref.getInt(KEY_USER_ID, -1);
        Log.d(TAG, "Getting user ID: " + userId);
        return userId;
    }

    // Get full name
    public String getFullName() {
        String fullName = pref.getString(KEY_FULL_NAME, "");
        Log.d(TAG, "Getting full name: " + fullName);
        return fullName;
    }

    // Get username
    public String getUsername() {
        String username = pref.getString(KEY_USERNAME, "");
        Log.d(TAG, "Getting username: " + username);
        return username;
    }

    // Check if user is logged in
    public boolean isLoggedIn() {
        boolean loggedIn = pref.getBoolean(KEY_IS_LOGGED_IN, false);
        Log.d(TAG, "Checking if logged in: " + loggedIn);
        return loggedIn;
    }

    // Get user object
    public User getUser() {
        Log.d(TAG, "Getting user object");

        if (!isLoggedIn()) {
            Log.d(TAG, "User not logged in, returning null");
            return null;
        }

        int userId = getUserId();
        if (userId <= 0) {
            Log.e(TAG, "Invalid user ID: " + userId);
            return null;
        }

        User user = new User();
        user.setId(userId);
        user.setFullName(getFullName());
        user.setUsername(getUsername());

        Log.d(TAG, "Returning user: " + user.getFullName() + " (ID: " + user.getId() + ")");
        return user;
    }

    // Clear session (logout)
    public void clearSession() {
        Log.d(TAG, "Clearing session");
        editor.clear();
        editor.commit();
    }

    // Update user info (if needed)
    public void updateUserInfo(String fullName, String username) {
        Log.d(TAG, "Updating user info: " + fullName + " / " + username);
        editor.putString(KEY_FULL_NAME, fullName);
        editor.putString(KEY_USERNAME, username);
        editor.commit();
    }

    // Method untuk debug - melihat semua data di SharedPreferences
    public void debugSessionData() {
        Log.d(TAG, "=== DEBUG SESSION DATA ===");
        Log.d(TAG, "SharedPreferences name: " + PREF_NAME);
        Log.d(TAG, "Is logged in: " + isLoggedIn());
        Log.d(TAG, "User ID: " + getUserId());
        Log.d(TAG, "Username: " + getUsername());
        Log.d(TAG, "Full name: " + getFullName());
        Log.d(TAG, "=========================");
    }
}