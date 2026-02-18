package com.delivery.service;
import com.delivery.model.Coordinate;
import com.delivery.model.Location;
import com.delivery.model.Order;
import java.util.List;

public interface RouteOptimizer {
    List<Location> findOptimalRoute(Coordinate start, List<Order> orders);
}