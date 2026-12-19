# PhotoCraft Mobile

A lightweight Android PhotoCraft editor based on the attached `photocraft-mobile.html` design. The HTML editor is packaged locally inside a native Android WebView shell, so it opens without a server or network connection.

## Editor features

- Choose a photo using Android's system file picker (Storage Access Framework).
- Crop to common aspect ratios and rotate.
- Adjust brightness, contrast, and saturation; apply filters.
- Draw with touch, add/move text, and undo edits.
- Export the final image as a PNG using Android's save-file picker.

## Build a debug APK

Requirements: Android Studio or Android SDK (API 35) and JDK 17.

```sh
cd android
./build-apk.sh
```

The installable debug APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`. You can also open the `android/` folder in Android Studio and run **Build > Build APK(s)**.

The build script syncs the root `index.html` into the app's bundled assets before compiling. The Android project uses the standard Gradle wrapper and no third-party runtime libraries.
