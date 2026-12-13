package com.group3.fesnews.model;

public class Location {
    private double latitude;
    private double longitude;
    private String ggPlace;
    private Address address;

    public Location() {}

    public Location(double latitude, double longitude, String ggPlace, Address address) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.ggPlace = ggPlace;
        this.address = address;
    }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double getLongtitude() { return longitude; }
    public void setLongtitude(double longtitude) { this.longitude = longtitude; }

    public String getGgPlace() { return ggPlace; }
    public void setGgPlace(String ggPlace) { this.ggPlace = ggPlace; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
}