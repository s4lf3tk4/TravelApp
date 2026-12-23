package com.example.travelapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.travelapp.data.DbHelper;
import com.example.travelapp.model.Trip;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final List<Trip> trips = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private DbHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = DbHelper.getInstance(this);
        db.seedIfEmpty();

        ListView listView = findViewById(R.id.listTrips);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        listView.setAdapter(adapter);
        listView.setEmptyView(findViewById(R.id.tvEmpty));

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Trip trip = trips.get(position);
            Intent intent = new Intent(this, TripDetailActivity.class);
            intent.putExtra(TripDetailActivity.EXTRA_TRIP_ID, trip.getId());
            startActivity(intent);
        });

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, TripEditActivity.class)));

        Button btnMap = findViewById(R.id.btnMap);
        btnMap.setOnClickListener(v ->
                startActivity(new Intent(this, MapActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        trips.clear();
        trips.addAll(db.getAllTrips());
        adapter.clear();
        for (Trip trip : trips) {
            adapter.add(trip.getTitle() + "\n" + getString(R.string.trip_dates_format,
                    trip.getStartDate(), trip.getEndDate()));
        }
    }
}