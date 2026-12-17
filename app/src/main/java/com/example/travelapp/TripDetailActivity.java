package com.example.travelapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.travelapp.data.DbHelper;
import com.example.travelapp.model.Photo;
import com.example.travelapp.model.Trip;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class TripDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TRIP_ID = "extra_trip_id";

    private long tripId;
    private Trip trip;
    private DbHelper db;
    private TextView tvTitle;
    private TextView tvDates;
    private TextView tvDescription;
    private TextView tvNoPhotos;
    private LinearLayout llPhotos;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    addPhotoFromUri(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_detail);

        tripId = getIntent().getLongExtra(EXTRA_TRIP_ID, -1L);
        if (tripId == -1L) {
            finish();
            return;
        }
        db = DbHelper.getInstance(this);

        tvTitle = findViewById(R.id.tvTitle);
        tvDates = findViewById(R.id.tvDates);
        tvDescription = findViewById(R.id.tvDescription);
        tvNoPhotos = findViewById(R.id.tvNoPhotos);
        llPhotos = findViewById(R.id.llPhotos);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnSettings).setOnClickListener(v -> openSettingsDialog());
        findViewById(R.id.btnAddPhoto).setOnClickListener(v -> pickImage.launch("image/*"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTrip();
        loadPhotos();
    }

    private void loadTrip() {
        trip = db.getTrip(tripId);
        if (trip == null) {
            finish();
            return;
        }
        tvTitle.setText(trip.getTitle());
        tvDates.setText(getString(R.string.trip_dates_format,
                trip.getStartDate(), trip.getEndDate()));
        tvDescription.setText(trip.getDescription());
    }

    private void loadPhotos() {
        List<Photo> photos = db.getPhotos(tripId);
        llPhotos.removeAllViews();

        if (photos.isEmpty()) {
            tvNoPhotos.setVisibility(View.VISIBLE);
            return;
        }
        tvNoPhotos.setVisibility(View.GONE);

        for (Photo photo : photos) {
            byte[] data = photo.getImageData();
            if (data == null || data.length == 0) {
                continue;
            }
            ImageView imageView = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.topMargin = 16;
            imageView.setLayoutParams(params);
            imageView.setAdjustViewBounds(true);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imageView.setImageBitmap(decodeImage(data));
            imageView.setOnClickListener(v -> confirmDeletePhoto(photo));
            llPhotos.addView(imageView);
        }
    }

    private Bitmap decodeImage(byte[] data) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, bounds);

        int sampleSize = 1;
        while (bounds.outWidth / sampleSize > 1080 || bounds.outHeight / sampleSize > 1080) {
            sampleSize *= 2;
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize;
        return BitmapFactory.decodeByteArray(data, 0, data.length, options);
    }

    private void addPhotoFromUri(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (in == null) {
                Toast.makeText(this, R.string.photo_add_error, Toast.LENGTH_SHORT).show();
                return;
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            db.addPhoto(tripId, out.toByteArray());
            loadPhotos();
        } catch (IOException e) {
            Toast.makeText(this, R.string.photo_add_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void openSettingsDialog() {
        if (trip == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.settings_title)
                .setItems(new String[]{getString(R.string.edit), getString(R.string.delete)},
                        (dialog, which) -> {
                            if (which == 0) {
                                Intent intent = new Intent(this, TripEditActivity.class);
                                intent.putExtra(TripEditActivity.EXTRA_TRIP_ID, trip.getId());
                                startActivity(intent);
                            } else {
                                confirmDeleteTrip();
                            }
                        })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void confirmDeleteTrip() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_trip_title)
                .setMessage(R.string.delete_trip_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    db.deleteTrip(trip.getId());
                    Toast.makeText(this, R.string.trip_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void confirmDeletePhoto(Photo photo) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_photo_title)
                .setMessage(R.string.delete_photo_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    db.deletePhoto(photo.getId());
                    loadPhotos();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}