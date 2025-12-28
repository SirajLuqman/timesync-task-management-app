# TimeSync: A Firebase-Powered Task Management App

## 📱 Project Overview

**TimeSync** is a comprehensive, full-featured Android application designed to streamline task management and boost personal productivity. It offers a seamless and intuitive platform for users to organize their daily tasks, track progress, set deadlines, and maintain focus through dedicated work sessions.

Built with modern Android development practices, the app leverages **Google Firebase** for real-time data synchronization, secure authentication, and cloud storage, ensuring a reliable and up-to-date experience across devices.

---

## ✨ Key Features

*   **🔐 Secure User Authentication:** Full registration and login system with email/password, powered by Firebase Authentication. Includes password recovery functionality.
*   **✅ Smart Task Management:** Create, edit, and delete tasks with details like title, description, priority, category, deadline, and progress status.
*   **⏱️ Focus Mode Timer:** A dedicated, distraction-free timer to help users concentrate on single tasks for set periods, enhancing productivity.
*   **🔔 Real-time Notifications & Reminders:** Automatic alerts for tasks due within the next 24 hours, keeping users on track.
*   **👤 Personalized User Profiles:** Users can customize their profiles, upload images, and view personal productivity statistics.
*   **🎨 Dynamic Theme Switching:** Toggle between Light and Dark modes based on user preference, with settings persisted locally.
*   **📊 Dashboard Overview:** A central home screen providing a quick summary of total, pending, and completed tasks, along with a list of upcoming deadlines.
*   **🔄 Real-time Data Sync:** All tasks and profile changes are instantly synchronized across devices via Firebase Realtime Database.

---

### 🛠️ Tech Stack
*   **Platform:** Android
*   **Language:** Java
*   **UI Layout:** XML
*   **Backend & Database:** Firebase (Authentication, Realtime Database, Storage)
*   **Architecture:** MVC (Model-View-Controller) pattern
*   **Key Libraries:** Glide (Image Loading), Android Material Components, RecyclerView
*   **Development IDE:** Android Studio
*   **Version Control:** Git & GitHub
*   **Testing:** JUnit, Espresso, Firebase Test Lab

### 🔥 Firebase Integration Notes
TimeSync's core functionality is powered by a robust Firebase backend:
*   **Firebase Authentication:** Manages all user accounts securely, handling login, registration, and password reset flows.
*   **Firebase Realtime Database:** The primary database for storing user tasks and profiles. Enables **real-time synchronization** so changes are instantly reflected across all linked devices.
*   **Firebase Storage:** Securely stores and serves user-uploaded profile pictures.

**Key Implementation Details:**
*   **Data Structure:** The database is organized under unique user IDs to ensure data isolation and security.
*   **Real-time Listeners:** Used to update the task list and notifications live without requiring a manual refresh.
*   **Security Rules:** Configured to ensure users can only read and write their own data.
---

## 📁 Project Structure (Abridged)

```
app/
├── java/
│   ├── auth/          # Login, Signup, ForgotPassword Activities
│   ├── dashboard/     # HomeActivity, Task adapters & models
│   ├── profile/       # Profile & EditProfile Activities
│   ├── focusmode/     # FocusModeTimer Activity
│   └── settings/      # SettingsActivity
├── res/
│   ├── layout/        # All XML UI layouts
│   ├── drawable/      # Icons and custom graphics
│   └── values/        # Colors, strings, styles
```

---

## 🚀 Getting Started (For Developers)

1.  **Clone the repository**
    ```bash
    git clone https://github.com/SirajLuqman/timesync-task-management-app
    ```

2.  **Open in Android Studio**
    *   Open Android Studio and select "Open an Existing Project".
    *   Navigate to the cloned directory and open it.

3.  **Connect to Firebase**
    *   In the Firebase Console, create a new Android project and register your app.
    *   Download the `google-services.json` file and place it in your app's root module (e.g., `app/` folder).

4.  **Run the App**
    *   Connect an Android device/emulator.
    *   Click **Run** in Android Studio to build and install the app.

---

## 📄 License

This project was developed as an academic assignment for the **Introduction to Mobile App Development** course.
