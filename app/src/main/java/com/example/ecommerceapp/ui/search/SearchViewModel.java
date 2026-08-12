package com.example.ecommerceapp.ui.search;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.ecommerceapp.models.Product;
import com.example.ecommerceapp.repository.HomeRepository;
import java.util.List;

public class SearchViewModel extends AndroidViewModel {
    private final HomeRepository repository;

    public SearchViewModel(@NonNull Application application) {
        super(application);
        repository = new HomeRepository(application);
    }

    public LiveData<List<Product>> searchProducts(String query) {
        return repository.searchProducts(query);
    }

    public LiveData<List<com.example.ecommerceapp.models.Category>> getAllCategories() {
        return repository.getAllCategories();
    }
}
