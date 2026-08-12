package com.example.ecommerceapp.ui.home;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.ecommerceapp.R;

public class FullScreenImageActivity extends AppCompatActivity {

    public static final String EXTRA_IMAGE_RES_ID = "extra_image_res_id";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_screen_image);

        ImageView ivFullScreenImage = findViewById(R.id.ivFullScreenImage);
        ImageView btnBack = findViewById(R.id.btnBack);

        int imageResId = getIntent().getIntExtra(EXTRA_IMAGE_RES_ID, 0);
        if (imageResId != 0) {
            ivFullScreenImage.setImageResource(imageResId);
        }

        btnBack.setOnClickListener(v -> finish());
    }
}
