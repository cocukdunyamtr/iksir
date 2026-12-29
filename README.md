# İksir Rafı

An original water sort puzzle game for Android (Kotlin, Jetpack Compose, Material 3). Turkish by default, English selectable in settings.

## Build status

| Part | Status |
|---|---|
| `core` (rules, solver, levels, save format, economy) | Compiled; 23 unit tests pass |
| `app` (Android UI, sound, storage) | Parser check only. **Not yet compiled or run on a device** |

## Get an APK

**Android Studio:** open this folder, let Gradle sync, press Run on an emulator or phone.

**Without installing anything:** push this folder to a GitHub repository. Open the *Actions* tab, wait for the *Android* run, download `iksir-rafi-debug-apk`, and install the APK on your phone.

## Layout

    core/  Board.kt, Solver.kt, Generator.kt, Difficulty.kt, Session.kt, Progress.kt, PredefinedLevels.kt
    app/   GameViewModel.kt, ui/, audio/, data/, ads/

## Levels and modes

- 1-100 are fixed; 101+ are generated from the level number and shown only after the solver finds a solution.
- Mystery levels (every 7th from level 8): lower colors stay hidden until they reach the top.
- Every 10th level from 60 has a single empty bottle.
- Daily puzzle: generated from the date, with a streak bonus.

## Rules (`Rules` in `core/.../Board.kt`)

- Partial pours are allowed: as much of the top group as fits is moved.
- A level ends when each color is gathered in one bottle.

## Rewards

Daily gift (7 day cycle), a chest every 5 new levels, 10 achievements, and a shop with 4 bottle styles, 5 themes and boosters. No real-money purchases.

## Signing

`app/test-signing.jks` (password `iksirtest`) signs test APKs so that updates keep saved progress. It is not secret. Create a separate private key for Google Play.

## Ads

`ads/AdProvider.kt` is the only place to add AdMob. `NoAds` is active, so no ad is shown and no ad ID is included.

## Not included

Online leaderboards, cloud save, in-app purchases and ads: each needs your own developer accounts.

## Before Google Play

1. Play through on a small and a large phone; check backgrounding and relaunch.
2. Create a private signing key and build a release bundle.
3. Choose your final `applicationId`; it cannot change after publishing.
4. Check that the name "İksir Rafı" is free to use.
5. Write a privacy policy and fill in the Data safety form.
