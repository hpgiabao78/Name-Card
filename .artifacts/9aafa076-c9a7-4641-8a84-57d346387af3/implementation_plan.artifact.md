# Implementation Plan - Change App Icon and Name to "Elix"

The goal is to replace the default Android app icon with the "Elix" logo (Letter E, turquoise on dark background) and change the app's display name to "Elix". This involves deleting old `.webp` icon files to avoid build conflicts, copying new `.png` icons and updated XML drawables, and updating the strings resource.

## User Review Required

> [!WARNING]
> I will delete the existing `.webp` launcher icon files in `app/src/main/res/mipmap-*` to prevent "duplicate resources" errors, as they will be replaced by `.png` files of the same name.

## Proposed Changes

### Icons and Resources

I will first delete the old icons and then copy the new ones from the icon pack provided in the Downloads folder.

#### [DELETE] Old Icons
- `app/src/main/res/mipmap-mdpi/ic_launcher.webp`
- `app/src/main/res/mipmap-mdpi/ic_launcher_round.webp`
- `app/src/main/res/mipmap-hdpi/ic_launcher.webp`
- `app/src/main/res/mipmap-hdpi/ic_launcher_round.webp`
- `app/src/main/res/mipmap-xhdpi/ic_launcher.webp`
- `app/src/main/res/mipmap-xhdpi/ic_launcher_round.webp`
- `app/src/main/res/mipmap-xxhdpi/ic_launcher.webp`
- `app/src/main/res/mipmap-xxhdpi/ic_launcher_round.webp`
- `app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp`
- `app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.webp`

#### [NEW] PNG Icons
- Copy all `.png` files from `C:\Users\Gia Bao\Downloads\elix_app_icon_pack\res\` to `app/src/main/res/`.
- This will add `ic_launcher.png`, `ic_launcher_round.png`, and `ic_launcher_fg_art.png` for all densities.

#### [MODIFY] [ic_launcher_background.xml](file:///D:/rtyuio/app/src/main/res/drawable/ic_launcher_background.xml)
- Set the background to solid color `#24282B`.

#### [MODIFY] [ic_launcher_foreground.xml](file:///D:/rtyuio/app/src/main/res/drawable/ic_launcher_foreground.xml)
- Set the foreground to a bitmap referencing `@mipmap/ic_launcher_fg_art`.

### App Name and Manifest

#### [MODIFY] [strings.xml](file:///D:/rtyuio/app/src/main/res/values/strings.xml)
- Update `app_name` from "My Application1" to "Elix".

#### [VERIFY] [AndroidManifest.xml](file:///D:/rtyuio/app/src/main/AndroidManifest.xml)
- Confirm `android:label="@string/app_name"` and `android:icon="@mipmap/ic_launcher"` are still present.

## Verification Plan

### Automated Tests
- Run `./gradlew clean :app:assembleDebug` to verify that the project builds successfully without resource conflicts.

### Manual Verification
- Check the `app/src/main/res` directory structure to ensure all PNGs and XMLs are in place.
- The user can verify the new icon and name on their device/emulator.
