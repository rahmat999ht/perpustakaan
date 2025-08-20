package com.example.a221184ariatnashrileriarruan.ui.profile;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.a221184ariatnashrileriarruan.model.User;
import com.example.a221184ariatnashrileriarruan.service.UserService;

public class EditProfileViewModel extends AndroidViewModel {

    private final UserService userService;

    public EditProfileViewModel(@NonNull Application application) {
        super(application);
        userService = new UserService(application);
        userService.open();
    }

    public int updateUser(User user) {
        return userService.updateUser(user);
    }

    public boolean changePassword(String username, String oldPassword, String newPassword) {
        return userService.changePassword(username, oldPassword, newPassword);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        userService.close();
    }
}