# Fix Contacts Crash and Improve Data Robustness

The goal is to resolve the persistent crashes in the Contacts screen by ensuring data integrity during deserialization and adding defensive checks in the UI.

## User Review Required

> [!IMPORTANT]
> I have identified that the crash is likely caused by `null` values in contact data loaded from storage, which bypasses Kotlin's null safety due to how Gson works. This leads to crashes in `LazyColumn` keys and string operations like `take(1)`.

## Proposed Changes

### Core Logic & Data

#### [MODIFY] [CardViewModel.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/CardViewModel.kt)
- Update `loadContactsFromPrefs()` to "sanitize" the list after deserialization. This ensures that even if Gson produces objects with null fields, we replace them with safe default values before they reach the UI.
- Ensure `id` is always unique and non-null for both saved and JSON contacts.

### UI Components

#### [MODIFY] [ContactsCompose.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/ContactsCompose.kt)
- Add defensive checks for `contact.name` before calling `take(1)`.
- Use a safer key generation for the recommendations `LazyRow` to avoid duplicate or null keys.
- Add basic error handling/logging around intent launches (Dial/Email).

## Verification Plan

### Automated Tests
- I will verify the code compiles and the logic in `CardViewModel` handles nulls correctly via manual code review and `analyze_file`.

### Manual Verification
- The user should verify that the "Danh bạ" screen no longer crashes when scrolling or opening contact details.
