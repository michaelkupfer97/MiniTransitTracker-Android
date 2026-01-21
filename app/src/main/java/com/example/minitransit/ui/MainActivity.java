package com.example.minitransit.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.minitransit.R;
import com.example.minitransit.api.TransportApi;
import com.example.minitransit.model.ConnectionResponse;
import com.example.minitransit.model.LocationsResponse;
import com.example.minitransit.model.StationBoardResponse;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.Collections;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_LOCATION = 1001;

    // --- Stationboard UI ---
    private EditText etStation;
    private Button btnSearchStation;

    // --- A -> B UI ---
    private EditText etFrom;
    private EditText etTo;
    private Button btnSearchRoute;
    private Button btnUseMyLocation; // ✅ NEW

    // --- Shared UI ---
    private ProgressBar progressBar;
    private TextView tvError;
    private RecyclerView recyclerView;

    // --- Adapters ---
    private StationboardAdapter stationboardAdapter;
    private ConnectionsAdapter connectionsAdapter;

    // --- API ---
    private TransportApi transportApi;

    // --- GPS ---
    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1) Bind Views
        etStation = findViewById(R.id.etStation);
        btnSearchStation = findViewById(R.id.btnSearchStation);

        etFrom = findViewById(R.id.etFrom);
        etTo = findViewById(R.id.etTo);
        btnSearchRoute = findViewById(R.id.btnSearchRoute);

        // ✅ NEW: button in XML
        btnUseMyLocation = findViewById(R.id.btnUseMyLocation);

        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);
        recyclerView = findViewById(R.id.recyclerView);

        // 2) RecyclerView setup
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        stationboardAdapter = new StationboardAdapter();
        connectionsAdapter = new ConnectionsAdapter();

        // Default adapter
        recyclerView.setAdapter(stationboardAdapter);

        // 3) Retrofit setup
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://transport.opendata.ch/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        transportApi = retrofit.create(TransportApi.class);

        // 4) GPS setup
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // 5) Click listeners
        btnSearchStation.setOnClickListener(v -> searchStationboard());
        btnSearchRoute.setOnClickListener(v -> searchRoute());
        btnUseMyLocation.setOnClickListener(v -> fillFromWithMyLocation()); // ✅ NEW
    }

    // ---------- UI helpers ----------
    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        tvError.setVisibility(View.GONE);
    }

    private void hideLoading() {
        progressBar.setVisibility(View.GONE);
    }

    private void showError(String message) {
        hideLoading();
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private void clearError() {
        tvError.setVisibility(View.GONE);
    }

    // ---------- Stationboard ----------
    private void searchStationboard() {
        String station = etStation.getText().toString().trim();

        if (TextUtils.isEmpty(station)) {
            showError("Please enter a station name (e.g. Zurich)");
            return;
        }

        clearError();
        showLoading();

        // Switch adapter to stationboard
        recyclerView.setAdapter(stationboardAdapter);
        stationboardAdapter.setItems(Collections.emptyList());

        Call<StationBoardResponse> call = transportApi.getStationBoard(station, 10);
        call.enqueue(new Callback<StationBoardResponse>() {
            @Override
            public void onResponse(Call<StationBoardResponse> call, Response<StationBoardResponse> response) {
                hideLoading();

                if (!response.isSuccessful() || response.body() == null) {
                    showError("Failed to load stationboard (" + response.code() + ")");
                    return;
                }

                if (response.body().getStationboard() == null || response.body().getStationboard().isEmpty()) {
                    showError("No departures found for this station");
                    stationboardAdapter.setItems(Collections.emptyList());
                    return;
                }

                stationboardAdapter.setItems(response.body().getStationboard());
            }

            @Override
            public void onFailure(Call<StationBoardResponse> call, Throwable t) {
                showError("Network error: " + t.getMessage());
            }
        });
    }

    // ---------- A -> B Connections ----------
    private void searchRoute() {
        String from = etFrom.getText().toString().trim();
        String to = etTo.getText().toString().trim();

        if (TextUtils.isEmpty(from) || TextUtils.isEmpty(to)) {
            showError("Please enter both From and To (e.g. Lausanne → Genève)");
            return;
        }

        clearError();
        showLoading();

        // Switch adapter to connections
        recyclerView.setAdapter(connectionsAdapter);
        connectionsAdapter.setItems(Collections.emptyList());

        Call<ConnectionResponse> call = transportApi.getConnections(from, to, 6);
        call.enqueue(new Callback<ConnectionResponse>() {
            @Override
            public void onResponse(Call<ConnectionResponse> call, Response<ConnectionResponse> response) {
                hideLoading();

                if (!response.isSuccessful() || response.body() == null) {
                    showError("Failed to load connections (" + response.code() + ")");
                    return;
                }

                if (response.body().getConnections() == null || response.body().getConnections().isEmpty()) {
                    showError("No routes found (try different station names)");
                    connectionsAdapter.setItems(Collections.emptyList());
                    return;
                }

                connectionsAdapter.setItems(response.body().getConnections());
            }

            @Override
            public void onFailure(Call<ConnectionResponse> call, Throwable t) {
                showError("Network error: " + t.getMessage());
            }
        });
    }

    // ---------- GPS: fill "From" with nearest station ----------
    private void fillFromWithMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQ_LOCATION
            );
            return;
        }

        clearError();
        showLoading();

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location == null) {
                        showError("Couldn't get location. (Emulator: set a location in Extended Controls)");
                        return;
                    }
                    fetchNearestStationAndFillFrom(location);
                })
                .addOnFailureListener(e -> showError("Location error: " + e.getMessage()));
    }

    private void fetchNearestStationAndFillFrom(Location location) {
        double lat = location.getLatitude();
        double lon = location.getLongitude();

        // type=station, limit=1 => take the closest
        transportApi.getNearbyStations(lat, lon, "station", 1)
                .enqueue(new Callback<LocationsResponse>() {
                    @Override
                    public void onResponse(Call<LocationsResponse> call, Response<LocationsResponse> response) {
                        hideLoading();

                        if (!response.isSuccessful() || response.body() == null
                                || response.body().getStations() == null
                                || response.body().getStations().isEmpty()) {
                            showError("No nearby station found.");
                            return;
                        }

                        String stationName = response.body().getStations().get(0).getName();
                        etFrom.setText(stationName);
                    }

                    @Override
                    public void onFailure(Call<LocationsResponse> call, Throwable t) {
                        showError("Network error: " + t.getMessage());
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQ_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fillFromWithMyLocation();
            } else {
                showError("Location permission denied.");
            }
        }
    }
}
