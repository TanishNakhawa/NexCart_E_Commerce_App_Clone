package com.example.ecommerceapp.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "wishlist_items")
public class WishlistItem {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int productId;

    public WishlistItem(int productId) {
        this.productId = productId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
}
