package com.example.ecommerceapp.ui.profile;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.ecommerceapp.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText etFullName;
    private TextInputEditText etMobile;
    private TextInputEditText etDob;
    private Button btnSaveProfile;
    private TextView btnCancel;

    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        etFullName = findViewById(R.id.etFullName);
        etMobile = findViewById(R.id.etMobile);
        etDob = findViewById(R.id.etDob);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnCancel = findViewById(R.id.btnCancel);

        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        btnCancel.setOnClickListener(v -> finish());

        if (currentUser != null) {
            loadUserProfile();
        } else {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnSaveProfile.setOnClickListener(v -> saveUserProfile());
    }

    private void loadUserProfile() {
        db.collection("Users").document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        String phone = documentSnapshot.getString("phone");
                        String dob = documentSnapshot.getString("dob");

                        if (name != null) etFullName.setText(name);
                        if (phone != null) etMobile.setText(phone);
                        if (dob != null) etDob.setText(dob);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load profile data", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveUserProfile() {
        String name = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
        String phone = etMobile.getText() != null ? etMobile.getText().toString().trim() : "";
        String dob = etDob.getText() != null ? etDob.getText().toString().trim() : "";

        if (name.isEmpty()) {
            etFullName.setError("Name is required");
            etFullName.requestFocus();
            return;
        }

        Map<String, Object> profileUpdates = new HashMap<>();
        profileUpdates.put("name", name);
        profileUpdates.put("phone", phone);
        profileUpdates.put("dob", dob);

        db.collection("Users").document(currentUser.getUid())
                .update(profileUpdates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    // If the document doesn't exist yet, create it
                    db.collection("Users").document(currentUser.getUid())
                            .set(profileUpdates)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Profile saved successfully", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e2 -> {
                                Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
                            });
                });
    }
}
