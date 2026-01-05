# Project 1: Unsplash Image Gallery

This is an Android application that allows users to browse an extensive gallery of images from the Unsplash API, view image details, and manage a personal collection of favorite images. The app features a full user authentication system and ensures a seamless experience by caching data for offline access.

## Features

- **User Authentication:** A complete authentication module allows users to register, log in, and reset their password. User session data is securely stored using SharedPreferences.
- **Image Gallery:** Displays a dynamic list of images fetched from a remote API, with efficient image loading and smooth scrolling.
- **Image Details:** Users can tap on any image to view it in a dedicated detail screen, which provides a closer look at the selected photograph.
- **Favorites Collection:** Users can mark images as "favorites." These selections are saved locally in a database, allowing users to view their favorite images at any time, even without an internet connection.
- **Offline Caching:** The app uses a local database to cache image data, ensuring that users can still browse previously loaded images when they are offline.

## Technical Details & Libraries Used

- **Networking:** **Retrofit** and **Gson** are used to make efficient API calls to the Unsplash API and parse the JSON responses into model objects.
- **Image Loading:** **Glide** is used for high-performance image loading, caching, and display.
- **Database:** **Room Persistence Library** provides a robust, local SQLite database for storing favorite images and caching data for offline use.
- **UI & Navigation:** The app is built with standard Android UI components, using multiple Activities to navigate between the authentication, gallery, detail, and favorites screens.
- **Authentication:** User authentication is managed locally using **SharedPreferences**.

## How to Run the App

1.  **Clone the repository** to your local machine.
2.  **Open the project** in Android Studio.
3.  **Sync Gradle dependencies:** Android Studio will automatically download and sync all the necessary libraries (Room, Retrofit, Glide, etc.).
4.  **Build and run** the application on an Android emulator or a physical device.
