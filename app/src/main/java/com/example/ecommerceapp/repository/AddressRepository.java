package com.example.ecommerceapp.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.ecommerceapp.db.AddressDao;
import com.example.ecommerceapp.db.AppDatabase;
import com.example.ecommerceapp.models.Address;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class AddressRepository {
    private final AddressDao addressDao;
    private final ExecutorService executorService;

    public AddressRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        addressDao = db.addressDao();
        executorService = AppDatabase.databaseWriteExecutor;
    }

    public LiveData<List<Address>> getAllAddresses() {
        return addressDao.getAllAddresses();
    }

    public LiveData<Address> getAddressById(int addressId) {
        return addressDao.getAddressById(addressId);
    }

    public LiveData<Address> getDefaultAddress() {
        return addressDao.getDefaultAddress();
    }

    public void insertAddress(Address address) {
        executorService.execute(() -> {
            if (address.isDefault()) {
                addressDao.clearDefaultAddresses();
            }
            addressDao.insert(address);
        });
    }

    public void setAsDefault(int id) {
        executorService.execute(() -> {
            addressDao.clearDefaultAddresses();
            addressDao.setAsDefault(id);
        });
    }

    public void updateAddress(Address address) {
        executorService.execute(() -> {
            if (address.isDefault()) {
                addressDao.clearDefaultAddresses();
            }
            addressDao.update(address);
        });
    }

    public void deleteAddress(Address address) {
        executorService.execute(() -> {
            addressDao.delete(address);
        });
    }
}
