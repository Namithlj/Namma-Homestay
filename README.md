# Namma HomeStay 🏡

**Namma HomeStay** is a modern, full-stack Android application built using Kotlin and Jetpack Compose. It provides a platform for users to discover and book local homestays across Karnataka and for property owners to list their stays easily.

The project uses **Supabase** as a comprehensive backend solution (Authentication, Database, and Storage) and **OpenStreetMap** for a completely free mapping experience.

---

## 🚀 Features

### **For Users (Travelers)**
- **Authentication**: Secure sign-up and login using Supabase Auth (Email/Password).
- **Home Listing**: Browse a real-time list of available homestays with high-quality images and pricing.
- **Detailed View**: View comprehensive details including description, amenities, guest limits, and pricing.
- **Interactive Maps**: View the exact location of the homestay on an integrated OpenStreetMap (OSM).
- **Booking System**: Select stay dates and book your favorite homestay with a single click.
- **Profile Management**: View account details and manage sessions.

### **For Owners (Hosts)**
- **Role Selection**: Choose to act as an owner to manage property listings.
- **Property Listing**: Add new homestays with titles, descriptions, locations, and pricing.
- **Image Upload**: Upload property photos directly from the gallery to Supabase Storage.
- **Real-time Sync**: Listings are instantly updated and visible to all users.

---

## 🛠 Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material 3)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Backend (Supabase)**:
    - **Auth**: User management and authentication.
    - **Postgrest (Database)**: Real-time PostgreSQL database for homestays and bookings.
    - **Storage**: Cloud storage for property images.
- **Maps**: OpenStreetMap via `osmdroid` (No API keys required).
- **Networking**: Ktor Client for Supabase communication.
- **Image Loading**: Coil (Compose-friendly).
- **Navigation**: Jetpack Navigation Compose.

---

## 📸 Screenshots

| Login | Home Listing | Details & Maps |
|-------|--------------|----------------|
| ![Login](https://via.placeholder.com/200x400?text=Login+Screen) | ![Home](https://via.placeholder.com/200x400?text=Home+Screen) | ![Details](https://via.placeholder.com/200x400?text=Maps+Screen) |

---

## ⚙️ Setup & Installation

### **1. Clone the Project**
```bash
git clone https://github.com/Namithlj/Namma-Homestay.git
cd Namma-Homestay
```

### **2. Supabase Configuration**
1. Create a project at [Supabase](https://supabase.com/).
2. **Database Setup**: Create two tables in the SQL editor:
   - `homestays`: `id`, `title`, `location`, `price`, `description`, `imageUrl`, `ownerId`, `guestLimit`, `latitude`, `longitude`.
   - `bookings`: `id`, `homeId`, `userId`, `username`, `bookingDate`.
3. **Storage Setup**: Create a **Public** bucket named `homestay-images`.
4. **API Keys**: Go to Project Settings -> API and copy the `URL` and `Anon Key`.
5. Update `SupabaseClient.kt` in the app:
   ```kotlin
   supabaseUrl = "YOUR_PROJECT_URL"
   supabaseKey = "YOUR_ANON_KEY"
   ```

### **3. Android Studio**
1. Open the project in **Android Studio Ladybug** or newer.
2. Sync the project with Gradle files.
3. Ensure you have an Android device or emulator running **API 26 (Android 8.0)** or higher.
4. Build and Run!

---

## 📁 Project Structure

```text
com.example.nammahomestay
├── data
│   ├── model       # Homestay, User, and Booking data classes
│   ├── remote      # Supabase Client configuration
│   └── repository  # HomestayRepository (Main Logic)
├── navigation      # AppNavigation (Compose Navigation)
├── screens
│   ├── auth        # Login, Register, Profile, Role Selection
│   ├── booking     # Booking process
│   ├── home        # List and Details screens
│   └── owner       # Add Homestay screen
├── ui.theme        # Material 3 colors, typography, and theme
└── MainActivity.kt # Entry point
```

---

## 🤝 Contributing
Contributions are welcome! Feel free to open an issue or submit a pull request.

## 📄 License
This project is for educational purposes as part of an internship project.

---
Built with ❤️ for Karnataka's Tourism.
