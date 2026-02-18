package com.delivery;

import com.delivery.model.Coordinate;
import com.delivery.model.Order;
import com.delivery.model.Location;
import com.delivery.model.LocationType;

import com.delivery.service.RouteOptimizer;
import com.delivery.service.BatchRouteOptimizer;

import com.delivery.strategy.DistanceStrategy;
import com.delivery.strategy.HaversineStrategy;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        DistanceStrategy haversine = new HaversineStrategy();
        RouteOptimizer optimizer = new BatchRouteOptimizer(haversine);

        Coordinate amanPos = new Coordinate(12.9352, 77.6245);
        
        Order o1 = new Order("Order1", 
            new Location("R1", new Coordinate(12.9310, 77.6200), LocationType.PICKUP),
            new Location("C1", new Coordinate(12.9250, 77.6100), LocationType.DROP), 15);
        
        Order o2 = new Order("Order2", 
            new Location("R2", new Coordinate(12.9380, 77.6300), LocationType.PICKUP),
            new Location("C2", new Coordinate(12.9450, 77.6450), LocationType.DROP), 10);

        List<Location> result = optimizer.findOptimalRoute(amanPos, List.of(o1, o2));

        System.out.println("Optimal Delivery Sequence:");
        result.forEach(loc -> System.out.print(loc.id() + " -> "));
        System.out.println("DONE");
    }
}