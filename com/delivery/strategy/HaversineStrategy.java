package com.delivery.strategy;
import com.delivery.model.Coordinate;

public class HaversineStrategy implements DistanceStrategy {
    private static final double EARTH_RADIUS = 6371000;

    @Override
    public double calculateDistanceMeters(Coordinate c1, Coordinate c2) {
        double dLat = Math.toRadians(c2.lat() - c1.lat());
        double dLon = Math.toRadians(c2.lon() - c1.lon());
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(c1.lat())) * Math.cos(Math.toRadians(c2.lat())) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * EARTH_RADIUS * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}