# Mobile Login Screen Component Tests (Android + iOS)

Minimal, deterministic, dependency-isolated implementations of a Login screen for:

- **Android**: Kotlin + Jetpack Compose + MVVM + Coroutines
- **iOS**: Swift + SwiftUI + MVVM + XCTest (Swift Package)

## Features
- Input validation (enables/disables Login)
- Lockout after **3** failures with countdown
- Offline handling (blocks service call)
- Remember me (token persisted)
- Clear UX states + error handling
- Deterministic async tests

## Run tests

### Android

#### Unit tests (JVM)
From `android/`:
```bash
./gradlew test
```
Report: `android/app/build/reports/tests/testDebugUnitTest/index.html`

#### Instrumented tests (device/emulator)

**Using an emulator:**
```bash
./gradlew connectedDebugAndroidTest
```

**Using a Samsung device (USB):**
1. Enable Developer Options and USB Debugging on the device.
2. Connect via USB and confirm the authorization prompt.
3. Verify the device is detected:
   ```bash
   adb devices
   ```
4. Run the tests:
   ```bash
   ./gradlew connectedDebugAndroidTest
   ```
   To target a specific device when multiple are connected:
   ```bash
   ANDROID_SERIAL=<device-serial> ./gradlew connectedDebugAndroidTest
   ```

Report: `android/app/build/reports/androidTests/connected/debug/index.html`

### iOS

#### Unit tests (macOS host)
From `ios/`:
```bash
swift test
```
Report: `ios/build/reports/tests/index.html`

#### Device tests (iPhone 17)

**Using the Simulator:**
```bash
xcodebuild test \
  -scheme LoginFeatureTests \
  -destination 'platform=iOS Simulator,name=iPhone 17'
```

**Using a physical iPhone (USB):**
1. Enable Developer Mode on the device (Settings > Privacy & Security > Developer Mode).
2. Connect via USB and trust the computer when prompted.
3. Verify the device is detected:
   ```bash
   xcrun xctrace list devices
   ```
4. Run the tests:
   ```bash
   xcodebuild test \
     -scheme LoginFeatureTests \
     -destination 'platform=iOS,name=<device-name>'
   ```
   Replace `<device-name>` with the name shown in the device list (e.g. `iPhone 17`), or use the device UDID:
   ```bash
   xcodebuild test \
     -scheme LoginFeatureTests \
     -destination 'platform=iOS,id=<device-udid>'
   ```

Report: `ios/build/reports/tests/index.html`

## Reports
- **Markdown report:** `REPORT.md`
- **HTML report:** `REPORT.html` (formatted version of `REPORT.md`)
