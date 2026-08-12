package com.example.ecommerceapp;

import android.app.Application;
public class BaseApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        try {
            com.google.firebase.FirebaseApp.initializeApp(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
