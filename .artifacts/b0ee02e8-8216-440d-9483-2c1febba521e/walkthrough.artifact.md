# Fix for Unresolved Reference 'CardScreen'

The issue was caused by a name collision or resolution ambiguity when the function name (`CardScreen`) was identical to the file name (`CardScreen.kt`) in some build environments, leading to the compiler being unable to resolve the reference in `AppNavigation.kt`.

## Changes Made

### 1. Renamed `CardScreen.kt` to `MainCardScreen.kt`
- File: [MainCardScreen.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/ui/screens/card/MainCardScreen.kt)
- This change avoids potential collisions with the generated Kotlin class name for the file.

### 2. Renamed function `CardScreen` to `MainCardScreen`
- In [MainCardScreen.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/ui/screens/card/MainCardScreen.kt):
    ```kotlin
    @Composable
    fun MainCardScreen(cardViewModel: CardViewModel) { ... }
    ```

### 3. Updated `AppNavigation.kt`
- Updated the import and usage in [AppNavigation.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/ui/navigation/AppNavigation.kt):
    ```kotlin
    import com.example.myapplication1.ui.screens.card.MainCardScreen
    ...
    composable(MainScreen.Card.route) { MainCardScreen(cardViewModel) }
    ```

## Verification

- **Build Status**: Verified that the project builds successfully using `./gradlew assembleDebug`.
- **Sync Status**: Gradle sync completed without errors.
