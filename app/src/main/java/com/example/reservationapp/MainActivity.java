package com.example.reservationapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        LinearLayout computer = findViewById(R.id.computer);
        LinearLayout phone = findViewById(R.id.phone);
        LinearLayout printer = findViewById(R.id.printer);

        computer.setOnClickListener(v -> openReservation("Computer"));
        phone.setOnClickListener(v -> openReservation("Phone"));
        printer.setOnClickListener(v -> openReservation("Printer"));
    }

    public void openReservation(String device) {
        Intent intent = new Intent(this, ReservationActivity.class);
        intent.putExtra("device", device);
        startActivity(intent);
    }
}