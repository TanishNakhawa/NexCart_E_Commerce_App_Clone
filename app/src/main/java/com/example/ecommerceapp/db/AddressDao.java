package com.example.ecommerceapp.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.ecommerceapp.models.Address;
import java.util.List;

@Dao
public interface AddressDao {
    @Insert
    void insert(Address address);

    @Update
    void update(Address address);

    @androidx.room.Delete
    void delete(Address address);

    @Query("SELECT * FROM addresses ORDER BY id DESC")
    LiveData<List<Address>> getAllAddresses();

    @Query("SELECT * FROM addresses WHERE isDefault = 1 LIMIT 1")
    LiveData<Address> getDefaultAddress();

    @Query("SELECT * FROM addresses WHERE id = :id LIMIT 1")
    LiveData<Address> getAddressById(int id);

    @Query("UPDATE addresses SET isDefault = 0")
    void clearDefaultAddresses();

    @Query("UPDATE addresses SET isDefault = 1 WHERE id = :id")
    void setAsDefault(int id);
}
