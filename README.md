# DineTrack

DineTrack is a **Personal Restaurant Guide** developed for **COMP3074 – Mobile Application Development I** at George Brown College.

The app helps users save, organize, rate, search, and revisit restaurants they have visited or want to remember.

## Project Information

- **Course:** COMP3074 – Mobile Application Development I
- **Project:** Final Implementation
- **Team:** P 41
- **Developer:** Felipe da Rocha Vieira Mattos
- **Student ID:** 101581203
- **Platform:** Android
- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Local Storage:** Room / SQLite

## Final Implementation Scope

This branch contains the final implementation candidate of DineTrack. It must still be built and exercised on an Android emulator or device before it is merged to main or submitted.

The current version includes:

- Splash screen
- Restaurant list
- Add / Edit Restaurant
- Restaurant Details
- Search / Filter
- Native interactive OpenStreetMap tile view with geocoded restaurant markers and a Google Maps launcher for full maps / current-location directions
- About screen

The following functionality is implemented:

- Add restaurants
- Edit restaurants
- Delete restaurants with confirmation
- Persistent local storage with Room / SQLite
- Restaurant details
- Search by restaurant name
- Search by tags
- Tag filtering
- 1–5 star rating
- Form validation
- Navigation between screens
- System back navigation
- Reactive UI updates using ViewModel, Flow, and Jetpack Compose
- Real Android share sheet and email sharing from restaurant details
- Phone dialer integration when a restaurant phone number is available
- Geocoding failure fallback for native map, with external Maps option
- Facebook and X/Twitter sharing composer buttons

## Data Access Layer

The application now includes a persistent data access layer using Android Room.

The data layer includes:

- `DineTrackDatabase`
- `RestaurantDao`
- `RestaurantRepository`
- `TagConverters`
- Room entity support in the Restaurant model
- Kotlin Coroutines and Flow for asynchronous database operations

Restaurant data remains available after the application is closed and reopened.

The sample restaurants are inserted only when the local database is first created.

## App Purpose

DineTrack gives users a personal place to keep track of restaurants instead of relying on scattered notes, browser bookmarks, or social media posts.

Each restaurant can include:

- Name
- Address
- Phone
- Description
- Tags
- 1–5 star rating

Users can browse their saved restaurants, search by name or tags, open restaurant details, add or edit entries, and manage their personal restaurant collection.

## UI Design

The interface follows a consistent Material 3 design with:

- Jetpack Compose components
- Shared theme and typography
- Rounded cards
- Large touch targets
- Consistent spacing
- Simple navigation
- Food/travel-inspired visual styling

## Project Structure

```text
app/src/main/java/ca/gbc/dinetrack/
├── MainActivity.kt
├── data/
│   ├── DineTrackDatabase.kt
│   ├── MockRestaurantData.kt
│   ├── RestaurantDao.kt
│   ├── RestaurantRepository.kt
│   └── TagConverters.kt
├── model/
├── navigation/
├── viewmodel/
└── ui/
    ├── components/
    ├── screens/
    └── theme/
```

## Important notes about maps, directions and sharing

- The in-app interactive map is an Android MapView powered by osmdroid 6.1.20 and OpenStreetMap tiles, with Android Geocoder resolving saved addresses to coordinates. Internet access is needed for new tile downloads/geocoding. osmdroid is archived upstream; it is used here as a coursework-scoped dependency, not a long-term production recommendation.
- The **Open in Google Maps** button uses the official Google Maps search URL.
- **Get Directions from My Location** uses the official Google Maps directions URL; when available, Google Maps determines the device's current location. This delegates navigation and location permission management to Google Maps or the browser.
- **Share** launches the Android Sharesheet with restaurant data. **Share via email** opens an email app using mailto. **Facebook** opens the web sharer with a public Google Maps place-search link; **X / Twitter** opens a prefilled post with restaurant name, rating and place link. Signing in and confirming the post remain user actions. **Call this restaurant** opens the dialer without placing a call.
- On devices without a compatible maps/email application, actions display a message rather than crash.
- **Scope distinction:** the assignment specification describes Google API mapping; this implementation uses a real native OpenStreetMap MapView and Google Maps URLs for map/search/directions, not an embedded Google Maps SDK. A professor who strictly requires the Maps SDK may require an API key and a subsequent integration.

## Final manual acceptance checks

1. Launch the app and confirm the branded Splash screen then the restaurant list.
2. Open a sample restaurant and verify name, address, phone, tags, description, and stars.
3. Add a restaurant with all fields, edit its tags/rating, and confirm the details update.
4. Force-stop and relaunch the app; the newly added restaurant must persist in Room/SQLite.
5. Search for the restaurant by name and by tag; use a tag filter.
6. Open Map & Directions; verify native map tiles, marker and pan/zoom, then confirm **Open in Google Maps** and **Get Directions from My Location**.
7. Test **Share**, **Share via email**, **Facebook**, **X / Twitter** and phone dialer; Facebook/X web composer may require a login and must not automatically publish.
8. Delete the restaurant, restart the app, and verify it stays deleted.
9. Open About and confirm team P 41 and the final-implementation label.
10. Turn off network and revisit the map; ensure the failure is handled without crashing.

Build, local tests and lint on Windows:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Connected instrumentation tests (requires a running Android emulator):

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

**Final submission:** record a short walkthrough showing full functionality, upload it, and submit both the recording URL and the GitHub repository URL. Preserve development history and merge validated work from this branch to main.

## Technologies

- Kotlin
- Android Studio
- Jetpack Compose
- Material 3
- Room
- SQLite
- ViewModel
- Kotlin Coroutines
- Flow
- KSP

## Running the Project

1. Clone or download the repository.
2. Open the project in Android Studio.
3. Allow Gradle sync to complete.
4. Select an Android emulator or physical device.
5. Run the `app` configuration.

Minimum Android version: **API 24+**.

To build from the project terminal on Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

## Functional Test

A basic functional test can be completed by:

1. Add a new restaurant.
2. Open its Details screen.
3. Edit its information or rating.
4. Search for it by name or tag.
5. Close the application.
6. Reopen the application.
7. Confirm that the restaurant remains saved.
8. Delete the restaurant and confirm the deletion.

## Repository

https://github.com/felipervm/COMP3074-DineTrack

## Author

**Felipe da Rocha Vieira Mattos**  
Student ID: **101581203**  
Team **P 41**
