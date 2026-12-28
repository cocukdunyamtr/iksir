# İksir Rafı

An original water sort puzzle game for Android (Kotlin, Jetpack Compose, Material 3). Turkish by default, English selectable in settings.

## Build status

| Part | Status |
|---|---|
| `core` (rules, solver, levels, save format, economy) | Compiled; 18 unit tests pass |
| `app` (Android UI, sound, storage) | Parser check only. **Not yet compiled or run on a device** |

## Get an APK

**Android Studio:** open this folder, let Gradle sync, press Run on an emulator or phone.

**Without installing anything:** push this folder to a GitHub repository. Open the *Actions* tab, wait for the *Android* run, download `iksir-rafi-debug-apk`, and install the APK on your phone.

## Layout

    core/  Board.kt, Solver.kt, Generator.kt, Difficulty.kt, Session.kt, Progress.kt, PredefinedLevels.kt
    app/   GameViewModel.kt, ui/, audio/, data/, ads/

## Levels

- 1-100 are fixed. A test replays a solver solution for each through the game rules.
- 101+ are generated from the level number (same number, same puzzle) and only shown after the solver finds a solution.
- Every 10th level from 60 has a single empty bottle.

## Two rule choices (`Rules` in `core/.../Board.kt`)

- `ALLOW_PARTIAL_POUR = false`: the whole top group must fit. `true` pours as much as fits, as many games do.
- `REQUIRE_MERGED_COLORS = false`: a level ends when every non-empty bottle holds one color, even if a color is split across two bottles. `true` also requires each color in one bottle. The fixed levels were generated under the default, so regenerate and retest them if you change this.

## Economy

Start: 200 coins, 5 undo, 3 hint, 2 extra bottle. After stock runs out: undo 10, hint 25, bottle 60. First clear pays 20-30 coins. Restart is free and returns an extra bottle used on that attempt.

## Ads

`ads/AdProvider.kt` is the only place to add AdMob. `NoAds` is active, so no ad is shown and no ad ID is included. `AdPolicy` limits interstitials to the gap between levels. No rewarded-ad buttons exist yet; add them together with the real provider.

## Before Google Play

1. Play through on at least one small and one large phone; check backgrounding and relaunch.
2. Create a signing key and build a release bundle (`./gradlew bundleRelease`).
3. Choose your final `applicationId`. It cannot change after publishing.
4. Check that the name "İksir Rafı" is free to use.
5. Write a privacy policy and fill in the Data safety form.
