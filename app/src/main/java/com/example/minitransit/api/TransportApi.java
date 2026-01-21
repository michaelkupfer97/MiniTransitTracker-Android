package com.example.minitransit.api;

import com.example.minitransit.model.ConnectionResponse;
import com.example.minitransit.model.LocationsResponse;
import com.example.minitransit.model.StationBoardResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TransportApi {

    @GET("stationboard")
    Call<StationBoardResponse> getStationBoard(
            @Query("station") String station,
            @Query("limit") int limit
    );

    @GET("connections")
    Call<ConnectionResponse> getConnections(
            @Query("from") String from,
            @Query("to") String to,
            @Query("limit") int limit
    );

    @GET("locations")
    Call<LocationsResponse> getNearbyStations(
            @Query("x") double latitude,
            @Query("y") double longitude,
            @Query("type") String type,
            @Query("limit") int limit
    );

}
