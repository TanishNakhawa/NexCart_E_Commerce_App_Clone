package com.example.ecommerceapp.ui.categories;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.ecommerceapp.models.Category;
import com.example.ecommerceapp.repository.HomeRepository;
import java.util.List;

public class CategoriesViewModel extends AndroidViewModel {
    private final HomeRepository repository;
    private final LiveData<List<Category>> allCategories;

    public CategoriesViewModel(@NonNull Application application) {
        super(application);
        repository = new HomeRepository(application);
        allCategories = repository.getAllCategories();
    }

    public LiveData<List<Category>> getAllCategories() {
        return allCategories;
    }
}
