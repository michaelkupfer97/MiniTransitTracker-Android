package com.example.minitransit.model;

public class Station {
    private String id;
    private String name;
    private Coordinate coordinate;
    private Double distance;

    public String getId() { return id; }
    public String getName() { return name; }
    public Coordinate getCoordinate() { return coordinate; }
    public Double getDistance() { return distance; }
}
