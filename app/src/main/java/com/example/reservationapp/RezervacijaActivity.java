package com.example.reservationapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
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
    private static final String STATE_DATE = "selected_date";
    private static final String STATE_TIME = "selected_time";
    private static final String STATE_CONTACT = "selected_contact";
    private static final String STATE_SERVICE = "selected_service";

    private EditText fullName, email, phone, description;
    private Spinner serviceSpinner;
    private RadioGroup contactGroup;
    private TextView dateValue, timeValue;
    private String deviceName, selectedService;
    private int selectedContact = View.NO_ID;
    private LocalDate selectedDate;
    private LocalTime selectedTime;
    private boolean restoringState;

    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd. MM. uuuu", Locale.getDefault());
    private final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rezervacija);
        ScreenInsets.apply(this);
        restoringState = savedInstanceState != null;

        // Read the device passed from MainActivity using an explicit Intent.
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
        toolbar.setNavigationOnClickListener(view -> getOnBackPressedDispatcher().onBackPressed());

        fullName = findViewById(R.id.full_name);
        email = findViewById(R.id.email);
        phone = findViewById(R.id.phone);
        description = findViewById(R.id.description);
        serviceSpinner = findViewById(R.id.service_spinner);
        contactGroup = findViewById(R.id.contact_group);
        dateValue = findViewById(R.id.date_value);
        timeValue = findViewById(R.id.time_value);

        setupSpinner();
        setupContactGroup();

        if (savedInstanceState != null) {
            String date = savedInstanceState.getString(STATE_DATE);
            String time = savedInstanceState.getString(STATE_TIME);
            if (date != null) selectedDate = LocalDate.parse(date);
            if (time != null) selectedTime = LocalTime.parse(time);
        }
        updateAppointment();

        findViewById(R.id.date_row).setOnClickListener(view -> showDatePicker());
        findViewById(R.id.time_row).setOnClickListener(view -> showTimePicker());
        findViewById(R.id.confirm_button).setOnClickListener(view -> validateReservation());

        // Optional task: open the phone dialer, never place a real call.
        phone.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO) {
                openDialer();
                return true;
            }
            return false;
        });
    }

    private void setupSpinner() {
        String[] services = getResources().getStringArray(R.array.service_types);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_selected, services);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown);
        serviceSpinner.setAdapter(adapter);
        selectedService = services[0];

        serviceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedService = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedService = services[0];
            }
        });
    }

    private void setupContactGroup() {
        contactGroup.setOnCheckedChangeListener((group, checkedId) -> {
            selectedContact = checkedId;
            if (checkedId != View.NO_ID && !restoringState) {
                Toast.makeText(this, getString(R.string.contact_toast, getContactMethod()), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getContactMethod() {
        if (selectedContact == R.id.radio_email) return getString(R.string.contact_email);
        if (selectedContact == R.id.radio_call) return getString(R.string.contact_call);
        if (selectedContact == R.id.radio_sms) return getString(R.string.contact_sms);
        return "";
    }

    private void showDatePicker() {
        LocalDate today = LocalDate.now();
        LocalDate initial = selectedDate == null || selectedDate.isBefore(today) ? today : selectedDate;

        DatePickerDialog dialog = new DatePickerDialog(this, R.style.PickerDialogTheme,
                (view, year, month, day) -> {
                    selectedDate = LocalDate.of(year, month + 1, day);
                    updateAppointment();
                }, initial.getYear(), initial.getMonthValue() - 1, initial.getDayOfMonth());
        dialog.getDatePicker().setMinDate(today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());
        dialog.setButton(DatePickerDialog.BUTTON_POSITIVE, getString(R.string.ok), dialog);
        dialog.setButton(DatePickerDialog.BUTTON_NEGATIVE, getString(R.string.cancel), (android.content.DialogInterface.OnClickListener) null);
        dialog.show();
    }

    private void showTimePicker() {
        LocalTime initial = selectedTime == null ? LocalTime.of(9, 0) : selectedTime;
        TimePickerDialog dialog = new TimePickerDialog(this, R.style.PickerDialogTheme,
                (view, hour, minute) -> {
                    selectedTime = LocalTime.of(hour, minute);
                    updateAppointment();
                }, initial.getHour(), initial.getMinute(), true);
        dialog.setButton(TimePickerDialog.BUTTON_POSITIVE, getString(R.string.ok), dialog);
        dialog.setButton(TimePickerDialog.BUTTON_NEGATIVE, getString(R.string.cancel), (android.content.DialogInterface.OnClickListener) null);
        dialog.show();
    }

    private void updateAppointment() {
        dateValue.setText(selectedDate == null ? getString(R.string.choose_date) : selectedDate.format(dateFormat));
        timeValue.setText(selectedTime == null ? getString(R.string.choose_time) : selectedTime.format(timeFormat));
    }

    private boolean requireField(EditText field) {
        if (field.getText().toString().trim().isEmpty()) {
            return fieldError(field, R.string.error_required);
        }
        return true;
    }

    private boolean fieldError(EditText field, int message) {
        field.setError(getString(message));
        field.requestFocus();
        return false;
    }

    private boolean validPhone(String number) {
        String digits = number.replaceAll("[^0-9]", "");
        return number.matches("[+0-9().\\s-]+") && digits.length() >= 6 && digits.length() <= 15;
    }

    private void validateReservation() {
        if (!requireField(fullName)) return;
        if (!requireField(email)) return;
        if (!Patterns.EMAIL_ADDRESS.matcher(email.getText().toString().trim()).matches()) {
            fieldError(email, R.string.error_email);
            return;
        }
        if (!requireField(phone)) return;
        if (!validPhone(phone.getText().toString().trim())) {
            fieldError(phone, R.string.error_phone);
            return;
        }
        if (!requireField(description)) return;
        if (selectedDate == null) {
            showError(R.string.error_date);
            return;
        }
        if (selectedDate.isBefore(LocalDate.now())) {
            showError(R.string.error_past_date);
            return;
        }
        if (selectedTime == null) {
            showError(R.string.error_time);
            return;
        }
        selectedContact = contactGroup.getCheckedRadioButtonId();
        if (selectedContact == View.NO_ID) {
            showError(R.string.error_contact);
            return;
        }
        selectedService = serviceSpinner.getSelectedItem().toString();
        showConfirmation();
    }

    private void showError(int message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showConfirmation() {
        String contact = selectedContact == R.id.radio_email
                ? email.getText().toString().trim() : phone.getText().toString().trim();
        String message = getString(R.string.confirmation_message,
                deviceName, selectedService, fullName.getText().toString().trim(),
                selectedDate.format(dateFormat), selectedTime.format(timeFormat),
                getContactMethod(), contact);

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmation_title)
                .setMessage(message)
                .setPositiveButton(R.string.confirm, (dialog, which) ->
                        Toast.makeText(this, R.string.success, Toast.LENGTH_LONG).show())
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void openDialer() {
        String number = phone.getText().toString().trim();
        if (!requireField(phone)) return;
        if (!validPhone(number)) {
            fieldError(phone, R.string.error_phone);
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)));
        } catch (ActivityNotFoundException exception) {
            showError(R.string.error_dial);
        }
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        if (savedInstanceState != null) {
            contactGroup.check(savedInstanceState.getInt(STATE_CONTACT, View.NO_ID));
            serviceSpinner.setSelection(savedInstanceState.getInt(STATE_SERVICE, 0));
        }
        selectedContact = contactGroup.getCheckedRadioButtonId();
        selectedService = serviceSpinner.getSelectedItem().toString();
        restoringState = false;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (selectedDate != null) outState.putString(STATE_DATE, selectedDate.toString());
        if (selectedTime != null) outState.putString(STATE_TIME, selectedTime.toString());
        outState.putInt(STATE_CONTACT, contactGroup.getCheckedRadioButtonId());
        outState.putInt(STATE_SERVICE, serviceSpinner.getSelectedItemPosition());
        // Android saves each EditText automatically because it has a unique ID.
    }
}
