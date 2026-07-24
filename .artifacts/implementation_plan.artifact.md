# Implementation Plan - Fix Unresolved reference 'toShareJson'

The build error `Unresolved reference 'toShareJson'` occurs because the `UserData` class is missing the `toShareJson()` method, which is being called in `CardCompose.kt` to generate a QR code representation of the user's profile.

## Proposed Changes

### [app]

#### [MODIFY] [DataModels.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/DataModels.kt)

- Add `toShareJson()` method to the `UserData` class.
- This method will use `org.json.JSONObject` to create a JSON string containing the relevant contact information, matching the expected format in `CardCompose.kt`.

```kotlin
    fun toShareJson(): String {
        return org.json.JSONObject().apply {
            put("type", "APP_CONTACT")
            put("n", name)
            put("e", email)
            put("p", phoneNumber)
            put("d", dob)
            put("j", jobTitle)
            put("c", company)
            put("a", address)
        }.toString()
    }
```

## Verification Plan

### Automated Tests
- Run `./gradlew :app:compileDebugKotlin` to verify that the build error is resolved.

### Manual Verification
- N/A (Build fix)
