package com.example.travelapp.model;

public class Trip {

    private long id;
    private String title = "";
    private String description = "";
    private String startDate = "";
    private String endDate = "";
    private double latitude = 0;
    private double longitude = 0;

    public Trip() {
    }

    public Trip(String title, String description, String startDate, String endDate) {
        this.title = title;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /** Есть ли у поездки координаты (0, 0 — «место не указано»). */
    public boolean hasLocation() {
        return latitude != 0.0 || longitude != 0.0;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}