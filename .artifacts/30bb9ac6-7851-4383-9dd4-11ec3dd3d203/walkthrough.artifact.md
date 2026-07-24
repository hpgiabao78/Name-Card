# Walkthrough - Fixed missing 'id' parameter in UserEntity instantiation

I have resolved the compilation error `No value passed for parameter 'id'` in `UserViewModel.kt`.

## Changes

### [UserViewModel.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/UserViewModel.kt)

In the `currentUser` property getter, the `UserEntity` constructor was called without providing the `id` parameter, which is a required `Int` in the `UserEntity` data class. I added `id = 0` to the constructor call.

```diff
             return UserEntity(
+                id = 0,
                 name = name,
                 phone = userPrefs.getString("phoneNumber", "") ?: "",
```

## Verification Results

### Automated Tests
- Ran `:app:compileDebugKotlin` and the build finished successfully.
- Ran `analyze_file` on `UserViewModel.kt` and no compilation errors were reported.
