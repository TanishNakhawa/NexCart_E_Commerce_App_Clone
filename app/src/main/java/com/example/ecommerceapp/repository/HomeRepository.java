package com.example.ecommerceapp.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.ecommerceapp.db.AppDatabase;
import com.example.ecommerceapp.db.BannerDao;
import com.example.ecommerceapp.db.CategoryDao;
import com.example.ecommerceapp.db.ProductDao;
import com.example.ecommerceapp.models.Banner;
import com.example.ecommerceapp.models.Category;
import com.example.ecommerceapp.models.Product;
import java.util.List;

public class HomeRepository {
    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final BannerDao bannerDao;

    public HomeRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        productDao = db.productDao();
        categoryDao = db.categoryDao();
        bannerDao = db.bannerDao();
    }

    public LiveData<List<Banner>> getAllBanners() {
        return bannerDao.getAllBanners();
    }

    public LiveData<List<Category>> getAllCategories() {
        androidx.lifecycle.MutableLiveData<List<Category>> categoriesLiveData = new androidx.lifecycle.MutableLiveData<>();
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("products")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    java.util.Set<String> uniqueCategoryNames = new java.util.HashSet<>();
                    List<Category> categoryList = new java.util.ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        String categoryName = doc.getString("category");
                        String imageUrl = doc.getString("image_url_1");
                        if (categoryName != null && !uniqueCategoryNames.contains(categoryName)) {
                            uniqueCategoryNames.add(categoryName);
                            Category category = new Category(categoryName, imageUrl != null ? imageUrl : "");
                            category.setId(categoryName.hashCode());
                            categoryList.add(category);
                        }
                    }
                    // Custom sort order
                    List<String> sortOrder = java.util.Arrays.asList("Electronics", "Home & Office", "Fashion", "Mobile");
                    categoryList.sort((c1, c2) -> {
                        int index1 = sortOrder.indexOf(c1.getName());
                        int index2 = sortOrder.indexOf(c2.getName());
                        // If not in sort order list, put it at the end
                        if (index1 == -1) index1 = Integer.MAX_VALUE;
                        if (index2 == -1) index2 = Integer.MAX_VALUE;
                        return Integer.compare(index1, index2);
                    });
                    
                    categoriesLiveData.setValue(categoryList);
                });
        return categoriesLiveData;
    }

    public LiveData<List<Product>> getDealsOfDay() {
        androidx.lifecycle.MutableLiveData<List<Product>> dealsLiveData = new androidx.lifecycle.MutableLiveData<>();
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("products")
                .whereEqualTo("category", "Mobiles")
                .whereEqualTo("discount_percent", 5.0)
                .limit(10)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Product> products = new java.util.ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        String name = doc.getString("product_name");
                        String description = doc.getString("description");
                        Double price = doc.getDouble("price_in_rupees");
                        Double discount = doc.getDouble("discount_percent");
                        Double rating = doc.getDouble("rating");
                        String image = doc.getString("image_url_1");
                        
                        Product p = new Product(
                            name != null ? name : "",
                            description != null ? description : "",
                            price != null ? price : 0.0,
                            discount != null ? discount : 0.0,
                            rating != null ? rating : 4.5,
                            image != null ? image : "",
                            0, // Dummy categoryId for now
                            false,
                            true
                        );
                        // Store the string ID in a way that doesn't crash, but Product id is int. We'll leave id as 0 for now
                        // or generate a hashcode
                        p.setId(doc.getId().hashCode());
                        p.setFirestoreId(doc.getId());
                        products.add(p);
                    }
                    dealsLiveData.setValue(products);
                });
        return dealsLiveData;
    }

    public LiveData<List<Product>> getRecommendedProducts() {
        return productDao.getRecommended();
    }

    public LiveData<Product> getProductById(int productId) {
        return productDao.getProductById(productId);
    }

    public LiveData<List<Product>> getProductsByCategory(int categoryId) {
        return productDao.getProductsByCategory(categoryId);
    }
    
    public LiveData<List<Product>> getProductsByCategoryName(String categoryName) {
        androidx.lifecycle.MutableLiveData<List<Product>> productsLiveData = new androidx.lifecycle.MutableLiveData<>();
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("products")
                .whereEqualTo("category", categoryName)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Product> products = new java.util.ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        String name = doc.getString("product_name");
                        String description = doc.getString("description");
                        Double price = doc.getDouble("price_in_rupees");
                        Double discount = doc.getDouble("discount_percent");
                        Double rating = doc.getDouble("rating");
                        String image = doc.getString("image_url_1");
                        
                        Product p = new Product(
                            name != null ? name : "",
                            description != null ? description : "",
                            price != null ? price : 0.0,
                            discount != null ? discount : 0.0,
                            rating != null ? rating : 4.5,
                            image != null ? image : "",
                            0, // Dummy categoryId
                            false,
                            false
                        );
                        p.setId(doc.getId().hashCode());
                        p.setFirestoreId(doc.getId());
                        products.add(p);
                    }
                    productsLiveData.setValue(products);
                });
        return productsLiveData;
    }
    
    public LiveData<List<Product>> searchProducts(String query) {
        androidx.lifecycle.MutableLiveData<List<Product>> productsLiveData = new androidx.lifecycle.MutableLiveData<>();
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("products")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Product> products = new java.util.ArrayList<>();
                    String lowerQuery = query != null ? query.toLowerCase() : "";
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        String name = doc.getString("product_name");
                        if (name != null && name.toLowerCase().contains(lowerQuery)) {
                            String description = doc.getString("description");
                            Double price = doc.getDouble("price_in_rupees");
                            Double discount = doc.getDouble("discount_percent");
                            Double rating = doc.getDouble("rating");
                            String image = doc.getString("image_url_1");
                            
                            Product p = new Product(
                                name,
                                description != null ? description : "",
                                price != null ? price : 0.0,
                                discount != null ? discount : 0.0,
                                rating != null ? rating : 4.5,
                                image != null ? image : "",
                                0, // Dummy categoryId
                                false,
                                false
                            );
                            p.setId(doc.getId().hashCode());
                            p.setFirestoreId(doc.getId());
                            products.add(p);
                        }
                    }
                    productsLiveData.setValue(products);
                });
        return productsLiveData;
    }
    
    public void insertProduct(Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            productDao.insert(product);
        });
    }

    public LiveData<List<Product>> getYourProducts() {
        androidx.lifecycle.MutableLiveData<List<Product>> productsLiveData = new androidx.lifecycle.MutableLiveData<>();
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("products")
                .whereEqualTo("is_your_product", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Product> products = new java.util.ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        String name = doc.getString("product_name");
                        String description = doc.getString("description");
                        Double price = doc.getDouble("price_in_rupees");
                        Double discount = doc.getDouble("discount_percent");
                        Double rating = doc.getDouble("rating");
                        String image = doc.getString("image_url_1");
                        
                        Product p = new Product(
                            name != null ? name : "",
                            description != null ? description : "",
                            price != null ? price : 0.0,
                            discount != null ? discount : 0.0,
                            rating != null ? rating : 4.5,
                            image != null ? image : "",
                            0, // Dummy categoryId
                            false,
                            true
                        );
                        p.setId(doc.getId().hashCode());
                        p.setFirestoreId(doc.getId());
                        products.add(p);
                    }
                    productsLiveData.setValue(products);
                });
        return productsLiveData;
    }

    public LiveData<List<com.example.ecommerceapp.models.HomeCategorySection>> getDynamicHomeCategories() {
        androidx.lifecycle.MutableLiveData<List<com.example.ecommerceapp.models.HomeCategorySection>> sectionsLiveData = new androidx.lifecycle.MutableLiveData<>();
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("products")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    java.util.Map<String, List<Product>> categoryMap = new java.util.HashMap<>();
                    
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        String categoryName = doc.getString("category");
                        if (categoryName == null || categoryName.trim().isEmpty()) {
                            continue;
                        }
                        
                        String name = doc.getString("product_name");
                        String description = doc.getString("description");
                        Double price = doc.getDouble("price_in_rupees");
                        Double discount = doc.getDouble("discount_percent");
                        Double rating = doc.getDouble("rating");
                        String image = doc.getString("image_url_1");
                        
                        Product p = new Product(
                            name != null ? name : "",
                            description != null ? description : "",
                            price != null ? price : 0.0,
                            discount != null ? discount : 0.0,
                            rating != null ? rating : 4.5,
                            image != null ? image : "",
                            0, // Dummy categoryId
                            false,
                            false
                        );
                        p.setId(doc.getId().hashCode());
                        p.setFirestoreId(doc.getId());
                        
                        if (!categoryMap.containsKey(categoryName)) {
                            categoryMap.put(categoryName, new java.util.ArrayList<>());
                        }
                        categoryMap.get(categoryName).add(p);
                    }
                    
                    List<com.example.ecommerceapp.models.HomeCategorySection> sections = new java.util.ArrayList<>();
                    for (java.util.Map.Entry<String, List<Product>> entry : categoryMap.entrySet()) {
                        sections.add(new com.example.ecommerceapp.models.HomeCategorySection(entry.getKey(), entry.getValue()));
                    }
                    
                    // Custom sort order
                    List<String> sortOrder = java.util.Arrays.asList("Mobiles", "Fashion", "Electronics", "Home & Office");
                    sections.sort((s1, s2) -> {
                        int index1 = sortOrder.indexOf(s1.getCategoryName());
                        int index2 = sortOrder.indexOf(s2.getCategoryName());
                        if (index1 == -1) index1 = Integer.MAX_VALUE;
                        if (index2 == -1) index2 = Integer.MAX_VALUE;
                        return Integer.compare(index1, index2);
                    });
                    
                    sectionsLiveData.setValue(sections);
                });
        return sectionsLiveData;
    }
}
