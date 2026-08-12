package com.example.ecommerceapp.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.ecommerceapp.models.Address;
import com.example.ecommerceapp.models.Banner;
import com.example.ecommerceapp.models.CartItem;
import com.example.ecommerceapp.models.Category;
import com.example.ecommerceapp.models.Order;
import com.example.ecommerceapp.models.Product;
import com.example.ecommerceapp.models.User;
import com.example.ecommerceapp.models.WishlistItem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import androidx.room.migration.Migration;

@Database(entities = {
        Product.class, Category.class, Banner.class,
        User.class, CartItem.class, WishlistItem.class,
        Address.class, Order.class
}, version = 6, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ProductDao productDao();
    public abstract CategoryDao categoryDao();
    public abstract BannerDao bannerDao();
    public abstract CartDao cartDao();
    public abstract OrderDao orderDao();
    public abstract AddressDao addressDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE orders ADD COLUMN itemsJson TEXT");
            database.execSQL("ALTER TABLE orders ADD COLUMN subtotal REAL NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE orders ADD COLUMN deliveryFee REAL NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE orders ADD COLUMN discount REAL NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE orders ADD COLUMN deliveryAddress TEXT");
        }
    };

    static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE addresses ADD COLUMN latitude REAL NOT NULL DEFAULT 0.0");
            database.execSQL("ALTER TABLE addresses ADD COLUMN longitude REAL NOT NULL DEFAULT 0.0");
            database.execSQL("ALTER TABLE orders ADD COLUMN deliveryLatitude REAL NOT NULL DEFAULT 0.0");
            database.execSQL("ALTER TABLE orders ADD COLUMN deliveryLongitude REAL NOT NULL DEFAULT 0.0");
        }
    };

    static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE cart_items ADD COLUMN originalPrice REAL NOT NULL DEFAULT 0.0");
            database.execSQL("ALTER TABLE cart_items ADD COLUMN discountPercentage REAL NOT NULL DEFAULT 0.0");
        }
    };

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "ecommerce_database")
                            .addCallback(sRoomDatabaseCallback)
                            .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                ProductDao productDao = INSTANCE.productDao();
                CategoryDao categoryDao = INSTANCE.categoryDao();
                BannerDao bannerDao = INSTANCE.bannerDao();

                // Mock Categories
                List<Category> categories = new ArrayList<>();
                categories.add(new Category("Mobiles", "https://m.media-amazon.com/images/I/41KsgcwWq+L._AC_SY200_.jpg"));
                categories.add(new Category("Fashion", "https://m.media-amazon.com/images/I/61PpxB6lSUL._AC_UL320_.jpg"));
                categories.add(new Category("Electronics", "https://m.media-amazon.com/images/I/31WjXkM2zHL._AC_SY200_.jpg"));
                categories.add(new Category("Home", "https://m.media-amazon.com/images/I/41-lFpxF6tL._AC_SY200_.jpg"));
                categoryDao.insertAll(categories);

                // Mock Banners
                List<Banner> banners = new ArrayList<>();
                banners.add(new Banner("https://images.pexels.com/photos/5632398/pexels-photo-5632398.jpeg", ""));
                banners.add(new Banner("https://images.pexels.com/photos/5632398/pexels-photo-5632398.jpeg", ""));
                banners.add(new Banner("https://images.pexels.com/photos/5632398/pexels-photo-5632398.jpeg", ""));
                bannerDao.insertAll(banners);

                // Mock Products
                List<Product> products = new ArrayList<>();
                products.add(new Product("Samsung Galaxy S23", "Latest flagship phone", 799.99, 10.0, 4.5, "https://m.media-amazon.com/images/I/71qGismu6ZL._SX679_.jpg", 1, true, true));
                products.add(new Product("Sony WH-1000XM5", "Noise cancelling headphones", 348.00, 5.0, 4.8, "https://m.media-amazon.com/images/I/51aXvjzcukL._SX522_.jpg", 3, true, false));
                products.add(new Product("Levi's Men's Jeans", "Classic straight fit", 59.50, 15.0, 4.2, "https://m.media-amazon.com/images/I/81IhwzJ7XKL._SX569_.jpg", 2, false, true));
                products.add(new Product("Instant Pot Duo", "7-in-1 Electric Pressure Cooker", 99.00, 20.0, 4.7, "https://m.media-amazon.com/images/I/71WtwEvY1cL._SX522_.jpg", 4, true, false));
                productDao.insertAll(products);
            });
        }
    };
}
