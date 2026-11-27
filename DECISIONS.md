# QADR AI (قَدْر) — Architectural Decisions Log

## 1. Platform & Stack
- **Native Android (Kotlin + Jetpack Compose + Material 3)**: Built as a full native Android app targeting API 24–36 with adaptive `WindowWidthSizeClass` layouts (bottom `NavigationBar` on phones, `NavigationRail` on tablets/foldables).
- **Cloud Persistence & Auth**: Uses Cloud Firestore (Enterprise named database via `R.string.firestore_database_id`) with built-in offline disk persistence and real-time snapshot listeners, paired with Google Sign-In via Jetpack `CredentialManager` (`GetSignInWithGoogleOption`). Email/password and anonymous authentication are excluded per the environment's provisioned auth policy.
- **Generative AI & App Check**: Uses Firebase AI Logic (`Firebase.ai.generativeModel("gemini-3.8-flash")`) protected by Firebase App Check (`configureAppCheck(this, intent)` in `MainActivity.onCreate()`). No client-side `GEMINI_API_KEY` is used.

## 2. Household Sharing & Role Security
- Every household subcollection document (`pantry_items`, `pantry_events`, `shopping_items`, `purchases`, `recipes`, `meal_plans`, `meal_logs`) denormalizes `memberUids` so Firestore `allow list` rules evaluate locally without `get()` lookups, while `create`/`update`/`delete` verify editor privileges (`OWNER`, `MANAGER`, `MEMBER`) against the parent household's `editorUids` to synchronously enforce `VIEWER` read-only restrictions.
- Household invites use `/household_invites/{inviteCode}` with `allow get` only and `allow list: if false` so invite codes cannot be enumerated.

## 3. External Capabilities & Demo Mode
- **Receipt OCR (`OcrProvider`)**: Implements `GeminiVisionOcrProvider` (using `Firebase.ai` multimodal structured JSON extraction on Photo Picker images) alongside `DemoOcrProvider` (clearly badged "Demo Mode / وضع التجربة" with an editable confidence review screen before any inventory or purchase record is committed).
- **Barcode Product Lookup (`ProductCatalogProvider`)**: Checks the local 160+ bilingual food catalog first, falls back to Open Food Facts HTTP API via OkHttp when online, and always supports instant manual entry.
- **Notifications**: In-app Notification Center with expiry alert windows, snooze, and quiet hours is fully live; remote push delivery (FCM) is omitted in v1 without requiring manual FCM console setup.
- **Voice Quick-Add**: Implemented as a real-time bilingual Arabic/English natural-language parser (`VoiceCommandParser`) with optional Android `RecognizerIntent` speech capture when a speech service is available on device.

## 4. Bilingual RTL & Numerals
- Arabic (`ar`, full RTL) is the default experience alongside English (`en`, LTR). Switching languages in Onboarding or Settings updates `LocalLayoutDirection` and localized string tables immediately at runtime.
- Western (`0-9`) numerals are default for quantities and prices, with Eastern Arabic (`٠-٩`) selectable in Settings. Hijri calendar display (`android.icu.util.IslamicCalendar` / `HijrahDate`) is supported as a toggle alongside Gregorian dates.
