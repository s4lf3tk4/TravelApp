package com.example.travelapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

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

        TextView tvHeader = findViewById(R.id.tvHeader);
        Button btnSave = findViewById(R.id.btnSave);

        if (editingTrip != null) {
            tvHeader.setText(R.string.edit_trip_title);
            btnSave.setText(R.string.save_changes);
            etTitle.setText(editingTrip.getTitle());
            etDescription.setText(editingTrip.getDescription());
            etStartDate.setText(editingTrip.getStartDate());
            etEndDate.setText(editingTrip.getEndDate());
        } else {
            tvHeader.setText(R.string.new_trip_title);
            btnSave.setText(R.string.save_trip);
        }

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveTrip(db));
    }

    private void saveTrip(DbHelper db) {
        String title = textOf(etTitle);
        if (title.isEmpty()) {
            etTitle.setError(getString(R.string.error_title_required));
            etTitle.requestFocus();
            return;
        }

        if (editingTrip == null) {
            db.addTrip(new Trip(title, textOf(etDescription),
                    textOf(etStartDate), textOf(etEndDate)));
            Toast.makeText(this, R.string.trip_added, Toast.LENGTH_SHORT).show();
        } else {
            editingTrip.setTitle(title);
            editingTrip.setDescription(textOf(etDescription));
            editingTrip.setStartDate(textOf(etStartDate));
            editingTrip.setEndDate(textOf(etEndDate));
            db.updateTrip(editingTrip);
            Toast.makeText(this, R.string.changes_saved, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private String textOf(EditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}