# NEXUS OSINT for Android

Android-first OSINT client for lawful research using public information and sources.

## Current MVP
- Domain and IP registration metadata through RDAP.
- Email-domain MX records through Google Public DNS.
- Phone number parsing/validation using Google's libphonenumber metadata (no owner lookup or tracking).
- Username public web-search shortcuts.
- Compose UI and GitHub Actions debug APK artifact.

## Architecture
- Android: Kotlin, Jetpack Compose, coroutines, Room planned for saved cases.
- Source adapters: isolated providers with bounded response sizes and timeouts.
- Backend: optional future service for tools that cannot safely or practically run on Android.
- Results should retain source URL and retrieval time.

## Safety
- Only public information and assets you own or are authorized to assess.
- No covert tracking, private-account access, credential stuffing, doxxing, or attempts to identify a private person from a phone number.
- Active security testing is not included in this MVP.
- API keys must not be embedded in the APK.

## Build
Requires JDK 17 and Gradle 8.9:
`gradle assembleDebug`

GitHub Actions builds a debug APK on every push to main and uploads it as an artifact.
