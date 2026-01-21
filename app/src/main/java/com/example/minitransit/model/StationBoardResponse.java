package com.example.minitransit.model;

import java.util.List;

public class StationBoardResponse {
    private Station station;
    private List<StationBoardEntry> stationboard;

    public Station getStation() {
        return station;
    }

    public List<StationBoardEntry> getStationboard() {
        return stationboard;
    }
}
