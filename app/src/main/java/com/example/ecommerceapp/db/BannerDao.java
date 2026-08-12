package com.example.ecommerceapp.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.ecommerceapp.models.Banner;

import java.util.List;

@Dao
public interface BannerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Banner> banners);

    @Query("SELECT * FROM banners")
    LiveData<List<Banner>> getAllBanners();
}
