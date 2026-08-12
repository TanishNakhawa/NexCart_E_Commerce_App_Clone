package com.example.ecommerceapp.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.ecommerceapp.databinding.FragmentProfileBinding;
import com.example.ecommerceapp.ui.auth.LoginActivity;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private ProfileViewModel profileViewModel;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        profileViewModel.getCurrentUser().observe(getViewLifecycleOwner(), firebaseUser -> {
            if (firebaseUser != null) {
                // Fetch username from Firestore Users collection by document id
                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        .collection("Users")
                        .document(firebaseUser.getUid())
                        .get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists()) {
                                String name = documentSnapshot.getString("name");
                                if (name != null && !name.isEmpty()) {
                                    binding.tvUserName.setText(name);
                                } else {
                                    binding.tvUserName.setText("E-Commerce User");
                                }
                            } else {
                                binding.tvUserName.setText("E-Commerce User");
                            }
                        })
                        .addOnFailureListener(e -> {
                            binding.tvUserName.setText("E-Commerce User");
                        });
                binding.tvUserEmail.setText(firebaseUser.getEmail());
                
                // If we have a photo URL, we could load it with Glide here
                // if (firebaseUser.getPhotoUrl() != null) {
                //    Glide.with(this).load(firebaseUser.getPhotoUrl()).circleCrop().into(binding.ivAvatar);
                // }
            }
        });

        binding.btnMyAddresses.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), com.example.ecommerceapp.ui.address.MyAddressesActivity.class);
            startActivity(intent);
        });

        binding.btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), com.example.ecommerceapp.ui.profile.EditProfileActivity.class);
            startActivity(intent);
        });

        binding.btnAppSettings.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), com.example.ecommerceapp.ui.settings.AppSettingsActivity.class);
            startActivity(intent);
        });

        binding.btnLogout.setOnClickListener(v -> {
            profileViewModel.signOut();
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            // Clear the back stack so the user cannot navigate back to the app without logging in
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
