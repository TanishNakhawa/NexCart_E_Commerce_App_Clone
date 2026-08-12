package com.example.ecommerceapp.ui.home;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.ecommerceapp.models.Banner;
import com.example.ecommerceapp.models.Category;
import com.example.ecommerceapp.models.Product;
import com.example.ecommerceapp.repository.HomeRepository;
import java.util.List;

public class HomeViewModel extends AndroidViewModel {
    private final HomeRepository repository;
    private final LiveData<List<Banner>> banners;
    private final LiveData<List<Category>> categories;
    private final LiveData<List<Product>> dealsOfDay;
    private final LiveData<List<Product>> recommendedProducts;
    private final LiveData<List<Product>> yourProducts;
    private final LiveData<List<com.example.ecommerceapp.models.HomeCategorySection>> dynamicCategories;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        repository = new HomeRepository(application);
        banners = repository.getAllBanners();
        categories = repository.getAllCategories();
        dealsOfDay = repository.getDealsOfDay();
        recommendedProducts = repository.getRecommendedProducts();
        yourProducts = repository.getYourProducts();
        
        dynamicCategories = repository.getDynamicHomeCategories();
    }

    public LiveData<List<Banner>> getBanners() {
        return banners;
    }

    public LiveData<List<Category>> getCategories() {
        return categories;
    }

    public LiveData<List<Product>> getDealsOfDay() {
        return dealsOfDay;
    }

    public LiveData<List<Product>> getRecommendedProducts() {
        return recommendedProducts;
    }

    public LiveData<List<Product>> getYourProducts() {
        return yourProducts;
    }

    public LiveData<List<com.example.ecommerceapp.models.HomeCategorySection>> getDynamicCategories() {
        return dynamicCategories;
    }
}
