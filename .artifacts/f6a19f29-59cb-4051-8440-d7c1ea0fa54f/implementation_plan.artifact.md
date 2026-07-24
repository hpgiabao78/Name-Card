# Fix Unresolved reference 'toShareJson'

The build error `Unresolved reference 'toShareJson'` occurs because the `UserData` class is missing the `toShareJson()` method, which is called in `CardCompose.kt`.

## Proposed Changes

### [Data Models]

#### [MODIFY] [DataModels.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/DataModels.kt)
- Add `toShareJson()` method to `UserData` class.
- The method will return a JSON string containing the user's contact information, matching the format expected by the scanner in `CardCompose.kt`.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:compileDebugKotlin` to verify the build error is resolved.

### Manual Verification
- N/A (Build fix)
