package com.delivery.service;

import com.delivery.model.Location;
import com.delivery.model.Coordinate;
import com.delivery.model.Order;
import com.delivery.model.LocationType;

import com.delivery.strategy.DistanceStrategy;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

public class BatchRouteOptimizer implements RouteOptimizer {
    private final DistanceStrategy distanceStrategy;
    private static final double AVG_SPEED_MPS = 20.0 / 3.6;

    public BatchRouteOptimizer(DistanceStrategy strategy) {
        this.distanceStrategy = strategy;
    }

    @Override
    public List<Location> findOptimalRoute(Coordinate start, List<Order> orders) {
        List<Location> stops = new ArrayList<>();
        Map<String, Integer> prepTimes = new HashMap<>();
        
        for (Order o : orders) {
            stops.add(o.pickup());
            stops.add(o.drop());
            prepTimes.put(o.pickup().id(), o.prepTimeMinutes());
        }

        List<List<Location>> validPaths = new ArrayList<>();
        generatePermutations(new ArrayList<>(), stops, orders, validPaths);

        List<Location> bestPath = null;
        double minTime = Double.MAX_VALUE;

        for (List<Location> path : validPaths) {
            double time = calculateTime(start, path, prepTimes);
            if (time < minTime) {
                minTime = time;
                bestPath = path;
            }
        }
        return bestPath;
    }

    private void generatePermutations(List<Location> current, List<Location> remaining, 
        List<Order> orders, List<List<Location>> results) {
        if (remaining.isEmpty()) {
            results.add(new ArrayList<>(current));
            return;
        }
        for (int i = 0; i < remaining.size(); i++) {
            Location next = remaining.get(i);
            if (isValidMove(current, next)) {
                current.add(next);
                List<Location> nextRemaining = new ArrayList<>(remaining);
                nextRemaining.remove(i);
                generatePermutations(current, nextRemaining, orders, results);
                current.remove(current.size() - 1);
            }
        }
    }

    private boolean isValidMove(List<Location> path, Location next) {
        if (next.type() == LocationType.DROP) {
            String pickupId = next.id().replace("C", "R");
            return path.stream().anyMatch(l -> l.id().equals(pickupId));
        }
        return true;
    }

    private double calculateTime(Coordinate start, List<Location> path, Map<String, Integer> preps) {
        double totalSeconds = 0;
        Coordinate currentPos = start;
        for (Location loc : path) {
            totalSeconds += distanceStrategy.calculateDistanceMeters(currentPos, loc.coordinate()) / AVG_SPEED_MPS;
            if (loc.type() == LocationType.PICKUP) {
                totalSeconds = Math.max(totalSeconds, preps.get(loc.id()) * 60.0);
            }
            currentPos = loc.coordinate();
        }
        return totalSeconds;
    }
}