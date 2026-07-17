# Nandini Digital Library — Offline Study Library Manager

A fully offline Android app (Kotlin + Jetpack Compose + Room) for managing a self-study
centre / reading room: members, seats, payments, attendance, security, and reports.
All data is stored locally on the device — no internet connection or account required.

## How to open and run this project

1. Install **Android Studio** (Koala or newer recommended).
2. Choose **Open** and select this `StudyCentre` folder (the one containing `settings.gradle.kts`).
3. Let Gradle sync — dependencies download once, the first time (needs internet only for
   that one-time step, never afterward).
4. Run on an emulator or physical device (minSdk 24, i.e. Android 7.0+).
5. First launch: you'll see the splash screen, then be asked to set a 4-digit admin PIN.

## Feature checklist (against the Nandini Digital Library feature request)

**Member Management**
- ✅ Assign a seat while adding a member; edit it any time
- ✅ Seat numbers are unique (enforced both in the UI and as a DB constraint)

**Seat Management**
- ✅ Dedicated Seat Management screen: seat number, occupant name, occupied/vacant status
- ✅ Change/transfer a seat at any time; duplicate assignment is blocked
- ✅ Available seats are shown when assigning or transferring

**Payments & Dues**
- ✅ Upload payment proof (JPG/JPEG/PNG/PDF), stored with that payment's history
- ✅ Status: Paid / Partial are tracked automatically; Overdue is derived from the due date
- ✅ Auto-calculates remaining due amount and next due date; carries partial balances forward
- ✅ Due reminders via daily local notification (see Notifications below)

**App Security**
- ✅ Admin PIN lock on open, with fingerprint/face (biometric) unlock where the device supports it
- ✅ Auto-relocks whenever the app returns from the background
- ⚠️ The PIN's hash is stored in Android Keystore-backed encrypted storage; the rest of the
  database is not yet encrypted at rest (see "Not built yet" below)

**Splash Screen** — ✅ done (logo placeholder, name, loading animation)

**Dashboard** — ✅ all requested stats + quick action buttons (Add Member, Collect Fee,
Attendance, Reports)

**Notifications & Reminders**
- ✅ Daily due-date reminder (WorkManager background job)
- ✅ Seat-assignment notification
- ✅ Payment-confirmation notification
- ❌ Birthday/renewal reminders not added (no birthday field was in scope — easy to add if wanted)

**Search & Filters**
- ✅ Search by name, phone, seat number, or member ID
- ✅ Filters: Active/All, Dues pending, Overdue, Partial

**Reports & Analytics**
- ✅ On-screen summary: monthly income, pending dues, seat occupancy, member count
- ✅ CSV export (members + payments) — opens directly in Excel/Sheets
- ✅ One-page PDF summary report
- Both are shared via the system share sheet (email, WhatsApp, Drive, etc.)

**Attendance** — ✅ check-in/out, daily view, per-member history

**Member Profile** — ✅ phone, address, seat, membership date, fee plan, payment history,
uploaded proofs, notes. (Photo field exists in the data model; wiring up a camera/gallery
picker in the UI is a quick follow-up if you want it next.)

**Backup & Restore**
- ✅ Manual export/import as a JSON file via the system file picker (save it to Drive, a
  USB drive, email it to yourself — wherever you like)
- ❌ *Automatic* cloud backup was not added — see "Decisions to make" below

**Additional features**
- ✅ QR code generator utility for a member's ID (ready to wire into the profile screen)
- ✅ WhatsApp reminder button — opens WhatsApp with a prefilled message, no API/cost
- ✅ Dark/Light mode toggle (Settings screen)
- ❌ Multi-admin + role-based permissions — not built (see below)
- ❌ Activity log — not built (see below)
- ❌ Full database encryption (SQLCipher) — not built (see below)
- ❌ True .xlsx export — CSV provided instead (opens fine in Excel, far lighter dependency)

## Decisions to make before I build the rest

A few requested items would change the app's fundamental design from "fully offline" to
"needs an internet connection / an online account," so I left them out until you confirm
you want that trade-off:

- **Automatic cloud backup** — needs either Firebase or Google Drive API integration, which
  means the owner signs into a Google account and the app talks to the internet regularly.
  Manual export/import (already built) avoids that entirely. Want me to add the automatic
  version anyway?
- **Multi-admin with roles + activity log** — a real feature, but sizeable: it needs its own
  login system, a permissions model, and an audit table. Happy to build it as a focused
  follow-up.
- **Full database encryption** — would use SQLCipher to encrypt the whole local database,
  not just the PIN. Reasonable next step if the device could be lost/stolen and you want
  stronger protection than Android's app sandboxing already provides.

## Project structure

```
app/src/main/java/com/studycentre/app/
├── data/
│   ├── entities/       Member, Seat, Payment, AttendanceLog (Room tables)
│   ├── dao/             Room DAOs for each entity
│   └── AppDatabase.kt   Room database singleton (v2 schema)
├── repository/          StudyCentreRepository — payment status logic, seat-allocation guard
├── security/            PinManager (encrypted PIN storage), AppLockState (auto-lock)
├── notifications/        Notifier — due/seat/payment notifications
├── work/                 DueReminderWorker — daily WorkManager job
├── util/                 FileUtils (proof/photo storage), QrCodeGenerator, BackupManager
├── viewmodel/            StudyCentreViewModel — exposes StateFlows + actions to the UI
├── ui/
│   ├── theme/             Compose Material3 theme
│   ├── navigation/        Screen routes
│   └── screens/           Splash, PinLock, Dashboard, Members, AddEditMember, Seats, Fees,
│                          Attendance, Reports, Settings
└── MainActivity.kt        Splash → PIN lock → NavHost + bottom navigation wiring
```

## Notes

- All data lives in a local Room/SQLite database (`study_centre_db`), so the app works with
  the device in airplane mode — no server or account required for the core features.
- The database schema changed in this update (added fields to Member/Payment, a unique
  index on seats). Since there's no real user data on the old schema yet, the app uses
  `fallbackToDestructiveMigration()`, meaning **installing this update over the previous
  build will wipe existing data**. Once you're storing real member data, replace that with
  a proper Room `Migration` so upgrades preserve data.
- This project was authored in a sandboxed environment without an Android SDK or emulator
  available, so it has **not been compiled or run**. The code follows current (2024)
  Android/Kotlin/Compose/Room/WorkManager/Biometric APIs, but please build it once in
  Android Studio and fix anything Gradle/Lint flags before relying on it with real members'
  data.
