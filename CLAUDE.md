# Hupi the Owl / Bufnița Isteață: notes for Claude

Android learning game for children aged 2–6, Romanian (main market) and English. Formerly
"Alphabet Fun". Package `com.cojocari.alphabet` (keep it: the Play listing will use it).
Kotlin, Jetpack Compose, Material 3, Google Play Billing 8. See `README.md` for the feature list.

## Build and run
- JDK 17 and the Android SDK (platform 36). In Git Bash on Windows:
  `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.21.9-hotspot"` (adjust per machine),
  then `./gradlew assembleDebug`, `./gradlew testDebugUnitTest`, `./gradlew bundleRelease`.
- `gradlew.bat` from PowerShell has been unreliable; use `./gradlew` in bash.
- No Python on the original machine (use Perl, which ships with Git Bash, or PowerShell);
  `gh` CLI not installed.
- Test device: Xiaomi Redmi Pad Pro over adb (2560×1600, 320 dpi). Xiaomi asks the user to tap
  "Install" on the tablet: run `timeout 90 adb install -r app/build/outputs/apk/debug/app-debug.apk`.
  Don't send taps (`adb shell input`) while the user is playing on the tablet.
- `AnimalSynthTest` writes every synthesised sound to `app/build/animal-sounds/*.wav`.
- Smoothness: judge it on `./gradlew assembleProfile -x lintVitalAnalyzeProfile -x lintVitalReportProfile -x lintVitalProfile`
  (release speed, debug key, installs over the debug build; lint vital crashes on this Kotlin version). Debug builds
  of Compose are several times slower. The profile build hides the developer unlock switch and the adb test helpers.

## Release signing (never in git)
- `keystore.properties` (repo root) and the upload key `alphabet-upload.jks` are git-ignored.
  On a new machine copy both from the owner's backup; `storeFile` in `keystore.properties`
  must point to the `.jks`. Never commit, print or upload them.
- Play Console steps: `docs/release-checklist.md`. Store texts: `docs/store-listing.md`.
  Graphics: `branding/` (icon-512, feature graphics RO/EN, rendered from HTML with headless Edge).
- In-app product id: `unlock_all` (one-time).
- Reviewer code (since v4.6): store reviewers can't buy, so the grown-ups' corner has "Have a code?" (`data/ReviewerCode.kt`).
  It unlocks everything on that device until `ReviewerCodeUntil` (2027-11-27); only the code's FNV fingerprint is in the
  public repo, the code itself is only in Play Console → App access (the owner has it). Before a store release less than
  2 months before that date: generate a new code and date, update the fingerprint, and the owner updates App access.
  Never write the code into the repo, commit messages or docs.

## How the owner works
- The owner names versions (v1.0, v2.0, v2.1, v3.0, v3.1…). On a version: bump `versionCode`
  and `versionName` in `app/build.gradle.kts`, commit on `develop`, tag `vX.Y`, push branch + tag.
- Never move or force-push a published tag; propose the next number instead.
- Commit and push only when asked. Work happens on `develop`; `main` still has only the
  initial commit (merge when asked).
- The owner writes quickly in English (Romanian native). Romanian texts must be grammatical
  Romanian; speech is device text-to-speech (default English voice `en-us-x-iom`).

## Architecture in brief
- Kotlin Multiplatform (branch `ios`, see `docs/ios.md`): the game is in `app/src/commonMain`, shared by Android
  (`app/src/androidMain`: `MainActivity`, res/, Play Billing, TTS) and iOS (`app/src/iosMain` + `iosApp/`, built by
  GitHub Actions on a Mac). What each platform provides: `platform/Platform.kt`, plus the `Speaker`,
  `AnimalSoundPlayer`, `Billing` and `GlyphFont` interfaces. `compileCommonMainKotlinMetadata` catches Android-only
  APIs in shared code. Paths below are under `commonMain` unless they say otherwise.
- `App.kt` (`CleverOwlApp`): string routes ("home", "world:X", "game:X", "stickers", "scene", "parent",
  "unlock"), parental gate, play-time limit. `MainActivity` / `MainViewController` only wire up the platform.
