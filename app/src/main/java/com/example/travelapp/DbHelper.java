package com.example.travelapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.travelapp.model.Photo;
import com.example.travelapp.model.Trip;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "travel_app.db";
    private static final int DB_VERSION = 2;

    private static DbHelper instance;

    public static synchronized DbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE trips (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "startDate TEXT, " +
                "endDate TEXT, " +
                "latitude REAL, " +
                "longitude REAL)");

        db.execSQL("CREATE TABLE photos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "tripId INTEGER NOT NULL, " +
                "imageData BLOB, " +
                "FOREIGN KEY (tripId) REFERENCES trips(id) ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE trips ADD COLUMN latitude REAL");
            db.execSQL("ALTER TABLE trips ADD COLUMN longitude REAL");
        }
    }

    // ---------- Поездки ----------

    public long addTrip(Trip trip) {
        ContentValues values = new ContentValues();
        values.put("title", trip.getTitle());
        values.put("description", trip.getDescription());
        values.put("startDate", trip.getStartDate());
        values.put("endDate", trip.getEndDate());
        values.put("latitude", trip.getLatitude());
        values.put("longitude", trip.getLongitude());
        return getWritableDatabase().insert("trips", null, values);
    }

    public void updateTrip(Trip trip) {
        ContentValues values = new ContentValues();
        values.put("title", trip.getTitle());
        values.put("description", trip.getDescription());
        values.put("startDate", trip.getStartDate());
        values.put("endDate", trip.getEndDate());
        values.put("latitude", trip.getLatitude());
        values.put("longitude", trip.getLongitude());
        getWritableDatabase().update("trips", values, "id = ?",
                new String[]{String.valueOf(trip.getId())});
    }

    public void deleteTrip(long id) {
        getWritableDatabase().delete("trips", "id = ?", new String[]{String.valueOf(id)});
    }

    public List<Trip> getAllTrips() {
        List<Trip> result = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT id, title, description, startDate, endDate, latitude, longitude " +
                        "FROM trips ORDER BY id DESC", null)) {
            while (cursor.moveToNext()) {
                Trip trip = new Trip();
                trip.setId(cursor.getLong(0));
                trip.setTitle(cursor.getString(1));
                trip.setDescription(cursor.getString(2));
                trip.setStartDate(cursor.getString(3));
                trip.setEndDate(cursor.getString(4));
                trip.setLatitude(cursor.getDouble(5));
                trip.setLongitude(cursor.getDouble(6));
                result.add(trip);
            }
        }
        return result;
    }

    public Trip getTrip(long id) {
        try (Cursor cursor = getReadableDatabase().query(
                "trips", null, "id = ?", new String[]{String.valueOf(id)},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                Trip trip = new Trip();
                trip.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
                trip.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                trip.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                trip.setStartDate(cursor.getString(cursor.getColumnIndexOrThrow("startDate")));
                trip.setEndDate(cursor.getString(cursor.getColumnIndexOrThrow("endDate")));
                trip.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")));
                trip.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow("longitude")));
                return trip;
            }
        }
        return null;
    }

    // ---------- Фото ----------

    public void addPhoto(long tripId, byte[] imageData) {
        ContentValues values = new ContentValues();
        values.put("tripId", tripId);
        values.put("imageData", imageData);
        getWritableDatabase().insert("photos", null, values);
    }

    public void deletePhoto(long photoId) {
        getWritableDatabase().delete("photos", "id = ?", new String[]{String.valueOf(photoId)});
    }

    public List<Photo> getPhotos(long tripId) {
        List<Photo> result = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
                "photos", null, "tripId = ?", new String[]{String.valueOf(tripId)},
                null, null, "id ASC")) {
            while (cursor.moveToNext()) {
                Photo photo = new Photo();
                photo.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
                photo.setTripId(cursor.getLong(cursor.getColumnIndexOrThrow("tripId")));
                photo.setImageData(cursor.getBlob(cursor.getColumnIndexOrThrow("imageData")));
                result.add(photo);
            }
        }
        return result;
    }

    // ---------- Демо-данные ----------

    public void seedIfEmpty() {
        SQLiteDatabase db = getWritableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM trips", null)) {
            if (cursor.moveToFirst() && cursor.getInt(0) > 0) {
                return;
            }
        }
        addTrip(new Trip("Поездка в Казань",
                "Кремль, набережная и прогулки по Старо-Татарской слободе.",
                "12.05.2025", "16.05.2025"));
        addTrip(new Trip("Сочи — море и горы",
                "Пляжи, Красная Поляна, Роза Хутор и вечерние прогулки.",
                "01.07.2025", "10.07.2025"));
    }
}