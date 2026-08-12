package com.example.ecommerceapp.ui.product;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.ecommerceapp.databinding.ActivityProductDetailsBinding;
import com.example.ecommerceapp.models.Product;
import com.example.ecommerceapp.models.Review;
import com.example.ecommerceapp.ui.adapters.ProductImagesAdapter;
import com.example.ecommerceapp.ui.adapters.ReviewAdapter;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProductDetailsActivity extends AppCompatActivity {

    private ActivityProductDetailsBinding binding;
    private ProductDetailsViewModel viewModel;
    private FirebaseFirestore db;
    private Product currentProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(ProductDetailsViewModel.class);
        db = FirebaseFirestore.getInstance();

        setSupportActionBar(binding.toolbarProductDetails);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbarProductDetails.setNavigationOnClickListener(v -> onBackPressed());

        // Setup Reviews RecyclerView
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(this));
        
        android.util.DisplayMetrics displayMetrics = new android.util.DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int height = displayMetrics.heightPixels;
        binding.flImageContainer.getLayoutParams().height = (int) (height * 0.4);
        binding.flImageContainer.requestLayout();

        String firestoreId = getIntent().getStringExtra("PRODUCT_FIRESTORE_ID");
        if (firestoreId != null && !firestoreId.isEmpty()) {
            loadProductFromFirestore(firestoreId);
        } else {
            // Fallback to basic intent data if firestore ID is missing
            int productId = getIntent().getIntExtra("PRODUCT_ID", -1);
            String name = getIntent().getStringExtra("PRODUCT_NAME");
            double price = getIntent().getDoubleExtra("PRODUCT_PRICE", 0);
            String imageUrl = getIntent().getStringExtra("PRODUCT_IMAGE");

            if (productId != -1 && name != null) {
                Product product = new Product(name, "", price, 0, 4.5, imageUrl, 0, false, false);
                product.setId(productId);
                observeProduct(product);
            } else {
                Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void loadProductFromFirestore(String docId) {
        // Show a loading indicator if desired, for now just fetch
        db.collection("products").document(docId).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    currentProduct = parseProductDocument(doc);
                    observeProduct(currentProduct);
                } else {
                    Toast.makeText(this, "Product details not found in database.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            })
            .addOnFailureListener(e -> {
                Log.e("ProductDetails", "Error fetching product", e);
                Toast.makeText(this, "Error loading product details", Toast.LENGTH_SHORT).show();
            });
    }

    private Product parseProductDocument(DocumentSnapshot doc) {
        String name = doc.getString("product_name");
        String description = doc.getString("description");
        Double price = doc.getDouble("price_in_rupees");
        Double discount = doc.getDouble("discount_percent");
        Double rating = doc.getDouble("rating");
        String image = doc.getString("image_url_1"); // Main image

        Product p = new Product(
                name != null ? name : "",
                description != null ? description : "",
                price != null ? price : 0.0,
                discount != null ? discount : 0.0,
                rating != null ? rating : 0.0,
                image != null ? image : "",
                0, false, false
        );
        p.setFirestoreId(doc.getId());
        p.setId(doc.getId().hashCode());

        Long totalReviews = doc.getLong("total_reviews_count");
        p.setTotalReviewsCount(totalReviews != null ? totalReviews.intValue() : 0);

        List<String> images = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            String url = doc.getString("image_url_" + i);
            if (url != null && !url.isEmpty()) {
                images.add(url);
            }
        }
        if (images.isEmpty() && image != null && !image.isEmpty()) {
            images.add(image);
        }
        p.setImages(images);

        List<Map<String, Object>> reviewsData = (List<Map<String, Object>>) doc.get("reviews");
        List<Review> reviewsList = new ArrayList<>();
        if (reviewsData != null) {
            for (Map<String, Object> revMap : reviewsData) {
                Review rev = new Review();
                rev.setAuthor((String) revMap.get("author"));
                rev.setComment((String) revMap.get("comment"));
                rev.setTag((String) revMap.get("tag"));
                rev.setDate((String) revMap.get("date"));
                
                Object ratingObj = revMap.get("rating");
                if (ratingObj instanceof Number) {
                    rev.setRating(((Number) ratingObj).doubleValue());
                }
                reviewsList.add(rev);
            }
        }
        p.setReviews(reviewsList);

        return p;
    }

    private void observeProduct(Product product) {
        double originalPrice = product.getPrice();
        double discountPercentage = product.getDiscount();
        double discountAmount = (originalPrice * discountPercentage) / 100.0;
        double finalPrice = originalPrice - discountAmount;

        binding.tvProductName.setText(product.getName());
        binding.tvDescription.setText(product.getDescription());
        binding.tvRating.setText(String.format(Locale.US, "%.1f ★", product.getRating()));
        
        binding.tvRatingCount.setText(String.format(Locale.US, " | %d Ratings", product.getTotalReviewsCount()));

        if (discountPercentage > 0) {
            binding.tvOriginalPrice.setText(String.format(Locale.US, "₹%.2f", originalPrice));
            binding.tvOriginalPrice.setPaintFlags(binding.tvOriginalPrice.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            binding.tvOriginalPrice.setVisibility(View.VISIBLE);
            
            binding.tvDiscount.setText(String.format(Locale.US, "-%.0f%%", discountPercentage));
            binding.tvDiscount.setVisibility(View.VISIBLE);
            
            binding.tvDiscountAmount.setText(String.format(Locale.US, "(-₹%.2f)", discountAmount));
            binding.tvDiscountAmount.setVisibility(View.VISIBLE);
            
            binding.tvPrice.setText(String.format(Locale.US, "₹%.2f", finalPrice));
        } else {
            binding.tvOriginalPrice.setVisibility(View.GONE);
            binding.tvDiscount.setVisibility(View.GONE);
            binding.tvDiscountAmount.setVisibility(View.GONE);
            binding.tvPrice.setText(String.format(Locale.US, "₹%.2f", originalPrice));
        }

        // Setup Carousel ViewPager2
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            ProductImagesAdapter imageAdapter = new ProductImagesAdapter(product.getImages());
            binding.vpProductImages.setAdapter(imageAdapter);
        }

        // Setup Reviews RecyclerView
        if (product.getReviews() != null && !product.getReviews().isEmpty()) {
            List<Review> allReviews = product.getReviews();
            List<Review> initialReviews = allReviews.size() > 5 ? new ArrayList<>(allReviews.subList(0, 5)) : allReviews;
            ReviewAdapter reviewAdapter = new ReviewAdapter(initialReviews);
            binding.rvReviews.setAdapter(reviewAdapter);
            binding.rvReviews.setVisibility(View.VISIBLE);
            binding.tvReviewsHeader.setVisibility(View.VISIBLE);
            
            if (allReviews.size() > 5) {
                binding.btnShowAllReviews.setVisibility(View.VISIBLE);
                binding.btnShowAllReviews.setOnClickListener(v -> {
                    ReviewAdapter fullAdapter = new ReviewAdapter(allReviews);
                    binding.rvReviews.setAdapter(fullAdapter);
                    binding.btnShowAllReviews.setVisibility(View.GONE);
                });
            } else {
                binding.btnShowAllReviews.setVisibility(View.GONE);
            }
        } else {
            binding.rvReviews.setVisibility(View.GONE);
            binding.tvReviewsHeader.setVisibility(View.GONE); // No reviews
            binding.btnShowAllReviews.setVisibility(View.GONE);
        }

        // Setup Random Seller Info
        String[] cities = {"Mumbai", "Bangalore", "Pune", "Delhi", "Hyderabad", "Chennai"};
        String[] sellers = {"Rahul Electronics", "TechStore India", "Amit Gadgets", "Priya Retail", "SuperMart", "Gadget Guru"};
        
        // Use hashcode of product ID/Name to consistently generate same seller for same product
        int hash = Math.abs(product.getName().hashCode());
        String randomCity = cities[hash % cities.length];
        String randomSeller = sellers[(hash / cities.length) % sellers.length];
        
        binding.tvShipsFrom.setText(randomCity);
        binding.tvSoldBy.setText(randomSeller);

        binding.btnAddToCart.setOnClickListener(v -> {
            viewModel.addToCart(product, finalPrice, originalPrice, discountPercentage);
            Toast.makeText(this, "Added to Cart!", Toast.LENGTH_SHORT).show();
        });

        binding.btnBuyNow.setOnClickListener(v -> {
            viewModel.addToCart(product, finalPrice, originalPrice, discountPercentage);
            android.content.Intent intent = new android.content.Intent(this, com.example.ecommerceapp.ui.checkout.CheckoutActivity.class);
            intent.putExtra("DIRECT_BUY_NOW", true);
            startActivity(intent);
        });
    }
}
