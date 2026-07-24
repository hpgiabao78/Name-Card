# Fix "No value passed for parameter 'id'" in UserViewModel.kt

The project fails to compile because `UserViewModel.kt` attempts to instantiate `UserEntity` without providing a value for the mandatory `id` parameter. `UserEntity` defines `id` as an `Int` without a default value.

## Proposed Changes

### [app]

#### [MODIFY] [UserViewModel.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/UserViewModel.kt)
- Add `id = 0` to the `UserEntity` constructor call in the `currentUser` getter. This `id` is a placeholder since the `currentUser` object is only used for querying other users based on `jobTitle`, `location`, and `interests`.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:compileDebugKotlin` to verify that the compilation error is resolved.

### Manual Verification
- None required for this code-level fix.
