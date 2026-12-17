package com.example.travelapp.model;

public class Photo {

    private long id;
    private long tripId;
    private byte[] imageData;

    public Photo() {
    }

    public Photo(long tripId, byte[] imageData) {
        this.tripId = tripId;
        this.imageData = imageData;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getTripId() { return tripId; }
    public void setTripId(long tripId) { this.tripId = tripId; }

    public byte[] getImageData() { return imageData; }
    public void setImageData(byte[] imageData) { this.imageData = imageData; }
}