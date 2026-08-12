package com.example.ecommerceapp.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.util.List;

@Entity(tableName = "products")
public class Product {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String description;
    private double price;
    private double discount;
    private double rating;
    private String imageUrl;
    private int categoryId;
    private boolean isRecommended;
    private boolean isDealOfDay;

    private String firestoreId;
    private int totalReviewsCount;
    @Ignore
    private List<String> images;
    @Ignore
    private List<Review> reviews;

    public Product(String name, String description, double price, double discount, double rating, String imageUrl, int categoryId, boolean isRecommended, boolean isDealOfDay) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.discount = discount;
        this.rating = rating;
        this.imageUrl = imageUrl;
        this.categoryId = categoryId;
        this.isRecommended = isRecommended;
        this.isDealOfDay = isDealOfDay;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public boolean isRecommended() { return isRecommended; }
    public void setRecommended(boolean recommended) { isRecommended = recommended; }
    public boolean isDealOfDay() { return isDealOfDay; }
    public void setDealOfDay(boolean dealOfDay) { this.isDealOfDay = dealOfDay; }

    public String getFirestoreId() { return firestoreId; }
    public void setFirestoreId(String firestoreId) { this.firestoreId = firestoreId; }
    public int getTotalReviewsCount() { return totalReviewsCount; }
    public void setTotalReviewsCount(int totalReviewsCount) { this.totalReviewsCount = totalReviewsCount; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    public List<Review> getReviews() { return reviews; }
    public void setReviews(List<Review> reviews) { this.reviews = reviews; }
}
