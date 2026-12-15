# InstaClean

An Android-first, privacy-focused Instagram link cleaner. InstaClean is intended to remove unnecessary URL query parameters from supported Instagram Reel, post and IGTV links before users share them.

## MVP status

Early prototype (v0.1.0). This is source code for the first Android prototype, not a verified production release.

### Features
- Appears as a target for Android `ACTION_SEND` text shares.
- Accepts Instagram Reel (`/reel/`), post (`/p/`) and IGTV (`/tv/`) URLs.
- Removes query parameters and fragments from supported content URLs.
- Copies the cleaned URL.
- Shares directly to WhatsApp when installed, or opens the general share chooser.
- Processes URLs locally; no backend or analytics.

### Important privacy limitation
Removing URL parameters can remove attribution information carried in those parameters, but it does not make a user anonymous. Instagram may still associate activity through account login, cookies, app state or other mechanisms. InstaClean does not claim to prevent all tracking.

### Supported URL behavior
For supported content paths, the content identifier is part of the URL path. The cleaner keeps the host and path and removes the query string and fragment. Unknown Instagram URL types are rejected rather than modified speculatively.

## Build with GitHub Actions

1. Create a public GitHub repository named `instaclean`.
2. Upload/push the contents of this project to the repository's `main` branch.
3. Open **Actions** in the repository.
4. Select **Build Android APK**.
5. Run the workflow (or push a commit).
6. Open the completed workflow run and download the `instaclean-debug-apk` artifact.
7. Extract the artifact ZIP to obtain `app-debug.apk`, then install it on an Android device.

The workflow builds a debug APK for testing. A production release should use a securely managed signing key and a separate release workflow. Never commit signing keys or passwords to GitHub.

## Local build requirements
- JDK 17
- Android SDK Platform 35
- Gradle 8.9
- Android Build Tools 35.0.0

Run:
```bash
gradle testDebugUnitTest
gradle assembleDebug
```

## License
MIT. See [LICENSE](LICENSE).
