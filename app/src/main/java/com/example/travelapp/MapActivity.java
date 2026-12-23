package com.example.travelapp;

import org.osmdroid.config.IConfigurationProvider;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.travelapp.data.DbHelper;
import com.example.travelapp.model.Trip;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;

import java.io.File;
import java.util.List;

public class MapActivity extends AppCompatActivity {

    public static final String EXTRA_PICK = "extra_pick";
    public static final String EXTRA_LAT = "extra_lat";
    public static final String EXTRA_LNG = "extra_lng";

    private boolean pickMode;
    private DbHelper db;
    private MapView mapView;
    private TextView tvHint;
    private Button btnUsePlace;
    private MapEventsOverlay eventsOverlay;
    private boolean hasPoint = false;
    private double selectedLat;
    private double selectedLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureMapCache();
        setContentView(R.layout.activity_map);

        pickMode = getIntent().getBooleanExtra(EXTRA_PICK, false);
        db = DbHelper.getInstance(this);

        mapView = findViewById(R.id.mapView);
        tvHint = findViewById(R.id.tvHint);
        btnUsePlace = findViewById(R.id.btnUsePlace);

        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(pickMode ? 10.0 : 9.0);
        mapView.getController().setCenter(new GeoPoint(55.796127, 49.106414));

        TextView tvHeader = findViewById(R.id.tvHeader);
        tvHeader.setText(pickMode ? R.string.map_picker_title : R.string.trip_map_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        eventsOverlay = new MapEventsOverlay(this, new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                if (pickMode) {
                    setPoint(p);
                }
                return pickMode;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                if (pickMode) {
                    setPoint(p);
                }
                return pickMode;
            }
        });

        if (pickMode) {
            if (getIntent().hasExtra(EXTRA_LAT) && getIntent().hasExtra(EXTRA_LNG)) {
                selectedLat = getIntent().getDoubleExtra(EXTRA_LAT, 0);
                selectedLng = getIntent().getDoubleExtra(EXTRA_LNG, 0);
                hasPoint = true;
                mapView.getController().setCenter(new GeoPoint(selectedLat, selectedLng));
            }
            btnUsePlace.setVisibility(View.VISIBLE);
            btnUsePlace.setOnClickListener(v -> {
                if (!hasPoint) {
                    Toast.makeText(this, R.string.pick_point_required, Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent result = new Intent();
                result.putExtra(EXTRA_LAT, selectedLat);
                result.putExtra(EXTRA_LNG, selectedLng);
                setResult(RESULT_OK, result);
                finish();
            });
        } else {
            btnUsePlace.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
        loadMarkers();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    private void loadMarkers() {
        mapView.getOverlays().clear();

        if (pickMode) {
            if (hasPoint) {
                addPickMarker(selectedLat, selectedLng);
                tvHint.setText(getString(R.string.map_picker_selected, selectedLat, selectedLng));
            } else {
                tvHint.setText(R.string.map_picker_hint);
            }
            mapView.getOverlays().add(eventsOverlay);
        } else {
            tvHint.setText(R.string.trip_map_hint);
            mapView.getOverlays().add(eventsOverlay);

            List<Trip> trips = db.getAllTrips();
            for (Trip trip : trips) {
                if (!trip.hasLocation()) {
                    continue;
                }
                Marker marker = new Marker(mapView);
                marker.setPosition(new GeoPoint(trip.getLatitude(), trip.getLongitude()));
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                marker.setTitle(trip.getTitle());
                marker.setRelatedObject(trip);
                marker.setOnMarkerClickListener((m, mv) -> {
                    Trip clicked = (Trip) m.getRelatedObject();
                    if (clicked != null) {
                        Intent intent = new Intent(this, TripDetailActivity.class);
                        intent.putExtra(TripDetailActivity.EXTRA_TRIP_ID, clicked.getId());
                        startActivity(intent);
                    }
                    return true;
                });
                mapView.getOverlays().add(marker);
            }
        }
        mapView.invalidate();
    }

    private void setPoint(GeoPoint p) {
        selectedLat = p.getLatitude();
        selectedLng = p.getLongitude();
        hasPoint = true;
        loadMarkers();
    }

    private void addPickMarker(double lat, double lng) {
        Marker marker = new Marker(mapView);
        marker.setPosition(new GeoPoint(lat, lng));
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        mapView.getOverlays().add(marker);
    }

    private void configureMapCache() {
        IConfigurationProvider cfg = Configuration.getInstance();
        cfg.setUserAgentValue(getPackageName());
        File base = new File(getFilesDir(), "osmdroid");
        File tiles = new File(base, "tiles");
        base.mkdirs();
        tiles.mkdirs();
        cfg.setOsmdroidBasePath(base);
        cfg.setOsmdroidTileCache(tiles);
    }
}