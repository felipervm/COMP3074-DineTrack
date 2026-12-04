# DineTrack — Final Implementation Acceptance Checklist

Course: COMP3074 · Team P 41 · Felipe da Rocha Vieira Mattos (101581203)

## Implemented and previously verified (Functional Prototype)

- [x] Kotlin / Jetpack Compose screens (Splash, List, Search, Add/Edit, Details, Map, About)
- [x] Room/SQLite repository, DAO, persistent records, seed-once strategy
- [x] Create, edit, delete, 1–5 star ratings, tags, name/tag search, validation and back navigation
- [x] Earlier prototype Gradle assembly, unit/lint and Android instrumentation tests passed (November 8, 2026)

## Final implementation changes on the `final-implementation` branch

- [x] Real Android Sharesheet (restaurant name, address, phone, notes, tags, rating)
- [x] Email sharing intent and optional phone dialer
- [x] Native OpenStreetMap MapView via osmdroid with address geocoding
- [x] Open Google Maps search and current-location directions using official Maps URLs
- [x] INTERNET permission and user-friendly fallback if address geocoding fails
- [x] Bonus Facebook and X/Twitter composer links for restaurant location
- [x] About screen updated to Final Implementation
- [x] README updated to reflect actual implementation and dependencies

## Must verify on your own Android emulator before merging or recording

- [ ] `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` succeeds
- [ ] `.\gradlew.bat :app:connectedDebugAndroidTest` passes with the emulator running
- [ ] Start app from launcher: Splash → restaurant list, no crash
- [ ] Add restaurant, then update rating and tags; changes display and survive restart
- [ ] Search by restaurant name and tag; empty results handled
- [ ] Open Details and tap Share — Android Sharesheet appears with restaurant text
- [ ] Tap Share via email — an email composer appears (if an email app is installed)
- [ ] Tap Facebook — sharing composer shows a restaurant location link (login may be required)
- [ ] Tap X / Twitter — post composer shows restaurant name, rating and location link (login may be required)
- [ ] Tap Call — Android dialer opens (if dialer present)
- [ ] Native map loads tiles and shows a marker at the geocoded address; when location lookup fails, display the fallback and retain Open in Google Maps
- [ ] Open in Google Maps shows selected destination; directions use device location if available
- [ ] Delete restaurant, force-stop and restart: deleted record stays deleted
- [ ] About shows course, Team P 41, name and ID
- [ ] Validate screens on chosen emulator without crashes

## Submission requirements (from project specification)

- [ ] Merge tested work from `final-implementation` to `main`
- [ ] Ensure GitHub commit history reflects the project work
- [ ] Record short video demonstrating full functionality
- [ ] Submit video URL and repository URL together

## Suggested video sequence

1. Splash → Restaurant List and sample cards
2. Add Restaurant (address, phone, description, tags, rating)
3. Open Details; edit and save; verify updated content
4. Search by name and filter by a tag
5. Open map, pan/zoom, open Google Maps and show directions
6. Details → Share, email, Facebook and X/Twitter composer links; optional call
7. Close/relaunch app and show persisted restaurant
8. Delete the record and confirm it is gone
9. About (project, name, Team P 41), brief summary of Room, Compose and Android Intents

### Mapping scope clarification

The in-app map uses a native osmdroid MapView and Android Geocoder; Google Maps URLs handle location search and directions. This is not a native embedded Google Maps SDK integration. No Google API key is required for Maps URLs. If your instructor specifically demands Google Maps SDK, that requirement should be clarified or the integration changed before submission.
