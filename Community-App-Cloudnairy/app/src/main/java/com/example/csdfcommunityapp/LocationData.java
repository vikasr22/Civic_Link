package com.example.csdfcommunityapp;

public class LocationData {
    public String latitude, longitude, altitude, accuracy, address,status;

    public LocationData(String latitude, String longitude, String altitude, String accuracy, String address,String status) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitude = altitude;
        this.accuracy = accuracy;
        this.address = address;
        this.status=status;

    }

}
