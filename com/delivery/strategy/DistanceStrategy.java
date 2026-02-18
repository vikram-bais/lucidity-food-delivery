package com.delivery.strategy;
import com.delivery.model.Coordinate;

public interface DistanceStrategy {
    double calculateDistanceMeters(Coordinate c1, Coordinate c2);
}