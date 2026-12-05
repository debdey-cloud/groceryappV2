# Grocery Android App

Offline grocery list app (Kotlin, Room, Material 3). No network access: the manifest declares no `INTERNET` permission.

## Features
- Add, edit (validated input), delete and mark items as purchased
- Search and category filter chips
- Remaining/total cost, plus saved cost-history snapshots
- Predefined item images, Material 3 theme, row animations

## Architecture
- `data/local` – Room entities, DAO, `GroceryCategory`
- `data/repo` – `GroceryDatabase` (versioned, exported schema in `app/schemas`, migrations) and `GroceryRepository`
- `ui` – `GroceryViewModel`, `ItemValidator`, dialogs, `CostHistoryActivity`
- UI classes use View Binding (`ActivityMainBinding`, `ItemGroceryBinding`, `GrocerydialogBinding`, `ActivityCostHistoryBinding`)

## Build & test
```
./gradlew assembleDebug testDebugUnitTest jacocoDataLayerReport
```
Data-layer coverage target: 80%+. Release APK target: under 10 MB, no new runtime dependencies.
