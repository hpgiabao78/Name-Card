# Implementation Plan - Fix Errors and Warnings in MainActivity.kt

The goal is to resolve all compilation errors and warnings in `MainActivity.kt`. This involves defining missing data classes, creating a new ViewModel, adding a missing screen, and fixing various code issues.

## User Review Required

> [!IMPORTANT]
> The project is missing several key components that `MainActivity.kt` relies on. I will be creating these components based on their usage in `MainActivity.kt`.

## Proposed Changes

### Data Models
I will create a new file to hold the missing data classes used for authentication and contact management.

#### [NEW] [DataModels.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/DataModels.kt)
- Define `UserData` with fields: `id`, `name`, `email`, `photoUrl`, `provider`.
- Define `SmartContactItem` with fields: `id`, `name`, `phone`, `email`, `jobTitle`, `company`, `address`, `dob`, `photoUrl`.
- Add `getAiVector()` extension to `UserData` to support recommendation logic.

### ViewModel
I will create the `CardViewModel` which is central to the app's state management.

#### [NEW] [CardViewModel.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/CardViewModel.kt)
- Implement `isDarkMode` (Boolean), `userState` (`UserData`), and `contactsState` (`List<SmartContactItem>`) as `StateFlow`.
- Add methods: `toggleDarkMode()`, `updateProfile(user: UserData)`, `addContact(contact: SmartContactItem)`, `updateContact(contact: SmartContactItem)`, `deleteContact(id: String)`, `logout()`.
- Use `SharedPreferences` for persistence of dark mode and user profile.

### UI Components
I will add the missing `ScanScreen`.

#### [MODIFY] [ScannerCompose.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/ScannerCompose.kt)
- Add `ScanScreen(viewModel: CardViewModel)` composable that integrates with `SmartScannerView`.

### Main Activity
I will fix all issues in `MainActivity.kt`.

#### [MODIFY] [MainActivity.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/MainActivity.kt)
- Fix imports (especially for Navigation extensions).
- Correctly cast `Activity` to `ComponentActivity` for `LoginScreen`.
- Fix Navigation `popUpTo` syntax and `saveState` access.
- Resolve type inference issues and unresolved references.
- Address deprecation warnings (e.g., `Icons.Default.Login`, `LinearProgressIndicator`).
- Fix `@Composable` invocation error in `ContactDetailDialog`.

## Verification Plan

### Automated Tests
- I will run `analyze_file` on `MainActivity.kt` after the changes to ensure all errors are resolved.

### Manual Verification
- The user can build and run the app to verify that navigation, theme switching, and contact management work as expected.
