# Foodie - developer documentation

A food delivery app in Kotlin and Jetpack Compose. Single module, MVVM, Hilt for injection,
DataStore for the one thing that persists.

## Table of contents

- [Tech stack](#tech-stack)
- [Repository layout](#repository-layout)
- [Architecture](#architecture)
- [What persists and what does not](#what-persists-and-what-does-not)
- [The account](#the-account)
- [Navigation](#navigation)
- [Building](#building)
- [Testing](#testing)
- [Continuous integration](#continuous-integration)
- [Conventions and traps](#conventions-and-traps)
- [Known gaps](#known-gaps)

## Tech stack

| Layer | Choice |
|---|---|
| Language | Kotlin 1.9.24 |
| UI | Jetpack Compose (Material 2), no XML layouts |
| Build | AGP 8.5.0 on Gradle 8.7, version catalog in `gradle/libs.versions.toml` |
| Injection | Dagger Hilt 2.51.1, one `@Module` |
| Persistence | Preferences DataStore |
| Concurrency | Coroutines and Flow |
| SDK | min 24, target 33, compile 34 |

## Repository layout

```
app/src/main/java/com/example/foodie/
  FoodieApp.kt            @HiltAndroidApp entry point
  di/AppModule.kt         every binding in the app
  domain/model/           Restaurant, MenuItem, FoodItem, CartItem, Advertisement
  domain/repository/      the three repository interfaces
  data/data_source/       FakeData.kt - the entire catalogue, hard-coded
  data/repository/        implementations, plus PasswordHasher
  presentation/           one package per screen, each with its own ViewModel,
                          State, Event and a components/ subpackage
  ui/theme/               colours, shapes, typography
```

## Architecture

```mermaid
flowchart LR
  subgraph ui["presentation"]
    screen["Composable screen"]
    vm["ViewModel<br><small>State + Event</small>"]
  end

  subgraph dom["domain"]
    iface["Repository interface"]
    model["Model"]
  end

  subgraph data["data"]
    impl["Repository implementation"]
    fake[("FakeData.kt<br><small>in memory</small>")]
    ds[("DataStore<br><small>on disk</small>")]
  end

  screen -- "onEvent(Event)" --> vm
  vm -- "State" --> screen
  vm --> iface
  iface -.-> impl
  impl --> fake
  impl --> ds
  model --- iface
```

Each screen owns a `ViewModel` holding a `State` and taking a sealed `Event`. The ViewModel
talks to a repository interface from `domain`; Hilt binds the implementation from `data`. The
screen never sees a repository and the repository never sees Compose.

## What persists and what does not

This is the thing to understand before changing anything.

| Data | Where it lives | Survives process death |
|---|---|---|
| Account email, name, password hash | DataStore | yes |
| Signed-in flag | DataStore | yes |
| Cart contents | `UserDataRepositoryImpl`, a `@Singleton` holding mutable lists | no |
| Liked restaurants | same | no |
| Order history | same | no |
| The catalogue | `FakeData.kt`, compiled in | n/a, it is a constant |

`UserDataRepositoryImpl` seeds itself from `FakeData` and mutates in memory. So the cart, the
favourites and the order history are all lost when the process is killed, and there is no
network layer at all. That is a deliberate scope choice for a UI showcase, not an oversight,
but it means "add a backend" is a larger change than it looks: every one of those flows would
need to become a real data source rather than a list.

## The account

One local account, no server.

`registerUser` generates a 16-byte random salt, derives a 256-bit key with PBKDF2-HMAC-SHA1
over 120,000 iterations, and stores the salt and hash. `verifyCredentials` re-derives and
compares with `MessageDigest.isEqual`, which is constant time - string equality returns as soon
as two characters differ, and how long that takes is a measurement of how much of the hash the
caller guessed.

PBKDF2WithHmacSHA1 rather than the SHA256 variant because the latter only arrived in API 26 and
`minSdk` is 24.

Both hashing paths run inside `withContext(Dispatchers.Default)`. Both callers launch in
`viewModelScope`, which is `Dispatchers.Main`, and 120,000 rounds is a few hundred milliseconds
on a desktop and can be over a second on an older phone. On the main thread that is a frozen UI.

**An account created before this change still works.** `verifyCredentials` falls back to the old
plain-text key once, and if it matches, rewrites it as a salted hash and deletes the plain-text
copy. So the first sign-in after upgrading is also the migration.

### Backup

`android:allowBackup` is true, and `res/xml/backup_rules.xml` and `res/xml/data_extraction_rules.xml`
exclude `datastore/` from both cloud backup and direct device transfer. Both files previously
shipped as the untouched Android Studio templates, which exclude nothing, so the credentials file
was eligible for both. A CI step asserts the exclusions are still there.

## Navigation

`presentation/util/Navigation.kt` holds the graph; `Screen.kt` holds the routes. The start
destination depends on the persisted login flag, read by `SplashViewModel` while the splash
screen is still up, so the app does not flash the onboarding screen at a signed-in user.

## Building

**A JDK 17 or newer is required.** AGP 8.5 will not run on anything older.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

`gradle.properties` deliberately does **not** set `org.gradle.java.home`. It used to pin
`/usr/lib/jvm/java-17-openjdk-amd64`, which is one machine's layout: anywhere else - another
distribution, a Mac, CI - that path does not exist and the build stops before it starts. Gradle
uses `JAVA_HOME`, and `app/build.gradle.kts` pins the compiler with `kotlin { jvmToolchain(17) }`,
so the language level is fixed without hard-coding where the JDK lives.

The `--add-opens` flags in `gradle.properties` are there so kapt can run on a modern JDK.

## Testing

JVM unit tests under `app/src/test/`:

- `PasswordHasherTest` - the salt is per-account, the same password under two salts gives two
  hashes, the hash does not contain the password, and an empty salt or hash is refused rather
  than throwing.

Instrumented tests under `app/src/androidTest/` need a device or emulator and are not run in CI.

**No ViewModel or Compose test exists.** The screens are verified by running the app.

## Continuous integration

`.github/workflows/ci.yml`, on push, pull request and `workflow_dispatch`. No schedule.

| Job | What it proves |
|---|---|
| **build** | Assembles the debug APK, runs the unit tests and `lintDebug` on a JDK 17 runner. Reports are uploaded on failure |
| **hygiene** | Plain ASCII, no entity forms, nothing tracked that should not be, and the backup exclusions are still present |
| **readme-images** | Every screenshot the README references exists |

The build job is what proves the toolchain change: the whole point of removing the pinned JDK
path is that the project builds somewhere other than one laptop, and CI is somewhere else.

## Conventions and traps

- **A ViewModel takes an Event and exposes a State.** Do not add a public setter to a ViewModel;
  add an `Event` case.
- **The repository verifies the password, the screen does not.** There is deliberately no way to
  read the stored password back. `LoginRepository` used to expose it as a `Flow<String?>` so the
  login screen could compare strings, which is why it had to be stored in the clear.
- **Never add a fallback credential.** There was one - a fixed email and password commented
  "Fallback for testing" - and it shipped in release builds of a public repository, so anyone who
  read the source could sign into any installation.
- **Hashing is CPU work.** Anything calling it from `viewModelScope` must stay off the main
  thread; the repository already does this with `withContext(Dispatchers.Default)`.
- **`UserDataRepositoryImpl` is a `@Singleton` with mutable state.** Two ViewModels reading it
  see the same lists. That is how the cart stays consistent across screens, and also why nothing
  survives a restart.
- **Do not commit build logs.** `build_error.log` was tracked, 30KB of a failed build carrying a
  local home directory path. `.gitignore` covers `*.log` now and CI fails on a tracked one.

## Known gaps

- **No backend.** The catalogue is `FakeData.kt` and everything but the account is in memory.
- **The cart, favourites and history do not survive a restart.** See the table above.
- **One account per install.** Registering again overwrites the previous account.
- **No ViewModel or UI tests.** Only `PasswordHasher` is covered.
- **`targetSdk` is 33** while `compileSdk` is 34. Worth raising together with a pass over the
  behaviour changes in 34.
- **The app is light-theme only.** `ui/theme/Theme.kt` defines one palette and does not read
  `isSystemInDarkTheme()`, which is why the README has one set of screenshots rather than a pair.

---

The decisions behind these, including the ones that turned out wrong, are in
[not_for_you.md](./not_for_you.md).
