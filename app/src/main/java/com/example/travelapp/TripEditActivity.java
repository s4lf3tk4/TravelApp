package com.example.travelapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.travelapp.data.DbHelper;
import com.example.travelapp.model.Trip;

public class TripEditActivity extends AppCompatActivity {

    public static final String EXTRA_TRIP_ID = "extra_trip_id";

    private Trip editingTrip;
    private EditText etTitle;
    private EditText etDescription;
    private EditText etStartDate;
    private EditText etEndDate;
    private TextView tvCoords;
    private boolean hasLocation = false;
    private double latitude;
    private double longitude;

    private final ActivityResultLauncher<Intent> pickPlace =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    latitude = result.getData().getDoubleExtra(MapActivity.EXTRA_LAT, 0);
                    longitude = result.getData().getDoubleExtra(MapActivity.EXTRA_LNG, 0);
                    hasLocation = true;
                    showCoords();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_edit);

        long tripId = getIntent().getLongExtra(EXTRA_TRIP_ID, -1L);
        DbHelper db = DbHelper.getInstance(this);

        if (tripId != -1L) {
            editingTrip = db.getTrip(tripId);
            if (editingTrip == null) {
                finish();
                return;
            }
        }

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etStartDate = findViewById(R.id.etStartDate);
        etEndDate = findViewById(R.id.etEndDate);
        tvCoords = findViewById(R.id.tvCoords);

        TextView tvHeader = findViewById(R.id.tvHeader);
        Button btnSave = findViewById(R.id.btnSave);

        if (editingTrip != null) {
            tvHeader.setText(R.string.edit_trip_title);
            btnSave.setText(R.string.save_changes);
            etTitle.setText(editingTrip.getTitle());
            etDescription.setText(editingTrip.getDescription());
            etStartDate.setText(editingTrip.getStartDate());
            etEndDate.setText(editingTrip.getEndDate());
            latitude = editingTrip.getLatitude();
            longitude = editingTrip.getLongitude();
            hasLocation = editingTrip.hasLocation();
        } else {
            tvHeader.setText(R.string.new_trip_title);
            btnSave.setText(R.string.save_trip);
        }
        showCoords();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnPickPlace).setOnClickListener(v -> {
            Intent intent = new Intent(this, MapActivity.class);
            intent.putExtra(MapActivity.EXTRA_PICK, true);
            if (hasLocation) {
                intent.putExtra(MapActivity.EXTRA_LAT, latitude);
                intent.putExtra(MapActivity.EXTRA_LNG, longitude);
            }
            pickPlace.launch(intent);
        });
        btnSave.setOnClickListener(v -> saveTrip(db));
    }

    private void showCoords() {
        if (hasLocation) {
            tvCoords.setText(getString(R.string.coords_format, latitude, longitude));
        } else {
            tvCoords.setText(R.string.coords_not_set);
        }
    }

    private void saveTrip(DbHelper db) {
        String title = textOf(etTitle);
        if (title.isEmpty()) {
            etTitle.setError(getString(R.string.error_title_required));
            etTitle.requestFocus();
            return;
        }

        if (editingTrip == null) {
            Trip trip = new Trip(title, textOf(etDescription),
                    textOf(etStartDate), textOf(etEndDate));
            trip.setLatitude(latitude);
            trip.setLongitude(longitude);
            db.addTrip(trip);
            Toast.makeText(this, R.string.trip_added, Toast.LENGTH_SHORT).show();
        } else {
            editingTrip.setTitle(title);
            editingTrip.setDescription(textOf(etDescription));
            editingTrip.setStartDate(textOf(etStartDate));
            editingTrip.setEndDate(textOf(etEndDate));
            editingTrip.setLatitude(latitude);
            editingTrip.setLongitude(longitude);
            db.updateTrip(editingTrip);
            Toast.makeText(this, R.string.changes_saved, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private String textOf(EditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}