- `ui/Worlds.kt`: `GameId` (24 games), `World` (7 worlds), `FreeGames`, `GameContent`
  (demo/locked logic via `GameAccess`, seeded random for demos).
- `i18n/Strings.kt`: every phrase in English and Romanian.
- Monetisation: 7 free games (Easy/Medium; Hard needs the unlock; Balloons became a demo on 2026-11-27, 3 rounds: `DemoBalloonRounds`); other games are demos
  (`DemoRounds = 5`, or one full round). Animals: farm free, 4 wild animals open in the demo.
- Animals world: `data/Animals.kt` (28 animals), `ui/animals/AnimalsScreen.kt` (grid, big view,
  arrows, swipe, bottom strip), `audio/AnimalSoundPlayer.kt` (recordings in `res/raw/animal_*`,
  clip lengths, minimum 2 s, fade-out, synth fallback), `audio/AnimalSynth.kt` (snake hiss and
  fallback). Animals whose emoji the device can't draw are hidden (donkey 🫏 needs Android 14).
- Pacing: games move on (next round, demo end) with `speaker.waitUntilSaid(progress)` (`ui/components/Pacing.kt`),
  never a fixed delay: it waits for the voice to finish and for a new sticker's reward. The story's `ctx.next` waits
  for the sticker too. During that wait a ➡️ in the top bar, in the difficulty picker's place (`SkipButton`, `PacingGate`; never over the game), stops the voice and moves on
  (games only, not the story).
- Tracing: `ui/draw/DrawScreen.kt` + `ui/draw/StrokeOrder.kt` (numbered strokes with arrows and a
  moving guide dot; coordinates relative to each glyph's outline; diacritics placed on the
  mark's own outline).
- Sounds: credits in `docs/sound-credits.md` and `SoundCredits` in `ui/parent/Licenses.kt`;
  tools and rules in `tools/sounds/README.md`.

## Hupi's Adventure (story mode), added 2026-11-16
- Package `story/`: `Curriculum.kt` (7 chapters × 9 scenes: 8 lessons and a show; what each lesson teaches per level, scene steps; `Treasures`),
  `Quests.kt` (questions per item), `ScenePlayer.kt` (plays steps: narrate, hatch, meet, ask together/alone,
  teach Hupi, catch, trace, show, reward, diploma), `Hupi.kt` (owl drawn in code, grows with 7 items),
  `StoryMapScreen.kt` (map + age picker), `StoryHouseScreen.kt` (shelves), `StoryProgress.kt` (progress and the
  learning tracker: learned = right on the first try on 3 different days; due items come back for review).
- Texts: `i18n/StoryStrings.kt` (EN + RO). Free without the unlock (since 2026-11-27): the adventure's whole first chapter
  (`FreeAdventureScenes` = 9: hatch, 8 lessons with the magpie, the show), then the paywall line; the rest needs the unlock.
- World paths ("Learn with Hupi" banner in each world except Animals): `Paths` in `Curriculum.kt`, `PathMapScreen.kt`,
  routes "path:Letters" and "path:Letters/15". Same scenes as the chapter, without the magpie plot and without Hupi
  growing up; scenes done in the adventure count in the path
  (`StoryProgress.chapterDone`), but a path doesn't move the adventure on; the learning tracker is shared. Free: the first 5 lessons of
  every path (`FreePathLessons`).
- Without the unlock, ⭐⭐⭐ Hard is locked in every game (free games and demos). The tracing demo offers only the
  first 2 letters/numbers (`DemoTraceItems` in `DrawScreen`); ➡️ past them ends the demo.
- Parent chooses the child's age (map banner behind the gate, or grown-ups' corner) → sets the level; the level
  can still be changed at any time from the top bar. No automatic pause (the parent decides when to stop).
- Tracing (`ui/draw/TracePad.kt`) checks strokes: Easy wide/65%, Medium 80%, Hard narrow/85% in order and direction.
- Debug-only test helpers: `adb shell am start -n com.cojocari.alphabet/.MainActivity --es route story:30 --ei step 5`
  opens any screen/scene step; logcat tag `StoryTest` prints each question's right answer.
