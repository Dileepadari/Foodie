# not_for_you.md

A working log for Foodie. Small decisions, dead ends and the reasoning that did not earn a
place in DEVDOC.

---

## The one that matters: a password that was the password

`LoginRepositoryImpl.registerUser` did this:

```kotlin
preferences[USER_PASSWORD_KEY] = password
```

and the login screen read it back and compared strings. So the DataStore file in the app's data
directory was a copy of the user's password, in the clear.

People reuse passwords. The value of that file is not "access to a demo food app", it is
whatever else that person uses those characters for.

Three things made it worse than it sounds, and they compound:

1. **`android:allowBackup="true"`** with `backup_rules.xml` and `data_extraction_rules.xml` both
   shipped as the untouched Android Studio templates. Those templates exclude nothing. So the
   file was eligible for cloud backup and for direct device-to-device transfer. The password did
   not stay on the phone.
2. **The repository interface exposed `val userPassword: Flow<String?>`.** The plain-text storage
   was not an implementation detail that could be swapped out; it was in the contract, because
   the screen needed the value to compare against.
3. And then this, in `LoginViewModel`:

```kotlin
} else if (email.value.text == "abcxyz@gmail.com" && password.value.text == "abcdef") {
    // Fallback for testing
```

A fixed credential, in a release build, in a **public** repository. Anyone who read the source
could sign into anyone's installation. The comment says "for testing" and there is no build-type
guard, no `BuildConfig.DEBUG`, nothing.

All three are fixed together, because fixing one without the others is theatre.

## Choosing the hashing

PBKDF2-HMAC-**SHA1**, not SHA256. `PBKDF2WithHmacSHA256` only arrived in API 26 and `minSdk` is
24, so the SHA256 variant would crash on the two oldest supported releases. SHA1 as a PBKDF2 PRF
is fine; the weakness in SHA1 is collision resistance, which is not what a PRF needs here.

120,000 iterations. I measured it rather than guessing: **260ms on this machine**, which puts an
old phone somewhere around a second.

That measurement is what caught the next problem. Both call sites do
`viewModelScope.launch { ... }`, and `viewModelScope` is `Dispatchers.Main`. A second of PBKDF2
on the main thread is a frozen UI and, if it runs long enough, an ANR. **I would have shipped
that.** The hashing runs inside `withContext(Dispatchers.Default)` now.

`MessageDigest.isEqual` rather than `==` for the comparison. Constant time. String equality
returns at the first differing character, and how long it takes is a measurement of how much of
the hash you guessed - which matters rather less here than on a server, since an attacker with
the file has the hash anyway, but it costs one function call.

## The migration I nearly skipped

My first version just replaced the storage and moved on. Anyone with an existing account would
have been locked out: no hash to check against, so `verifyCredentials` returns false forever,
with no password reset in the app.

`verifyCredentials` now falls back to the old plain-text key once. If it matches, it writes a
salted hash, deletes the plain-text copy, and returns true. The first sign-in after upgrading is
the migration. It does mean one more plain-text comparison exists in the code, which I went back
and forth on - but locking people out of their own account to avoid three lines is the wrong
trade.

## I could not build this

The only JDKs on this machine are two copies of Java 8. AGP 8.5 needs the Gradle JVM to be 17 or
newer, and there is no Kotlin compiler either. So **nothing here was compiled locally.**

What I did instead:

- **Ported `PasswordHasher` to Java and ran it on JDK 8.** It uses only `javax.crypto` and
  `java.security`, so the algorithm is the same code path. That proved
  `PBKDF2WithHmacSHA1` resolves, the salt is 16 bytes and the hash 32, the hex round-trips, the
  right password verifies and the wrong one does not, and two salts give two hashes. It is where
  the 260ms figure came from.
- **Wrote the Kotlin unit tests anyway** and let CI compile and run them.
- **Made CI the build.** It is a JDK 17 runner doing `assembleDebug`, `testDebugUnitTest` and
  `lintDebug`. If the Kotlin does not compile, that is where it shows.

Not ideal, and worth saying plainly rather than implying a green local build.

There is a neatness to it: the reason the project could not be built here is itself one of the
findings. `gradle.properties` had

```
org.gradle.java.home=/usr/lib/jvm/java-17-openjdk-amd64
```

committed - one machine's filesystem layout, baked into the build. On anything else that path
does not exist and Gradle stops before it starts. The committed `build_error.log` is the record
of it failing, complete with a `/home/cherry` path and `IllegalArgumentException: 26.0.1` from
Kotlin's version parser choking on a JDK newer than it understood.

Removed, replaced with `kotlin { jvmToolchain(17) }`, which fixes the compiler version without
naming a path.

## The README was the reference and still broke the rule

STATUS.md calls this repo's README "the approved badge-style reference", and the badge block is
genuinely good - it is what the other repos in this job copied. But the file was also full of
emoji headings and em dashes, which every other repo in the job has had swept out.

I read "approved badge-style reference" as approval of the badge layout, not of the punctuation,
and brought it in line with the rest: same badges, same structure, house header on top, plain
ASCII throughout. `CONTRIBUTING.md` had the same treatment.

If that reading is wrong, the emoji are one revert away.

## Decisions I am not relitigating

- **The in-memory data layer stays.** The cart, favourites and history live in a `@Singleton`
  holding mutable lists seeded from `FakeData.kt`, and none of it survives a restart. That is a
  scope choice for a UI showcase, it is now written down in DEVDOC rather than left to be
  discovered, and "add a backend" is a different project.
- **One account per install.** Registering again overwrites the previous account. Consistent with
  everything else here being single-user.
- **No screenshots were retaken.** The six in `screenshots/` are device captures and I have no
  emulator and no way to build the APK. They are current as far as I can tell; the login screen
  is the only one this pass changed and only its behaviour, not its layout.
- **No dark-mode pair.** `ui/theme/Theme.kt` defines `lightColors` and never reads
  `isSystemInDarkTheme()`. A second gallery would be the same six images.
