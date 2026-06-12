package com.example.myapplication;

import java.io.Serializable;

public class Visit implements Serializable {
    public String id;
    public String title;
    public String description;
    public String date;
    public String category;
    public double latitude;
    public double longitude;
    public double temperature;
    public String weatherCondition;
    public boolean favorite;

    public Visit() {
        // Required for Firebase
    }

    public Visit(String id, String title, String description, String date, String category, 
                 double latitude, double longitude, double temperature, String weatherCondition, boolean favorite) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.category = category;
        this.latitude = latitude;
        this.longitude = longitude;
        this.temperature = temperature;
        this.weatherCondition = weatherCondition;
        this.favorite = favorite;
    }
}
