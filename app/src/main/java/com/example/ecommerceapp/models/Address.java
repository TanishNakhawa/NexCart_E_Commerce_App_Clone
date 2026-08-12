package com.example.ecommerceapp.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "addresses")
public class Address {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String country;
    private String fullName;
    private String mobileNumber;
    private String flatHouse;
    private String areaStreet;
    private String landmark;
    private String pincode;
    private String townCity;
    private String state;
    private boolean isDefault;
    
    private double latitude;
    private double longitude;

    public Address() {
        // Default constructor required for calls to DataSnapshot.getValue(Address.class)
    }

    public Address(String country, String fullName, String mobileNumber, String flatHouse, 
                   String areaStreet, String landmark, String pincode, String townCity, 
                   String state, boolean isDefault) {
        this.country = country;
        this.fullName = fullName;
        this.mobileNumber = mobileNumber;
        this.flatHouse = flatHouse;
        this.areaStreet = areaStreet;
        this.landmark = landmark;
        this.pincode = pincode;
        this.townCity = townCity;
        this.state = state;
        this.isDefault = isDefault;
        this.latitude = 0.0;
        this.longitude = 0.0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getFlatHouse() { return flatHouse; }
    public void setFlatHouse(String flatHouse) { this.flatHouse = flatHouse; }

    public String getAreaStreet() { return areaStreet; }
    public void setAreaStreet(String areaStreet) { this.areaStreet = areaStreet; }

    public String getLandmark() { return landmark; }
    public void setLandmark(String landmark) { this.landmark = landmark; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public String getTownCity() { return townCity; }
    public void setTownCity(String townCity) { this.townCity = townCity; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }
    
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}
