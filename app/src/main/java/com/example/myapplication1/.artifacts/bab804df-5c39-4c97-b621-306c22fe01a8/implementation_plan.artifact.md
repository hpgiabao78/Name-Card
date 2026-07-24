# Implementation Plan - Fix UserCard Constructor Call in CardViewModel

The build is failing because `UserCard` is being instantiated in `CardViewModel.kt` without the mandatory `id: Int` argument.

## Proposed Changes

### [Component Name]

#### [MODIFY] [CardViewModel.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/CardViewModel.kt)
- Update the `UserCard` constructor call in `calculateRecommendations` to include:
    - `id = -1` (or attempt to parse `profile.id` if it's an integer). Since `profile.id` is a `String` and `id` is not used in the recommendation logic (which uses `email` for exclusion), a dummy ID is sufficient.
    - `dob = profile.dob` to ensure all relevant data is passed.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:compileDebugKotlin` to verify the build fix.
