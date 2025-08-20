package com.example.a221184ariatnashrileriarruan.ui.profile;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.a221184ariatnashrileriarruan.model.User;
import com.example.a221184ariatnashrileriarruan.service.UserService;

public class ProfileViewModel extends ViewModel {

    private final MutableLiveData<User> mUser;
    private final MutableLiveData<Boolean> mIsLoading;
    private final MutableLiveData<String> mErrorMessage;
    private UserService userService;

    public ProfileViewModel() {
        mUser = new MutableLiveData<>();
        mIsLoading = new MutableLiveData<>();
        mErrorMessage = new MutableLiveData<>();
        mIsLoading.setValue(false);
    }

    public LiveData<User> getUser() {
        return mUser;
    }

    public LiveData<Boolean> getIsLoading() {
        return mIsLoading;
    }

    public LiveData<String> getErrorMessage() {
        return mErrorMessage;
    }

    public void loadUserData(Context context, int userId) {
        mIsLoading.setValue(true);
        mErrorMessage.setValue(null);

        // Load user data in background thread
        new Thread(() -> {
            try {
                userService = new UserService(context);
                userService.open();

                User user = userService.getUserById(userId);

                userService.close();

                // Update UI on main thread
                if (user != null) {
                    mUser.postValue(user);
                } else {
                    mErrorMessage.postValue("User tidak ditemukan");
                }

            } catch (Exception e) {
                mErrorMessage.postValue("Terjadi kesalahan saat memuat data");
            } finally {
                mIsLoading.postValue(false);
            }
        }).start();
    }

    public void refreshUserData(Context context, int userId) {
        loadUserData(context, userId);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (userService != null) {
            userService.close();
        }
    }
}