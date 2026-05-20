# 🏡 Product Requirement Document (PRD): Namma-HomeStay

## 1. Document Overview
* **Product Name**: Namma-HomeStay
* **Target Audience**: Rural homestay hosts (Eco-tourism/Tradition-focused) and travelers seeking local, offbeat, authentic getaways.
* **Goal**: To build a trust-focused, lightweight, dual-mode (Offline/Online) platform that connects rural homestay hosts with travelers looking for sustainable getaways and authentic local experiences.

---

## 2. Product Vision
To empower rural families by turning their traditional homes into primary or secondary sources of income via homestays, while providing travelers with an ultra-reliable, authentic, and high-trust experience that works seamlessly in low-connectivity rural regions.

---

## 3. High-Level User Personas

### 👨‍🌾 User Persona A: Rural Host (e.g., Ramesh Hegde, Jayanagar)
* **Demographics**: Lives in a scenic, rural or semi-urban area, manages a traditional family estate or home.
* **Tech Comfort**: Medium-low. Prefers clear layouts, large tap areas, direct voice feedback, and minimal administrative friction.
* **Key Needs**: Needs to list rooms easily, toggle availability instantly, showcase local foods, and handle bookings without heavy technology/network requirements.

### 🎒 User Persona B: Authentic Traveler (e.g., Deepika, Bangalore)
* **Demographics**: Tech-savvy urban millennial/Gen Z weekend explorer looking for clean, authentic stays.
* **Key Needs**: Needs verified cleanliness indicators (e.g., clean restroom photos), direct host contact, and instant search filter capability.

---

## 4. Key Functional Requirements

### 4.1. Core Host Modules (Dashboard & Listing Management)
* **FR-HOST-1 (Profile Dashboard)**: A structured form to manage the property's name, precise location (village/district), and host contact details.
* **FR-HOST-2 (Trust & Cleanliness Audit Checklist)**: An interactive safety checklist (hygiene, water, fire safety, sanitation) where hosts verify criteria to boost their trust badge score.
* **FR-HOST-3 (Dynamic Traditional Menu Builder)**: 
  * Allows hosts to list local delicacies, pricing, and dietary flags (Veg/Non-Veg).
  * Auto-updates in the traveler's dynamic menu view.
* **FR-HOST-4 (Rooms & Rates Controller)**:
  * A high-contrast, physical-state-like toggle to instantly switch between "Available Today" and "Fully Booked".
  * Fast rate adjustment input fields (INR, ₹).
* **FR-HOST-5 (Inquiry Inbox)**:
  * A real-time message dashboard where incoming inquiries from interested travelers are listed.
  * Direct action buttons (e.g., call-back using native phone dialer) from the inbox cards.

### 4.2. Core Traveler Modules (Discovery & Inquiry)
* **FR-TRAV-1 (Discovery Grid)**: A visually gorgeous, rustic-themed card grid displaying all verified properties with prices, distance, ratings, and availability status.
* **FR-TRAV-2 (Ultra-Fast Search)**: Instantly filters homestays by location or name on every keypress (`TextWatcher`) without requiring screen reloads or database round-trips.
* **FR-TRAV-3 (Hygiene & Toilet Showcase)**:
  * Dedicated photo showcase of restrooms/amenities.
  * *Smart UI Behavior*: Photos are completely hidden if the host hasn't uploaded any (avoids awkward placeholder boxes to maintain premium styling).
* **FR-TRAV-4 (Direct Booking/Inquiry Spawner)**:
  * Spawns a custom Material dialog where travelers input their query.
  * Links directly to the host's inbox on submit.
* **FR-TRAV-5 (Instant Call Trigger)**: Single-tap phone connection using Android's native dialer (`Intent.ACTION_DIAL`) to minimize intermediate reservation barriers.

---

## 5. Non-Functional Requirements

### 5.1. Dual-Mode Architecture (Offline Resiliency)
* **NFR-1 (Default Local Mode)**: The app must start and be fully functional out of the box using structured in-memory datasets and local `SharedPreferences` storage. No database connection should block app startup.
* **NFR-2 (Cloud Syncing)**: Auto-detects cloud configuration (`google-services.json`) and transparently switches to real-time sync with Firebase Authentication, Firestore, and Cloud Storage.

### 5.2. Design System & Aesthetics
* **NFR-3 (Rustic Forest Green Color System)**:
  * **Primary**: Forest Green (`#2E7D32`) to denote rustic nature.
  * **Secondary**: Terracotta Clay (`#D84315`) for regional architecture styling.
  * **Background**: Cozy Warm Cream (`#FDFBF7`) to reduce eye strain.
  * **Accent**: Honey Gold (`#F57C00`) for verified badges.
* **NFR-4 (Accessibility)**: Text scales and layout components must support high contrast and large font sizes for aging rural hosts.

---

## 6. Target Launch Metrics
* **Goal 1**: 100% offline uptime for traveler searching.
* **Goal 2**: Average traveler discovery-to-call time under 15 seconds.
* **Goal 3**: Average host rate-updating time under 3 seconds.
