# 🏡 Namma-HomeStay Android Application & Web Prototype

Welcome to **Namma-HomeStay** — a modern, cozy, high-fidelity Material Design 3 mobile application engineered specifically for rural homestay hosts to manage their properties and travelers to discover local getaways, view traditional menus, view nearby viewpoints, and contact hosts directly.

This repository features a **Dual-Mode Data Architecture** (works offline instantly and integrates transparently with Cloud Firebase) and includes both a native **Kotlin Android App** and a high-fidelity **Web Prototype** preview.

---

## 📸 Key Features

### 👨‍🌾 For Homestay Hosts
* **Homestay Profile Dashboard**: Manage property name, location, and key contact details.
* **Trust & Cleanliness Checklist**: Interactive checkbox form for hosts to verify essential hygiene criteria.
* **Today's Traditional Menu**: Easily add regional delicacies, set prices, and toggle veg/non-veg flags with a dynamic list view.
* **Rooms & Rates Management**: Big, high-contrast toggle to instantly switch between "Available Today" and "Fully Booked", alongside quick night-rate adjustments (₹).
* **Local Guide & Viewpoints**: Register local scenery spots and scenic viewpoints for travelers to explore.
* **Direct Inquiry Inbox**: Real-time traveler message dashboard with quick call-back actions.

### 🎒 For Travelers
* **Instant Exploration Grid**: Browse beautiful, verified homestays in an interactive card grid.
* **Ultra-Fast Search**: Instant `TextWatcher` filtering that narrows down results dynamically as you type.
* **Verified Cleanliness Badge**: Clear visual trust indicators showing audited cleanliness scores.
* **Toilet & Hygiene Showcase**: A dedicated restroom photo gallery (automatically hides if host hasn't uploaded pictures to keep layout perfect!).
* **Local Culinary Experience**: Real-time traditional food menu exploration.
* **Instant Direct Calling**: Spawns native phone dialers (`ACTION_DIAL`) to connect traveler and host instantly with zero friction.
* **Quick Inquiry Spawner**: Send booking questions directly to the host's dashboard.

---

## 🎨 Premium Nature Forest Design System

Namma-HomeStay features a custom-designed rustic nature palette to evoke trust, comfort, and traditional hospitality:
* **Primary Forest Green** (`#2E7D32`): Emphasizes eco-friendliness, natural comfort, and primary action buttons.
* **Secondary Warm Terracotta Clay** (`#D84315`): Represents the warm, rural architecture and earthy heritage.
* **Warm Cream Background** (`#FDFBF7`): Cozy background shade that avoids harsh pure-white screens.
* **Honey Gold Accent** (`#F57C00`): Highlights verified cleanliness badges and special recommendations.

---

## 🏗️ Architecture & Stack

### Android App (`/app`)
* **Language**: 100% Kotlin
* **UI Framework**: Native Android XML with complete Material Design 3 styling and **View Binding**.
* **Database**: Dual-mode **Repository Pattern** (`RepositoryProvider` singleton):
  * **Offline Mock Mode**: Runs instantly out of the box using in-memory structures and `SharedPreferences` persistency (great for instant evaluations/demos).
  * **Firebase Mode**: Auto-detects your database credentials and transparently switches to real-time **Firebase Auth**, **Firestore Database**, and **Cloud Storage**.
* **Performance**: Features a custom **Zero-Dependency Coroutine Image Loader** to load web and local photos instantly with zero library overhead.

### Web Prototype (`/web_prototype`)
* **Technologies**: HTML5, Vanilla CSS, Vanilla JavaScript.
* **Objective**: Interactive high-fidelity web mockup mirroring the Android mobile flow directly in standard web browsers.

---

## 🚀 Setting Up Your Own Firebase

Namma-HomeStay is ready to scale to the cloud in under 2 minutes:

1. Create a project named **Namma-HomeStay** in the [Firebase Console](https://console.firebase.google.com/).
2. Register an Android app using package name **`com.namma.homestay`**.
3. Download the **`google-services.json`** file.
4. Replace the placeholder file at `app/google-services.json` with your real one.
5. Enable **Email/Password** authentication and **Cloud Firestore** in test mode inside the Firebase Console.
6. Compile and run! The app will automatically detect your new cloud credentials and switch database modes instantly.

---

## 📄 License
This project is for educational and showcase purposes. Feel free to adapt it for your own homestay network!
"# Namma-HomeStay." 
