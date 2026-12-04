# DineTrack — Personal Restaurant Guide

Android app for **COMP3074 – Mobile Application Development I**, George Brown College.

**Team:** P 41 · **Developer:** Felipe da Rocha Vieira Mattos · **Student ID:** 101581203

## Final implementation

DineTrack is built in Kotlin using Jetpack Compose, Material 3, Room/SQLite and ViewModel/Flow.

- Splash, restaurant list, add/edit form, details, search/filter, map/directions and About
- Add, edit and delete restaurants (delete confirmation)
- Persistent Room database, seeded with sample restaurants on first install
- Ratings (1–5 stars), notes, formatted address guidance, multiple phone numbers, tags, validation and filters
- Restaurant map preview with a real OpenStreetMap marker (internet required)
- Open restaurant in Google Maps and request driving directions from the current location
- Tap-to-dial phone number
- Share restaurant by email, Facebook, Twitter/X or Android share sheet

### Important integration behaviour

- **Email:** opens a mail app with subject and restaurant details; an email app/account must be configured on the testing device.
- **Facebook (extra credit):** opens Facebook's share page with a Google Maps restaurant link. Facebook controls the final post and does not permit reliable third-party message prefill. Sign-in may be necessary.
- **Twitter/X (extra credit):** opens a Twitter/X compose page, populated with a restaurant description and link; sign-in may be necessary.
- **OpenStreetMap:** Android Geocoder locates the address, then the app loads map tiles with a visible marker. The preview needs internet and an address that can be located.
- **Directions:** opens Google Maps in the browser or installed map app; location origin is handled by the external provider, not collected by DineTrack.

## Open in Android Studio

1. Download ZIP from the green **Code** button or run:
   ```bash
   git clone https://github.com/felipervm/COMP3074-DineTrack.git
   ```
2. In Android Studio choose **Open** and select the **repository root** containing `settings.gradle.kts`, not the `app` folder.
3. Allow Android Studio to download the SDK and Gradle dependencies and complete Gradle Sync.
4. Choose an Android emulator with Google Play / a functioning browser, or a physical Android phone, with internet enabled.
5. Press **Run 'app'**. Minimum supported Android: API 24.

If you already cloned an older version:
```powershell
cd C:\Users\felip\AndroidStudioProjects\DineTrack
git status
git pull origin main
```
If `git status` shows local changes, back them up or commit them before pulling; do not overwrite local work.

Build from Android Studio's Terminal:
```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
```

## Recording demonstration — suggested 3–5 minute flow

1. Launch the app and show the splash and restaurant list.
2. Open **About** and show course, team and developer details.
3. Add a restaurant with name, address, phone, rating and two tags.
4. Show the added restaurant, edit its details, and confirm the new values.
5. Search for the restaurant and filter by a tag.
6. Open details, then **Map & Directions**: show live map, open external map, and tap **Get Directions**.
7. Go back to details and open **Share**: show Email, Facebook and Twitter/X. Demonstrate the external compose/share pages (posting publicly is optional).
8. Demonstrate **Call restaurant** (no need to place a call).
9. Restart app to show persistence, then delete a restaurant with confirmation.
10. Show repository URL/README if requested by the instructor.

**Privacy:** For the video, use sample restaurant information and avoid accidentally revealing real contact information or logged-in accounts.

## Structure

```text
app/src/main/java/ca/gbc/dinetrack/
├── MainActivity.kt
├── data/           # Room database, DAO, repository, seed data, converters
├── model/          # Restaurant
├── navigation/     # Screen identifiers
├── viewmodel/      # RestaurantViewModel
└── ui/
    ├── screens/    # Splash, List, Search, AddEdit, Details, Map, About
    ├── components/
    └── theme/
```

## Notes on verification

Source updates have been committed to the GitHub repository. To confirm production behaviour, run the app on a real device or emulator and verify browser/installed-app interactions. External Facebook, X, OpenStreetMap and Google Maps services are outside the app's control.
