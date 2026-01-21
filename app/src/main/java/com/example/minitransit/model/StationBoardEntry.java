package com.example.minitransit.model;

public class StationBoardEntry {
    private String name;
    private String category;
    private String number;
    private String to;
    private Stop stop;

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getNumber() {
        return number;
    }

    public String getTo() {
        return to;
    }

    public Stop getStop() {
        return stop;
    }
}
