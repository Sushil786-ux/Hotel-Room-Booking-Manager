package com.example.hotelroombookingmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "HotelBooking.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE bookings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "guest_name TEXT, " +
                "phone TEXT, " +
                "room_number TEXT, " +
                "check_in TEXT, " +
                "check_out TEXT, " +
                "amount REAL, " +
                "status TEXT DEFAULT 'Booked')";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS bookings");
        onCreate(db);
    }

    public boolean isRoomAvailable(String room, String checkIn, String checkOut) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM bookings WHERE room_number=? " +
                        "AND status='Booked' " +
                        "AND check_in < ? AND check_out > ?",
                new String[]{room, checkOut, checkIn}
        );

        boolean available = cursor.getCount() == 0;

        cursor.close();

        return available;
    }

    public boolean addBooking(String guest, String phone, String room,
                              String checkIn, String checkOut, double amount) {

        if (!isRoomAvailable(room, checkIn, checkOut)) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("guest_name", guest);
        values.put("phone", phone);
        values.put("room_number", room);
        values.put("check_in", checkIn);
        values.put("check_out", checkOut);
        values.put("amount", amount);
        values.put("status", "Booked");

        long result = db.insert("bookings", null, values);

        return result != -1;
    }

    public Cursor getAllBookings() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bookings ORDER BY id DESC",
                null
        );
    }

    public int getBookingCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM bookings",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }
}
