package com.example.reservationapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class RezervacijaActivity extends AppCompatActivity {

    public static final String EXTRA_DEVICE = "selected_device";
    private EditText fullName, email, phone, description;
    private Spinner serviceSpinner;
    private RadioGroup contactGroup;
    private TextView dateValue, timeValue;
    private String deviceName, selectedService;
    private LocalDate selectedDate;
    private LocalTime selectedTime;
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd. MM. uuuu", Locale.getDefault());
    private final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rezervacija);
        ScreenInsets.apply(this);

        String device = getIntent().getStringExtra(EXTRA_DEVICE);
        if ("phone".equals(device)) {
            deviceName = getString(R.string.phone);
        } else if ("printer".equals(device)) {
            deviceName = getString(R.string.printer);
        } else {
            deviceName = getString(R.string.computer);
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(getString(R.string.reservation_title, deviceName));
        toolbar.setNavigationOnClickListener(v -> finish());

        fullName = findViewById(R.id.full_name);
        email = findViewById(R.id.email);
        phone = findViewById(R.id.phone);
        description = findViewById(R.id.description);
        serviceSpinner = findViewById(R.id.service_spinner);
        contactGroup = findViewById(R.id.contact_group);
        dateValue = findViewById(R.id.date_value);
        timeValue = findViewById(R.id.time_value);

        setupSpinner();

        contactGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != View.NO_ID) {
                RadioButton button = findViewById(checkedId);
                Toast.makeText(this, getString(R.string.contact_toast, button.getText()), Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.date_row).setOnClickListener(v -> showDatePicker());
        findViewById(R.id.time_row).setOnClickListener(v -> showTimePicker());
        findViewById(R.id.confirm_button).setOnClickListener(v -> confirmReservation());
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.service_types, R.layout.spinner_selected);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown);
        serviceSpinner.setAdapter(adapter);
        selectedService = serviceSpinner.getSelectedItem().toString();
        serviceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedService = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void showDatePicker() {
        LocalDate today = LocalDate.now();
        LocalDate date = selectedDate;
        if (date == null || date.isBefore(today)) date = today;

        DatePickerDialog dialog = new DatePickerDialog(this, R.style.PickerDialogTheme,
                (view, year, month, day) -> {
                    selectedDate = LocalDate.of(year, month + 1, day);
                    dateValue.setText(selectedDate.format(dateFormat));
                }, date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth());
        dialog.getDatePicker().setMinDate(today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());
        dialog.show();
    }

    private void showTimePicker() {
        LocalTime time = selectedTime;
        if (time == null) time = LocalTime.of(9, 0);

        new TimePickerDialog(this, R.style.PickerDialogTheme, (view, hour, minute) -> {
            selectedTime = LocalTime.of(hour, minute);
            timeValue.setText(selectedTime.format(timeFormat));
        }, time.getHour(), time.getMinute(), true).show();
    }

    private void confirmReservation() {
        String name = fullName.getText().toString().trim();
        String emailText = email.getText().toString().trim();
        String phoneText = phone.getText().toString().trim();
        int contactId = contactGroup.getCheckedRadioButtonId();

        // Check all required text fields.
        EditText[] fields = {fullName, email, phone, description};
        for (EditText field : fields) {
            if (field.getText().toString().trim().isEmpty()) {
                field.setError(getString(R.string.error_required));
                field.requestFocus();
                return;
            }
        }

        if (selectedDate == null) {
            showToast(R.string.error_date);
        } else if (selectedDate.isBefore(LocalDate.now())) {
            showToast(R.string.error_past_date);
        } else if (selectedTime == null) {
            showToast(R.string.error_time);
        } else if (contactId == View.NO_ID) {
            showToast(R.string.error_contact);
        } else {
            RadioButton contact = findViewById(contactId);
            String contactDetails = phoneText;
            if (contactId == R.id.radio_email) contactDetails = emailText;

            String message = getString(R.string.confirmation_message, deviceName, selectedService,
                    name, dateValue.getText(), timeValue.getText(), contact.getText(), contactDetails);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.confirmation_title)
                    .setMessage(message)
                    .setPositiveButton(R.string.confirm, (dialog, which) -> showToast(R.string.success))
                    .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                    .show();
        }
    }

    private void showToast(int message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

}
