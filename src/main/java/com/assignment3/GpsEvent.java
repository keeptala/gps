package com.assignment3;

public class GpsEvent {
    private final int trackerId;
    private final double latitude;
    private final double longitude;
    private final double distance;

    public GpsEvent(int trackerId, double latitude, double longitude, double distance) {
        this.trackerId = trackerId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distance = distance;
    }

    public int getTrackerId() { return trackerId; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public double getDistance() { return distance; }
}
