# Fix Unresolved reference 'toShareJson'

The build error `Unresolved reference 'toShareJson'` occurs because the `UserData` class is missing the `toShareJson()` method, which is called in `CardCompose.kt`.

## Proposed Changes

### [Component Name] com.example.myapplication1

#### [MODIFY] [DataModels.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/DataModels.kt)

- Add `toShareJson()` method to `UserData` class. This method will convert the user's profile information into a JSON string format expected by the QR code scanner.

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
- Run `./gradlew :app:compileDebugKotlin` to ensure the unresolved reference error is resolved.

### Manual Verification
- N/A (Build fix)