- In a scene, tapping Hupi (or the 🔊 badge on him) repeats the current step's instruction (`ctx.setPrompt` in each
  step; `Speaker.awaitQuiet` keeps narration steps from moving on while it repeats).
- Store screenshots: `branding/screenshots/{ro,en}/{phone,tablet}-1..8.jpg`. Made on the tablet with demo progress
  written to `shared_prefs` via `adb exec-in run-as` (back up the real files first, restore after), phone size via
  `adb shell wm size 1080x2400` + `wm density 420` (always `wm size reset` / `wm density reset` after), then framed
  with captions in HTML and rendered by headless Edge. `ui/components/FitText.kt` shrinks titles that don't fit on phones.

## State on 2026-11-16 and next steps
Latest tag: **v4.0** (versionCode 6); version 4.1 (versionCode 7) adds tap-Hupi-to-repeat, phone title fit and
the store screenshots. Earlier in v4.0: Animals world, real sounds, stroke arrows, the tracing fix by level,
Hupi's Adventure (story mode, tested on the tablet: map, hatch, all step types, show, growing up, diploma,
warm-up, house, age picker) and a "Learn with Hupi" story path in every world except Animals.

**v4.2 (versionCode 8) and v4.3 (versionCode 9, English name Hupi the Owl), 2026-11-25:** branch `ios` merged into `develop` (everything below is in it). The iOS workflow
builds on pushes to `develop` and `ios`. Not yet uploaded to either store.
**v4.4 (versionCode 10)** and **v4.5 (versionCode 11), 2026-11-27:** free/demo rules (below), App Store wording on
iPhone, smoother balloons, games wait for speech to finish. v4.6 (versionCode 12) adds the reviewer code and was sent to Google Play review on 2026-11-27, but buying didn't
work in it: with `enableAutoServiceReconnection` the billing client is often already connected when
`PlayBilling.connect()` runs, and connect() returned without loading the product ("Google Play isn't reachable").
**v4.8 (versionCode 14), 2026-11-28** loads the product in that case and retries on the Unlock tap; a test purchase
on the tablet worked (4.7, versionCode 13, was the internal test build with logs). v4.8 replaces 4.6 in production
and is the first App Store version too (`docs/app-store-listing.md`).
**App Store, 2026-12-02:** business setup done (Paid Apps Agreement, bank, W-8BEN-E with the 10% treaty rate, DSA,
DAC7 all Active); 4.8 (build 14.1) + `unlock_all` submitted. Apple answered "2.1 Information Needed": a screen
recording on a device and longer review notes (the text is in `docs/app-store-listing.md`). A Screen Time setting
("In-app Purchases: Don't Allow") made the owner's test say "App Store isn't reachable"; since then `AppStoreBilling`
asks Apple again with growing pauses, opens the sheet when the product arrives after a tap, and shows a Screen Time
message (`BuyProblem.Blocked`). That fix is not in build 14.1; it ships with the next iOS build.
**v5.0 (versionCode 15, tagged, never uploaded) and v5.1 (versionCode 16, the release), 2026-12-11:** the felt redesign, the Cartesia Miruna Romanian voice (faster, longer animal
sounds, sums ask first) and the Screen Time purchase fix. New store graphics in the felt look (screenshots for Play
and the App Store, feature graphics); release notes in `docs/store-listing.md`. The iOS build for the App Store is
started by hand on Codemagic (`docs/ios.md`).
The beige Hupi with button eyes and the knitted red scarf stays (Muse's brown-owl set of 2026-12-11 was a mistake,
not a redesign). After the v5.0 tag, Muse's `hupi-characters-clean.zip` replaced hupi/fox/bunny/hedgehog (same
sizes, cleaner edges; the whitish photo floor under the feet is still mostly there) and added `icon-panda` (🐼 now
felt, e.g. in the sticker album). In v5.1 (5.0 was tagged before it; the store release is 5.1).
**v5.2 (versionCode 17), 2026-12-29:** home screen redesign (design A1: calm linen, big Hupi, felt world buttons,
no scene background) and the new Experiments world (8 interactive science experiments for ages 2–6, all free, no
story mode, no difficulty levels): Mix Colors, Float or Sink, Magnets, Shadows, Hot & Cold, Sounds, Growing,
Day & Night. Withdrawn from review on 2026-12-29, never released. **Those 8 mini-games are gone from the code after 5.2** (next section).

