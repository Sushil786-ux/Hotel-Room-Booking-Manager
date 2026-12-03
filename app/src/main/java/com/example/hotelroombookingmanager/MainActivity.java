package com.example.hotelroombookingmanager;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    EditText guestName, phone, roomNumber;
    EditText checkIn, checkOut, amount;

    Button addBookingBtn;

    TextView bookingList, bookingCount;

    DatabaseHelper databaseHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        guestName = findViewById(R.id.guestName);
        phone = findViewById(R.id.phone);
        roomNumber = findViewById(R.id.roomNumber);

        checkIn = findViewById(R.id.checkIn);
        checkOut = findViewById(R.id.checkOut);
        amount = findViewById(R.id.amount);

        addBookingBtn = findViewById(R.id.addBookingBtn);

        bookingList = findViewById(R.id.bookingList);
        bookingCount = findViewById(R.id.bookingCount);

        databaseHelper = new DatabaseHelper(this);

        addBookingBtn.setOnClickListener(v -> addBooking());

        loadBookings();
    }

    private void addBooking() {
        String guest = guestName.getText().toString().trim();
        String mobile = phone.getText().toString().trim();
        String room = roomNumber.getText().toString().trim();

        String inDate = checkIn.getText().toString().trim();
        String outDate = checkOut.getText().toString().trim();

        String amountText = amount.getText().toString().trim();

        if (guest.isEmpty() || mobile.isEmpty() || room.isEmpty()
                || inDate.isEmpty() || outDate.isEmpty()
                || amountText.isEmpty()) {

            Toast.makeText(this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        double bookingAmount;

        try {
            bookingAmount = Double.parseDouble(amountText);

            if (bookingAmount <= 0 || Double.isNaN(bookingAmount)
                    || Double.isInfinite(bookingAmount)) {
                Toast.makeText(this, "Enter a valid amount",
                        Toast.LENGTH_SHORT).show();
                return;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid booking amount",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidDate(inDate) || !isValidDate(outDate)) {

            Toast.makeText(this,
                    "Enter dates in YYYY-MM-DD format",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        if (inDate.compareTo(outDate) >= 0) {

            Toast.makeText(this,
                    "Check-out must be after check-in",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        boolean result = databaseHelper.addBooking(
                guest,
                mobile,
                room,
                inDate,
                outDate,
                bookingAmount
        );

        if (result) {

            Toast.makeText(this,
                    "Booking Added Successfully!",
                    Toast.LENGTH_SHORT).show();

            clearFields();
            loadBookings();

        } else {

            Toast.makeText(this,
                    "Room is already booked for these dates!",
                    Toast.LENGTH_LONG).show();
        }
    }

    private boolean isValidDate(String dateString) {

        SimpleDateFormat format =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        format.setLenient(false);

        try {
            Date date = format.parse(dateString);

            return date != null &&
                    format.format(date).equals(dateString);

        } catch (Exception e) {
            return false;
        }

    }

    private void loadBookings() {
        Cursor cursor = databaseHelper.getAllBookings();

        StringBuilder builder = new StringBuilder();

        int count = cursor.getCount();

        if (count == 0) {

            builder.append("No bookings available.");

        } else {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);

                String guest = cursor.getString(1);
                String mobile = cursor.getString(2);
                String room = cursor.getString(3);

                String inDate = cursor.getString(4);
                String outDate = cursor.getString(5);

                double bookingAmount = cursor.getDouble(6);

                String status = cursor.getString(7);

                builder.append("Booking ID: ").append(id).append("\n");
                builder.append("Guest: ").append(guest).append("\n");
                builder.append("Phone: ").append(mobile).append("\n");
                builder.append("Room: ").append(room).append("\n");
                builder.append("Check-in: ").append(inDate).append("\n");
                builder.append("Check-out: ").append(outDate).append("\n");
                builder.append("Amount: ₹").append(bookingAmount).append("\n");
                builder.append("Status: ").append(status).append("\n");

                builder.append("------------------------------\n\n");
            }
        }

        cursor.close();

        bookingList.setText(builder.toString());

        bookingCount.setText("Total Bookings: " + count);

    }
    private void clearFields() {

        guestName.setText("");
        phone.setText("");
        roomNumber.setText("");

        checkIn.setText("");
        checkOut.setText("");
        amount.setText("");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}