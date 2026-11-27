# QADR AI (قَدْر) — Household Food Inventory & Meal-Quantity Forecasting

**Everything in its right measure — buy right, cook right, waste nothing.**

QADR AI is a bilingual (Arabic-first RTL + English LTR) native Android application built with Kotlin, Jetpack Compose, Material 3, Cloud Firestore, Google Sign-In (Credential Manager), and Firebase AI Logic.

## Core Features
- **Bilingual Arabic-first RTL & English LTR**: Instant runtime language switching, Western (`0-9`) / Eastern (`٠-٩`) numeral preference, and Gregorian + Hijri date formatting.
- **Multi-Member Households [REAL]**: Create or join a household via invite code with role-based Firestore security (`OWNER`, `MANAGER`, `MEMBER`, `VIEWER`).
- **Smart Pantry & FEFO [REAL]**: Track items across Fridge, Freezer, and Pantry with a 160+ bilingual food shelf-life knowledge base, quick-add NL parser (`VoiceCommandParser`), freeze expiry recomputation, bulk actions, immutable activity timeline, and 10-second Undo.
- **Adaptive Quantity Forecasting & Guest Mode [REAL]**: Calculates ingredient quantities by adults, teens, children, appetite, event style, and safety margin, adapting automatically from post-meal leftover feedback (`MealLog`) with visible confidence and explanations.
- **42+ Bilingual Recipes & Weekly Planner [REAL]**: Pantry match %, smart ingredient substitutions, FEFO cooking deductions, and net weekly shopping list generation.
- **Receipt OCR, AI Recipe Parser & Kitchen Companion [EXTERNAL / AI]**:
  - **Receipt OCR**: Uses Firebase AI Logic (`GeminiVisionOcrProvider`) on Photo Picker images, plus a clearly badged **Demo Mode (`DemoOcrProvider`)** for offline/sample receipt testing.
  - **Barcode Lookup**: Checks local fixtures first, then Open Food Facts API v2 (`HybridProductCatalogProvider`), with manual entry fallback.
- **Waste Insights & Exports [REAL]**: Savings/spend/waste KPIs, custom Compose Canvas breakdown chart, and JSON, CSV, and monthly summary exports.

## Build & Test
- Compile Kotlin: `gradle :app:compileDebugKotlin`
- Run Unit & Robolectric Tests: `gradle :app:testDebugUnitTest`
- Run Firestore Security Rules Tests (with emulator on `127.0.0.1:8085`): `FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js`
