# ReservationApp

## Overview

ReservationApp is an Android application designed to simplify the process of booking service appointments for electronic devices. Users can select a device, provide contact information, describe technical issues, and schedule a service appointment through a simple and user-friendly interface.

## Features

- **Device Selection** – Choose between a computer, phone or printer.
- **Contact Information** – Enter your full name, email address and phone number.
- **Service Selection** – Choose between diagnostics, repair, upgrade or other services.
- **Problem Description** – Provide details about the technical issue.
- **Appointment Scheduling** – Select a preferred date and time.
- **Contact Preferences** – Choose between email, phone call or SMS.
- **Input Validation** – Ensures that all required information is entered correctly.
- **Date Validation** – Prevents reservations with past dates.
- **Reservation Confirmation** – Review reservation details before confirming.
- **Phone Dialer Integration** – Open the phone dialer using the entered phone number.
- **Multilingual Support** – English and Slovenian.
- **Responsive Design** – Scrollable interface adapted to different screen sizes.

## Technologies Used

- Java
- XML
- Android Studio
- Android SDK
- AndroidX
- Gradle

## Android Components

| Component | Purpose |
|---|---|
| ImageView | Device selection |
| EditText | User input |
| Spinner | Service type selection |
| ArrayAdapter | Managing selection options |
| ScrollView | Scrollable interface |
| RadioGroup | Contact method selection |
| RadioButton | Individual contact options |
| DatePickerDialog | Date selection |
| TimePickerDialog | Time selection |
| AlertDialog | Reservation confirmation |
| Toast | User notifications |
| Intent | Navigation and data transfer |

## Application Structure

### MainActivity

The main screen displays three available device categories with custom icons and descriptions. Selecting a device opens the reservation screen using an explicit Intent.

### RezervacijaActivity

The reservation screen handles contact information, service selection, problem description, appointment scheduling, input validation and reservation confirmation.

## How to Use

1. Launch the application.
2. Select your device.
3. Enter your contact information.
4. Select the required service type.
5. Describe the technical issue.
6. Choose an appointment date and time.
7. Select your preferred contact method.
8. Press **Confirm Reservation**.
9. Review and confirm your reservation.

## Installation

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Synchronize the Gradle files.
4. Connect an Android device or start an emulator.
5. Build and run the application.

## User Interface

ReservationApp features a clean and modern interface with:

- Dark blue navigation bars.
- Light background colors.
- Rounded cards and input fields.
- Custom vector icons.
- Consistent typography.
- Simple and intuitive navigation.

## Privacy

The application operates locally without requiring an internet connection, external server or database. Reservations are simulated and no personal information is transmitted to external services.

## Future Improvements

- Reservation history.
- Local database integration.
- Editing and cancelling reservations.
- Appointment notifications.
- Dark mode support.
- Online reservation system.

## Screenshots

<img width="234" height="489" alt="Posnetek zaslona 2026-11-30 095704" src="https://github.com/user-attachments/assets/018ade4b-e596-4a51-bfd2-c3e7d82aa0ce" />
<img width="233" height="487" alt="Posnetek zaslona 2026-11-30 095258" src="https://github.com/user-attachments/assets/82709af8-b0a1-462c-ba3f-760eccf6b6c3" />
<img width="233" height="490" alt="Posnetek zaslona 2026-11-30 095207" src="https://github.com/user-attachments/assets/6b5c87fd-3dd8-491b-bb3a-80a55e73dd96" />
<img width="235" height="489" alt="Posnetek zaslona 2026-11-30 095150" src="https://github.com/user-attachments/assets/d2b9d69e-bfdb-4b90-93a9-65b0da7230f5" />
<img width="234" height="492" alt="Posnetek zaslona 2026-11-30 095140" src="https://github.com/user-attachments/assets/0b7f66e7-051a-4056-bbad-b8cc41c5f41b" />

## Author

Developed by **Tristan Čebron**.