## 2026-12-29, branch `home-experiments`: 50 real experiments to do at home (released as v5.3, versionCode 19; 18 had labels over the stitching on the home screen and was never released)
- The owner's call: the Experiments world is a list of **real experiments for the kitchen table** (salt lava lamp, volcano,
  magic milk…), not mini-games. **Text only, no voice** (never call `speaker` there), in its own bright flat cartoon style, not felt.
- `ui/experiments/Experiments.kt`: `Exp` (50, in screen order; the first `FreeExperiments` = 10 are free, the rest open with
  `unlock_all`) and what each one needs. Texts in `ExperimentsEn.kt` / `ExperimentsRo.kt`: title, 2-4 steps, wow, why and
  **its own warning (`care`), shown on every page**. `ExperimentsTest` fails if one is missing.
- The moving pictures are drawn in code (`ExperimentScenes*.kt`, helpers in `ExperimentArt.kt` / `ExperimentThings.kt`): each
  is a function of the step and how far the step is (0..1), on a 1000x1000 stage with the table at 860. No video, no library.
- Pages: 0 = what you need, 1..n = steps, n+1 = Wow. Debug route: `--es route exp:LavaLamp --ei step 2`.
- Nobody has tried the 50 experiments by hand yet. Store texts, screenshots (grid and lava lamp as 2 and 3) and
  reels changed for v5.3; the experiments are text only, so the texts say the games and the story are spoken, not everything.

