# Pakko

**A modern Android package tracker built with Kotlin, Jetpack Compose, and Supabase.**

Pakko lets you paste a tracking number, automatically detects the carrier, and follows each shipment from *Ordered* to *Delivered*, with a live timeline, in-app alerts, and a searchable history. It is a portfolio project that shows how I build production-style Android apps: a layered architecture, reactive state, dependency injection, an offline-first local database, a real authenticated backend, and unit tests.

![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white)
![Target SDK](https://img.shields.io/badge/targetSdk-37-3DDC84?logo=android&logoColor=white)
![Supabase](https://img.shields.io/badge/Backend-Supabase-3FCF8E?logo=supabase&logoColor=white)

---

## Screenshots

> _Add screenshots to `docs/screenshots/` and they will render here._

| Sign in | Track | Package detail | Alerts | History |
|:---:|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/auth.png" width="180"/> | <img src="docs/screenshots/track.png" width="180"/> | <img src="docs/screenshots/detail.png" width="180"/> | <img src="docs/screenshots/alerts.png" width="180"/> | <img src="docs/screenshots/history.png" width="180"/> |

---

## Features

- **Email/password accounts**: sign up and sign in with Supabase Auth. Credentials are verified by the server, the session persists across restarts, and the app is gated behind login.
- **Smart tracking input**: tracking numbers are normalized as you type, and the carrier (UPS, FedEx, USPS, DHL) is detected automatically from the number format.
- **Live shipment timeline**: each package shows a 4-step journey (Ordered, Shipped, Out for delivery, Delivered), a status-colored progress bar, ETA, and a full event history.
- **Pull to refresh**: refresh one package or every active shipment at once.
- **In-app alerts**: new tracking events generate alerts with an unread badge on the nav bar, filters (All / Unread / Out for delivery), and mark-all-read.
- **History**: delivered packages, searchable by name or tracking number and filterable by carrier.
- **Offline-first**: Room is the single source of truth, so everything you track is available without a connection.
- **Account menu**: shows the signed-in user's profile (loaded from the `profiles` table) and lets them sign out.
- **Polished UI**: a custom Material 3 theme with light and dark modes, Plus Jakarta Sans and JetBrains Mono typography, status color tokens, edge-to-edge layout, and Compose previews for every screen.

---

## Tech stack

| Area | Tools |
|---|---|
| Language | Kotlin 2.4, Coroutines, Flow |
| UI | Jetpack Compose, Material 3, Navigation Compose (type-safe `@Serializable` routes) |
| Architecture | MVVM, unidirectional data flow, repository pattern |
| DI | Hilt (KSP) |
| Local storage | Room |
| Backend | Supabase: Auth (supabase-kt) + PostgREST over a Ktor REST client |
| Networking | Ktor (OkHttp engine), kotlinx.serialization, content negotiation, timeouts, debug logging |
| Testing | JUnit 4, kotlinx-coroutines-test, hand-written fakes |
| Build | Gradle Kotlin DSL, version catalog, R8 optimization for release builds |

---

## Architecture

Pakko follows the [Android app architecture guide](https://developer.android.com/topic/architecture): **UI → ViewModel → Repository → Data sources**, with each layer depending only on abstractions below it.

```
┌──────────────────────────────────────────────────────────────┐
│ UI (Compose)                                                 │
│   Screens are stateless *Content() composables + previews    │
│   collectAsStateWithLifecycle(uiState)                       │
└───────────────▲──────────────────────────────┬───────────────┘
                │ StateFlow<UiState>           │ events (onTrack, onSubmit…)
┌───────────────┴──────────────────────────────▼───────────────┐
│ ViewModels (Hilt)                                            │
│   combine() repository flows + local form state → UiState    │
└───────────────▲──────────────────────────────┬───────────────┘
                │ Flow<Domain model>           │ suspend calls
┌───────────────┴──────────────────────────────▼───────────────┐
│ Repositories (interfaces, bound with @Binds)                 │
│   PackageRepository · AlertRepository                        │
│   AuthRepository · ProfileRepository                         │
└──────┬─────────────────────┬───────────────────────┬─────────┘
       │                     │                       │
┌──────▼──────┐   ┌──────────▼──────────┐   ┌────────▼─────────┐
│ Room        │   │ Supabase Auth       │   │ Ktor REST client │
│ (source of  │   │ session + JWT       │──▶│ ApiEndpoints     │
│  truth)     │   └─────────────────────┘   │ ProfileApi …     │
└─────────────┘                             └──────────────────┘
```

### Design decisions worth calling out

- **Single source of truth.** The tracking service never talks to the UI directly. It writes into Room, and screens observe Room through `Flow`, so data stays consistent across every screen.
- **Stateless composables.** Each screen is split into a thin `Screen` (wires the ViewModel) and a pure `Content` composable that takes `UiState` and lambdas. This makes previews and future UI tests trivial.
- **Auth-gated app shell.** `PakkoAppViewModel` maps Supabase's `SessionStatus` into a small `AuthState` (`Loading` / `SignedOut` / `SignedIn`) and the root composable switches on it. If a token refresh fails while offline, the user is kept signed in instead of being logged out.
- **Clean REST layer.** All backend paths live in one `ApiEndpoints` object. A custom Ktor plugin (`SupabaseAuthHeaders`) attaches the API key and the user's JWT to every request, so Postgres Row Level Security applies automatically.
- **Typed errors, not string matching.** Supabase error codes are mapped to a sealed `AuthException` hierarchy (invalid credentials, unconfirmed email, rate limited, network…), so the UI shows precise messages.
- **Swappable data sources.** `TrackingService` is an interface. A `FakeTrackingService` simulates realistic carrier progress (including random weather delays), and a real carrier API can replace it with a single Hilt binding change.
- **Secrets stay out of git.** Supabase keys are read from `local.properties` into `BuildConfig` at build time.

---

## Project structure

```
app/src/main/java/com/example/pakko/
├── data/
│   ├── local/          # Room database, DAOs, entities
│   ├── mapper/         # Entity/DTO ↔ domain mappers
│   ├── remote/
│   │   ├── api/        # ApiEndpoints, Ktor APIs, auth-header plugin, PostgREST helpers
│   │   └── dto/        # @Serializable network models
│   └── repository/     # Repository interfaces + implementations, typed exceptions
├── di/                 # Hilt modules: Database, Network, Supabase, Repository
├── domain/
│   ├── model/          # TrackedPackage, TrackingEvent, Alert, Profile, enums
│   └── CarrierDetector # Tracking-number → carrier detection
└── ui/
    ├── auth/           # Sign in / sign up
    ├── home/           # Track a package + active shipments
    ├── packagedetail/  # Timeline, refresh, delete
    ├── alerts/         # Notifications feed
    ├── history/        # Delivered packages, search + filter
    ├── navigation/     # App shell, nav graph, type-safe routes
    ├── components/     # Reusable design-system composables
    └── theme/          # Colors, typography, status colors
```

---

## Backend (Supabase)

The Postgres schema is designed for per-user data, with every table keyed to `auth.users`:

| Table | Purpose |
|---|---|
| `profiles` | One row per user (`user_id`, `email`, `created_at`), created by a trigger on sign-up |
| `packages` | Tracked shipments: tracking number, carrier, nickname, merchant, status, ETA, archived flag |
| `tracking_events` | Per-package carrier events (status, description, location, time) |
| `notification_preferences` | Per-user toggles for out-for-delivery, delivered, delivery issue, ETA changed, in transit |
| `devices` | Push tokens per platform (`ios`, `android`, `web`) |

Auth and profiles are wired up in the app today. The remaining tables are next on the roadmap.

---

## Getting started

### Prerequisites
- Android Studio (latest stable)
- JDK 17+
- A [Supabase](https://supabase.com) project with email auth enabled

### Setup

1. Clone the repo:
   ```bash
   git clone https://github.com/godsdiciplejeff-droid/Pakko.git
   ```
2. Add your Supabase credentials to `local.properties` in the project root (this file is git-ignored):
   ```properties
   SUPABASE_URL=https://<your-project>.supabase.co
   SUPABASE_ANON_KEY=<your-anon-key>
   ```
3. Open the project in Android Studio, let Gradle sync, and run the `app` configuration.

### Run the tests

```bash
./gradlew testDebugUnitTest
```

Unit tests cover the ViewModels (form validation, carrier detection, sign-in/sign-up flows, error handling, alert filtering, refresh failures) and the carrier detector. They use in-memory fake repositories and a `MainDispatcherRule` for deterministic coroutines.

---

## Roadmap

- [x] Package tracking with carrier auto-detection
- [x] Timeline, alerts, and history screens
- [x] Supabase email/password authentication
- [x] User profiles over a typed REST layer
- [ ] Sync `packages` and `tracking_events` to Supabase (multi-device)
- [ ] Real carrier/aggregator tracking API in place of the simulated service
- [ ] Push notifications (FCM + `devices` + `notification_preferences`)
- [ ] Background refresh with WorkManager
- [ ] Barcode scanning with CameraX + ML Kit
- [ ] Compose UI and screenshot tests, plus a CI pipeline with GitHub Actions

---

## What this project demonstrates

- Building a complete, multi-screen **Jetpack Compose** app with a custom **Material 3** design system
- **MVVM + repository** architecture with reactive `StateFlow`/`Flow` pipelines
- **Hilt** dependency injection, including swappable implementations for testing and future integrations
- **Room** persistence with relations, foreign keys, and transactional updates
- **Authenticated REST integration** with Supabase (JWT, Row Level Security, typed error handling)
- **Testable code**: fakes, coroutine test dispatchers, and ViewModel unit tests
- Secure configuration and clean Git workflow (feature branches, pull requests)

---

## About me

I'm an Android developer focused on clean architecture and polished, user-friendly apps. I'm currently looking for **Android / mobile developer roles** and would love to talk.

- GitHub: [@godsdiciplejeff-droid](https://github.com/godsdiciplejeff-droid)
- LinkedIn: _add your link_
- Email: _add your email_
