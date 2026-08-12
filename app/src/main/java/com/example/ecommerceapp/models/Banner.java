package com.example.ecommerceapp.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "banners")
public class Banner {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String imageUrl;
    private String clickUrl;

    public Banner(String imageUrl, String clickUrl) {
        this.imageUrl = imageUrl;
        this.clickUrl = clickUrl;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getClickUrl() { return clickUrl; }
    public void setClickUrl(String clickUrl) { this.clickUrl = clickUrl; }
}
