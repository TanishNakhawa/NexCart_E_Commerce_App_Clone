package com.example.ecommerceapp.ui.profile;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileViewModel extends AndroidViewModel {

    private final FirebaseAuth auth;
    private final MutableLiveData<FirebaseUser> currentUser = new MutableLiveData<>();

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        auth = FirebaseAuth.getInstance();
        currentUser.setValue(auth.getCurrentUser());
    }

    public LiveData<FirebaseUser> getCurrentUser() {
        return currentUser;
    }

    public void signOut() {
        auth.signOut();
        currentUser.setValue(null);
    }
}
