package com.example.reservationapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ScreenInsets.apply(this);

        connectDevice(R.id.card_computer, R.id.image_computer, "computer");
        connectDevice(R.id.card_phone, R.id.image_phone, "phone");
        connectDevice(R.id.card_printer, R.id.image_printer, "printer");
    }

    private void connectDevice(int cardId, int imageId, String device) {
        View.OnClickListener listener = view -> {
            Intent intent = new Intent(MainActivity.this, RezervacijaActivity.class);
            intent.putExtra(RezervacijaActivity.EXTRA_DEVICE, device);
            startActivity(intent);
        };
        findViewById(cardId).setOnClickListener(listener);
        findViewById(imageId).setOnClickListener(listener);
    }
}
