package com.delivery.model;

public record Order(String id, Location pickup, Location drop, int prepTimeMinutes) {}