## 2026-11-22, iOS port (merged into `develop` in v4.2)
- iOS port (Kotlin Multiplatform, see `docs/ios.md`). GitHub Actions builds it, takes simulator screenshots
  (`ci-screenshots` branch) and an unsigned Release `.ipa` for Sideloadly (attached to each run under Artifacts; also on the `ci-ipa` branch while it is under 95 MB, GitHub's branch limit is 100 MB per file). Launch arguments
  `-route story:30 -step 5` open any screen in debug builds, like the adb helpers.
- Romanian alphabet teaches only the 26 base letters (Ă, Â, Î, Ș, Ț removed from `RomanianAlphabet`; words keep
  them; `RomanianDiacriticNames` names them when spelling; old saved letters ignored via `belongsTo`).
- Story: Meet no longer says Hupi's wrong guess and moves on after 3 s; next question 1.5 s after a right answer;
  the story waits at most 1.8 s for an animal sound; Easy: hint after 1 mistake, and one Hupi game per lesson
  (Catch on even scenes, Teach on odd); `hupiCheers` after one own right answer in three.
- Tracing game (`DrawScreen`): two rounds per letter; round 2 is `TracePad(dotted = true)` (no outline, dots with
  arrowheads). Story trace step unchanged.
- Planning board: Trello "Clever Owl / Bufnița Isteață" (private, the owner's Momentum workspace).

## 2026-11-24, branch `ios`: recorded voice and phone layout
- Recorded voice (`tools/voice/README.md`): every sentence pre-recorded with Azure AI Speech (free F0 tier) as
  `app/src/androidMain/assets/voice/<lang>/<hash>.mp3`; EN `en-US-AnaNeural`, RO `ro-RO-Ioana:MAI-Voice-2.1`.
  `audio/RecordedSpeaker.kt` plays them sentence by sentence, device TTS for anything missing (debug logcat
  `VoiceMiss`). `VoiceCatalogTest` lists all sentences (`tools/voice/catalog-*.tsv`); `tools/voice/generate.sh`
  records the missing ones. Key file `~/azure-speech.txt`, outside the repo, never committed.
- Voice fixes (2026-11-24/25): `generate.sh` reads lone English capitals as letters (`say-as`), spells the Romanian
  letter "ce" phonetically, records sentences in `tools/voice/slow.txt` 20% slower, then runs `tools/voice/trim.sh`
  (cuts the voices' silent tails). The app pauses 120 ms between sentences, 450 ms after a question. Ioana (MAI) gives
  a different take each time: to fix one clip, delete it and run `generate.sh ro` again, or record a few takes and
  let the owner choose. Azure speech-to-text (same key, `transcriptions:transcribe`, accepts MP3) helps find bad takes,
  but it is unreliable on one- or two-word clips: let the owner listen. Ioana drops a final "e" at the end of a
  question ("Cât face?" came out "Cât faș?"): `generate.sh` writes it "fa-ce" (owner chose that take, 2026-12-10).
- **Romanian voice is Cartesia Miruna since 2026-12-11** (childish, slower; Pro plan, commercial licence; made by Muse
  from `tools/voice/recording/hupi-voice-ro-for-muse.json`, all 2,742 clips replaced, 128 kbps mono, no tails to trim).
  The maths question is now "… Cât fac?" (was "Cât face?"). `generate.sh ro` would fill gaps with Azure Ioana, a
  different voice: for a new Romanian sentence use `tools/voice/cartesia.sh` (Miruna, Muse's settings; key in
  `~/cartesia-key.txt`, never committed; ffmpeg installed with winget 2026-12-11).
  All Romanian clips re-encoded to 64 kbps mono (49 MB, APK 90 MB). Counting lines to 5, 6, 9, 10, 12, 13, 16 slowed
  with atempo 0.75; counts to 14, 17, 18, 19, 20 recorded again with `cartesia.sh` at speed 0.6, because Miruna
  skipped "cincisprezece" in the long counts. Speech-to-text can't judge these counts (it garbles Ioana's too), so
  the owner listens: every take is in `Downloads\hupi-counting-takes` (`…-IN-APP.mp3` is the one in the app).
  Later on 2026-12-11, approved by the owner after an A/B page: the sums ask first ("Cât fac trei plus doi?", one
  clip per sum, 380 recorded with `cartesia.sh`; English unchanged); every Romanian clip 10% faster (atempo 1.1),
  the greeting "Bună! / Ce vrei să învățăm azi?" 20%, except the counting lines ("Unu, doi…") and the 28 animal
  lines; those were recorded again with Cartesia's speed tag on the sound only, so the voice drags it out:
  `SAY='Vaca face <speed ratio="0.6"/> muuuuuuu!'` (spelling with extra letters alone did not make clips longer).
  A speed-up of new clips is not automatic: record at 0.85, then `atempo=1.1` (see `tools/voice/README.md`).
- Phones: an iPhone 17 Pro is 402 dp wide. `isCompactWidth()` (< 480 dp) gives smaller top-bar buttons, `TopBar` is a
  `FlowRow` (wraps instead of overflowing), `ScaleToFit` shrinks wide content (sums, age pickers), the counting field
  sizes its things to the width. Check new screens on the emulator with `wm size 1206x2622` + `wm density 480`.

## 2026-11-24, branch `ios`: longer story
- Chapters have 8 lessons + the show (`ScenesPerChapter = 9`, 63 scenes). Saved progress from the old 7-scene
  chapters moves to the same lesson (`StoryProgress.migrate`, key `perChapter`).
- Every level learns all 10 colours (chapter 1; Medium/Hard also the 6 shapes) and all 26 letters (chapters 3–4,
  16 lessons). Writing alternates numbers and letters. `CurriculumTest` checks the coverage.
- Each lesson ends with a treasure chest (tap to open, `TreasureChest` in `story/StoryArt.kt`); the 56 treasures
  (`Treasures`) fill a shelf in Hupi's house and mark finished stops on the map. Owned = scene done, no new storage.
- Once a chapter (lesson 4, `MagpieLesson`) the magpie (`Magpie`, drawn in code) flies around with something shiny:
  tap her 2–4 times (by level) and she drops it. Not in world paths. She also appears in her narrations.
- Friends' requests vary by lesson (`friendAsk(chapter, lesson, friend)`, four per chapter); the voice catalogue
  takes them from the real lessons. The show's reward: the chapter's friends dance and confetti repeats.

To do / to check with the owner:
1. Owner to play the story with a child and report pace, humour and difficulty.
2. Owner to listen to all animal sounds and check the tracing arrows on letters like a, g, 5, 8.
3. Owner to listen to the recorded voice (Ana / Miruna) in both languages.
4. Release: store screenshots (now with the story), TMview trademark check, then
   `docs/release-checklist.md`.

## Website (2026-11-25)
The app's pages are on the company site: https://cojocarisoft.com/hupi/ (support URL) and
https://cojocarisoft.com/hupi/privacy.html (privacy URL for both stores). Source and publishing:
`C:\Users\Adrian\cojocari-soft\` (`SITE.md`), not this repo. If the app's data handling changes, update that
policy too.

## English name: Hupi the Owl (2026-11-25)
The English brand is **Hupi the Owl** (store title "Hupi the Owl: ABC & 123 Kids"), no longer "Clever Owl": a UK
mark "CLEVER OWL" (UK00003431898, Indeglas Limited) covers education and entertainment services in class 41.
Romanian stays **Bufnița Isteață**. Don't bring "Clever Owl" back into the app, store texts or website. (The
package `com.cojocari.alphabet` and the Trello board's name are unchanged.)

## Felt & stitching design (2026-12-10, via Muse)
Adrian chose a handmade **felt & stitching** look over glossier concepts: felt-cut
characters with button eyes and a knitted red scarf, dashed stitch borders,
embroidered-style titles, cream linen background, animal friends (fox, bunny,
hedgehog). Cute, calm, human touch — not glossy AI. Full plan: `docs/felt-design.md`.
Design system lives in `ui/components/Felt.kt` (palette, linen texture, stitched
borders, drawn `FeltHupi`/friends with bob + blink), all drawn in Compose, no
image assets. Applied to home, world pages, top bar, difficulty picker, star
counter, answer tiles, prompt card and the skip button; story screens still use
the older drawn art and can be migrated screen by screen.
Design rules for ages 2–6: strong contrast (saturated felt on light linen, dark
stitched outlines, avoid all-beige screens), huge well-spaced touch targets,
game screens simple with one clear focus, clear rounded font for learning
content (embroidery style only for titles/buttons), gentle animations (squish,
bob, blink, wobble — no buzzers/red X), play-test button eyes with a real child.
Work split: **Muse = design** (felt system, screens, animations, original felt
sounds), **Claude = audio/voice, game logic, story, billing, releases** and
checking Muse's changes compile. Coordination is through this repo (this file,
`docs/felt-design.md`, commit messages); Adrian approves pushes and tests.
Muse pushed this redesign **uncompiled** (it cannot build here) for Adrian to
test on his PC — please fix any compile errors and note them here.
**Felt image assets (2026-12-10):** the code-drawn felt didn't look like felt, so Muse made real felt images
(Hupi with ear tufts, fox, bunny, hedgehog, home scene tall + wide, linen, speech bubble, patches, apple, star; WebP) in
`app/src/commonMain/composeResources/drawable/`, read with `Res.drawable.*` (package `com.cojocari.alphabet.resources`,
`compose.components.resources`). Table and wiring rules in `docs/felt-design.md`. b71b810 compiled as pushed; Claude
made `LinenBackground` draw its dots once (`drawWithCache` + own layer) instead of every frame.
Asset pack v3: 8 felt icons (`drawable/icon-*.webp`) and 7 original felt UI sounds (`composeResources/files/sounds/*.wav`,
not in `res/raw`: shared with iOS, hyphenated names), both not wired yet (`docs/felt-design.md`).
Emoji → felt picture: `feltIconForEmoji` in `ui/components/FeltIcons.kt`; `FeltPicture` and answer tiles
(`ChoiceTile`, when the tile's text is an emoji with a felt picture) use it. 2026-12-11: 17 of Muse's new pictures
added (gem and pizza had a stray piece of another picture, erased). Muse's redo (redo4): cake, milk (see-through holes
filled) and bus are in; the panda is still torn at the top right and stays a phone emoji until it's redone.
