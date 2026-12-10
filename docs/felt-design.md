# Hupi — Felt & Stitching redesign: coordination plan

Date: 2026-12-10
Decision (Adrian): Felt & stitching design direction. Handmade felt characters
(button eyes, knitted red scarf), stitched edges, embroidered titles, cream
linen background, animal friends (fox, bunny, hedgehog). Cute, calm, human
touch — not glossy AI. Age group 2–6.

## Design rules (age 2–6)
- Strong contrast: linen background stays light, but buttons/answers/characters
  use saturated colours with darker stitched outlines. Avoid all-beige screens.
- Game screens simple: one clear focus, decoration at edges, subtle texture.
- Huge, well-spaced touch targets; pillow-squish press feedback.
- Learning content (letters/numbers) in a clear rounded font; embroidery
  style only for titles and buttons.
- Button eyes big, shiny, friendly. Play-test with a real child.
- Animations soft and slow: bobbing/breathing, blinking, squish on tap,
  hop/flap on correct, gentle wobble on wrong (no buzzer, no red X),
  story path stitches itself forward, felt confetti on reward.
- Sound direction Adrian liked: soft music-box feel, felt poofs, wooden pops.
  Recreate as original sounds (do not ship AI-video audio).

## Work split
### Muse (design + assets + home first)
1. Felt design system in Compose: linen background, stitched-edge shapes
   (dashed stitch borders), pillow buttons, palette, rounded font.
2. Character assets: Hupi poses + fox/bunny/hedgehog, felt style.
3. Home screen rebuild with idle animations (bob, blink, squish).
4. Then world page, game chrome (PickGame), story map, reward screen.
5. Original felt-style sound effects set.

### Claude (existing codebase owner)
1. Audio/voice fixes (Adrian deferred these to himself/Claude): Romanian
   "Cât fac?" question, voice regeneration on a paid/commercial tier.
2. Game logic, story content, curriculum, billing, release builds.
3. Review Muse's design changes for compile/runtime issues on Adrian's PC
   (Muse cannot compile here; Adrian builds).
4. Keep CLAUDE.md updated with design decisions so both agents share context.

### Shared rules
- Work on `develop`; commit/push only when Adrian asks; versions only when
  Adrian names one (per CLAUDE.md).
- Coordination happens through the repo: CLAUDE.md + this plan + commit
  messages + PR descriptions. No direct Muse↔Claude channel; Adrian relays
  anything urgent.
- One screen at a time; Adrian tries it on his phone before rolling further.
- Do not touch audio/Romanian strings in design work (voice clips depend on
  exact sentences).

## First milestone
Felt home screen: linen background, Hupi + friends, greeting bubble,
big stitched adventure button, world pillow buttons, idle animations,
squish on tap. Adrian builds and tests, then decide next screen.

## Status (2026-12-10)
Implemented by Muse (uncompiled, Adrian to test): felt design system in
`ui/components/Felt.kt`, linen app background, felt home/world screens, top bar,
difficulty picker, star counter, answer tiles, prompt card, skip button.
Not yet migrated: story map/scenes, sticker album, parents' corner, paywall,
rest screen, and the individual game screens beyond the shared PickGame chrome.
Sound: recreate the liked music-box/felt feel as original sounds; do not ship
AI-video audio.

## Felt image assets (2026-12-10)
The code-drawn felt (commit b71b810) didn't look like felt, so the design now uses real felt images
made by Muse. **Target look:** Adrian's three approved mockups (game screen, story map, reward screen)
plus the felt home scene.

Assets are in `app/src/commonMain/composeResources/drawable/` (Compose Multiplatform resources, shared
by Android and iOS). Use them via `painterResource(Res.drawable.<name>)`, importing
`com.cojocari.alphabet.resources.Res` and the accessor, e.g. `com.cojocari.alphabet.resources.hupi`.
Hyphens in file names become underscores:

| File | Accessor | Size | Use |
|---|---|---|---|
| hupi.webp | `hupi` | 855×900 | Hupi WITH ear tufts (final), transparent |
| fox.webp, bunny.webp, hedgehog.webp | `fox`, `bunny`, `hedgehog` | ~550–680 wide | friends, transparent |
| scene-home.webp | `scene_home` | 1120×2240 | home background when the screen is taller than wide (felt landscape, empty meadow in the middle) |
| scene-home-wide.webp | `scene_home_wide` | 1920×1280 | home background when the screen is wider than tall |
| linen.webp | `linen` | 1024×1024 | plain linen background for game screens |
| speech-bubble.webp | `speech_bubble` | 900×776 | blank bubble, live text on top |
| patch-orange.webp | `patch_orange` | 848×591 | wide button patch, live text on top |
| patch-square.webp | `patch_square` | 574×600 | answer/world patch; recolour with a `ColorFilter`/tint |
| apple.webp | `apple` | 450×500 | counting item |
| star.webp | `star` | 600×591 | star counter / reward |

Rules for wiring them:
- **Text stays live** over the patches and the bubble (Romanian + English, recorded voice matches the
  exact strings): never bake words into images.
- Keep the bob / blink / squish animations and Hupi's grown-up stage and scarf logic (the story banner
  showed the grown Hupi before b71b810).
- Home: `scene_home` (portrait, 1:2) when the screen is taller than wide, `scene_home_wide` (3:2) when it is
  wider than tall (landscape tablets, iPad), so neither is badly cropped.
- `linen` should be drawn once as a tiled/cropped background behind screens, not redrawn every frame.
- All images are WebP (1.6 MB in total, was 6.3 MB as PNG/JPG). Keep new ones WebP too.
- After renaming or deleting images, run `./gradlew clean` (or delete `app/build/generated/assets`): the copy
  step adds new files to the APK but doesn't remove old ones, so stale images would ship in a local build.

**Next:** Muse wires the UI (home scene, game chrome, story map, reward). Claude checks it compiles.

## Asset wiring (2026-12-10, Muse, uncompiled — Adrian/Claude to build)
- `Felt.kt`: `LinenBackground` is now the real linen photo (static image, own layer);
  new `FeltSceneBackground`, `FeltPatchImage` (patch + colour wash), `FeltSpeechBubble`,
  `FeltStar`; `FeltHupi/FeltFox/FeltBunny/FeltHedgehog` are the real felt images, bobbing
  (image characters can't blink — bob only).
- Home: felt scene full-bleed (Crop, top-anchored for landscape), greeting in the speech
  bubble (live `t.greet(...)` text), story banner on the orange patch with felt friends;
  felt Hupi there grows with story stage and a badge shows the chosen scarf colour
  (photo scarf stays red). World tiles and world-page game tiles use the square patch
  washed with the world colour. Path banner on the orange patch.
- Game: prompt inside the speech bubble (`PickGame`), answer tiles are felt patches
  washed with their colour (`ChoiceTile`), star counter uses the felt star.
- Story map: linen background, stitched chapter headers, finished stops on the felt
  star; the next-stop Hupi is still the drawn stage/scarf Hupi (personalisation kept).
- Reward: new-sticker overlay shows the sticker on the big felt star with Hupi and
  friends celebrating.
- Not done: story scenes/house, sticker album/scene, parents, paywall, rest screen,
  individual games beyond PickGame/ChoiceTile chrome, apple counting items (games use
  emoji prompts), round felt buttons, embroidered font.

## Asset pack v3 (2026-12-10)
In `develop`: the WebP images and the wide home scene (above, same files as v3's `webp/`), plus:
- **Icons** (not wired yet; Muse replaces emoji with them): `drawable/icon-book`, `icon-pencil`, `icon-shapes`,
  `icon-paw`, `icon-apple`, `icon-star`, `icon-music`, `icon-palette` (.webp, transparent) →
  `Res.drawable.icon_book` etc.
- **Felt sounds** (not wired yet; Muse wires playback): `composeResources/files/sounds/` → `music-box-loop.wav`
  (15.2 s loop), `poof` (0.35 s), `pop` (0.18 s), `success` (1.6 s), `try-again` (1.0 s), `stitch-zip` (0.4 s),
  `sparkle` (1.0 s); 16-bit mono 44.1 kHz WAV. Original synthesized sounds made by Muse to recreate the felt
  video's feeling; the AI video soundtrack is **not** used.
  - Why there and not `androidMain/res/raw` (where the animal recordings are): Android resource names can't
    contain hyphens, `res/raw` is Android-only (iOS would need another copy step in
    `iosApp/scripts/prepare-resources.sh`), and Compose resources reach both platforms unchanged.
  - Playing them: `Res.getUri("files/sounds/pop.wav")` gives a path on both platforms. Android: the files are
    stored uncompressed in the APK under `assets/composeResources/com.cojocari.alphabet.resources/files/sounds/`,
    so `SoundPool.load(assets.openFd(...))` works (SoundPool for the short effects, MediaPlayer for the loop).
    iOS: `AVAudioPlayer` with the URL (iOS plays WAV natively). That's a small platform interface like
    `AnimalSoundPlayer`.
  - Respect the existing sound settings and keep effects quieter than the voice; the voice must never be cut
    off or drowned by the music box. Ask Adrian before turning the music loop on by default.
- Total compose resources: 3.5 MB (the music loop is 1.3 MB of that; it could become a ~150 KB AAC/OGG later).

**Next (Muse):** landscape home layout with `scene_home_wide`, felt icons replacing emoji, sound wiring.

## Landscape, icons, sounds (2026-12-10, Muse, uncompiled — Adrian/Claude to build)
- Home landscape: `FeltSceneBackground(wide)` uses `scene_home_wide` when wider than
  tall; greeting bubble sits left with Hupi and friends beside it. Portrait unchanged.
- Felt icons replace emoji on world tiles/headers (book/pencil/apple/palette/paw) and
  game tiles where one clearly fits (incl. shapes/star); Letters/Numbers keep ABC/123
  + mascot emoji, content emoji (animals, letters, prompts) untouched. `icon_music`
  not used yet (no music world).
- Felt sounds wired as files: new `audio/FeltSounds.kt` interface +
  `rememberFeltSounds(enabled)` expect/actual (Android SoundPool from APK assets,
  iOS AVAudioPlayer via `Res.getUri`), provided in `App.kt` with
  `progress.soundEffects`. Poof on every `bouncyClick` squish, pop on world/game
  tile taps, success/try-again in PickGame (replacing synth there), sparkle on the
  new-sticker reward, stitch-zip on the story NextArrow. Effects quieter than voice,
  never stop/delay it. **Music-box loop deliberately not wired** — ask Adrian before
  background music by default (above). Other games still use synth Sfx for now.

## Music-box loop (2026-12-10, Muse, uncompiled — Adrian/Claude to build)
- Adrian delegated the call: music ON by default, but only on home + story map
  (calm menu contexts), volume 0.22, stops in games and story scenes, respects
  the existing parent sound-effects setting (`progress.soundEffects`; no separate
  music toggle exists, none added). `FeltSounds.music(on)` + `FeltMusic(enabled)`
  composable (DisposableEffect start/stop, no duplicates on recomposition);
  Android MediaPlayer looping from APK assets, iOS AVAudioPlayer numberOfLoops=-1.
- No voice ducking: stopping outside menus is the rule; greeting voice on home
  plays over quiet music. Ducking can be added later if Adrian finds it busy.

## Build check, Adrian's tweaks, full icon pack and new app icon (2026-12-10, Claude)
- Muse's 33319b5/441a5f5 needed one fix (c7d795c): `sounds/*.wav` in a KDoc opened a nested comment and
  hid all of `FeltSounds.kt`. Android music box: starts only once the MediaPlayer is prepared, and pauses
  while the app is in the background.
- Adrian (406f748): balloons ~25% faster; the ➡️ skip button moved into the `TopBar` in the difficulty
  picker's place (it covered answers in the bottom-right corner); felt sounds ~30% quieter (music 0.15).
- **Icons for every game and letter picture** in `composeResources/drawable/` (not wired yet):
  - 25 game/UI icons: `icon-abacus, add, animals-all, back, balloon, bee, block, compare, count, cow, find,
    gear, gift, home, lion, memory, paint, rainbow, read-picture, speaker, spell, subtract, trace-big,
    trace-small, which-word` → `Res.drawable.icon_abacus` etc.
  - 56 letter-picture and animal icons: `icon-banana … icon-zebra`, including `icon-bunny-pic`,
    `icon-lion-pic`, `icon-house-pic`, `icon-rainbow-pic`, `icon-cow-full` (names differ from the game icons).
  - Known flaws to redo later (Muse): `icon-cloud` almost invisible, `icon-toy` looks like a bear.
  - Compose resources now 5.9 MB (images 4.5 MB WebP, sounds 1.4 MB WAV).
- **App icon** (felt Hupi with a book and ABC blocks, approved by Adrian). Source and scripts in
  `branding/felt-icon/`: `logo-master-1024.png` is Muse's master; it has rounded white corners, which
  the stores and launchers don't want (they round the corners themselves), so:
  - `make-icons.ps1` fills the corners with felt and trims the pale rim → full-square
    `iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/icon-1024.png` (Xcode makes the other sizes, so
    Muse's 180/167/152/120 files aren't needed) and `branding/icon-512.png` (Google Play listing icon:
    upload it in Play Console → Store listing).
  - `make-adaptive.ps1` → Android adaptive icon: `res/drawable-xxxhdpi/ic_launcher_foreground.png` (the whole
    logo at 64 of 108 dp, edges faded) on a solid felt green (`res/drawable/ic_launcher_background.xml`,
    `#909C81`). Muse's full-bleed foreground would have lost Hupi's ears and the ABC blocks: launchers only
    show the middle 72 dp, as a circle or rounded square.
  - Still the old owl: `branding/product-icon*.png` (App Store in-app purchase image), the feature graphics
    and the store screenshots. Redo them once the redesign is finished.

**Next (Muse):** every mini-game tile to its icon, letter cards / First Letter to the felt pictures,
animals to felt animals, home/gear/gift/speaker/back buttons to felt versions, Letters mascot to the felt bee.

## Icon wiring + greeting redesign (2026-12-10, Muse, uncompiled)
- Every mini-game tile has a unique felt icon (Add=apple+apple, Subtract=faded
  apple, Compare=balance scale, HowMany=count stars, FindNumber=speaker,
  TraceUpper/Lower=trace-big/small, AnimalsFarm/Wild/All=cow/lion/group, …);
  world tiles: Letters=bee, Numbers=abacus, Math=add (no shared plain apple).
- New `ui/components/FeltIcons.kt`: emoji→felt and animal-key→felt maps plus
  `FeltPicture`/`FeltAnimalPicture` with emoji fallback. Unmapped on purpose:
  cloud (icon-cloud invisible), toy (looks like bear), yo-yo (no icon yet).
- Letter cards + First Letter prompt show felt pictures; animals grid/detail/
  strip show felt animals (donkey no longer filtered out — it has a felt icon).
- RoundButton renders felt speaker/back/home (forward = back flipped), so all
  speaker/back/home/next buttons upgraded everywhere; home gift/gear/star felt.
- Home greeting redesigned (Adrian: looked odd/style-less): bigger speech
  bubble, hello big in ink on line one, question smaller in sky beneath, felt
  star accents, centred. Same t.greet words/voice, presentation split only.

## Build check and redone icons (2026-12-10, Claude)
- a2869db needed one fix: `AnimalsScreen` read `maxWidth`/`maxHeight` inside a `Column` within
  `BoxWithConstraints`, which Compose's scope rules don't allow; the picture size is now read next to `emojiSize`.
- Redone icons approved by Adrian (Muse): `icon-cloud` (pale blue felt cloud, was invisible white on white),
  `icon-toy` (sitting teddy with a red bow, the old one looked like the bear) and the new `icon-yoyo`
  (`Res.drawable.icon_yoyo`). Not mapped yet: cloud, toy and yo-yo still show their emoji until Muse maps
  them in `FeltIcons.kt`.

## Muse round after 9e71f11: cloud/toy/yo-yo + sticker album/scene + rest
- FeltIcons.kt: cloud, toy and yo-yo now map to the redone felt icons
  (icon_cloud, icon_toy, icon_yoyo); no letter picture falls back to emoji
  for those three any more.
- Sticker album (StickersScreen): linen background, earned stickers on cream
  felt patches with rotating stitched ring colours and felt pictures, locked
  stickers stay dim with "?", star progress uses felt stars, gift and scene
  buttons felt. Reward overlay sticker is a felt picture, emoji line replaced
  by felt stars. Behaviour, timing, voice and clicks unchanged.
- Sticker scene (StickerSceneScreen): linen background, stitched frame around
  the picture, felt scene-picker pictures (flower, whale, rocket), placed
  stickers and tray stickers are felt pictures (drag, bin and saving
  unchanged), tray buttons cream with stitched ring. Bin keeps its emoji
  (no felt bin icon yet); painted meadow/sea/space backgrounds unchanged.
- Rest screen (RestOverlay): felt moon and stars, breathing felt Hupi instead
  of owl/sleepy emoji, stitched ring on the grown-ups pill. Night gradient,
  tap-blocking, voice and parental-gate route unchanged.
- Not done: story scenes and Hupi's house, grown-ups corner, paywall, games
  beyond PickGame chrome (tracing, balloons, memory, counting, spelling,
  quiz), felt bin icon.

## Muse round after 106abcd: home greeting + tiles fix
- Greeting: speech bubble is now drawn in Compose (FeltSpeechBubble in
  Felt.kt: cream rounded shape, stitched border, tail pointing down-right
  toward Hupi beside it), never the stretched photo. Bubble sizes to its
  text. Typography designed: hello large, ink-brown, extra-bold, slight
  letter spacing; question smaller sky-blue beneath; generous line height
  and padding inside the bubble; stars removed from the text. Same t.greet
  words and voice. Portrait: bubble + Hupi side by side. Landscape: bubble
  (max 560dp) + friends; short landscape phones (under 560dp tall) get
  smaller type and Hupi only, so controls stay reachable.
- The small top-bar Hupi is removed; tapping the big Hupi beside the
  greeting says the mascot line, as before.
- World tiles: one felt icon big in the middle, label beneath; duplicate
  emoji/glyph centre removed. Tiles opaque: solid world colour under the
  patch texture with a strong colour wash, stitched border.
- Adventure and path banners: solid felt colour + stitched border instead
  of the patch photo stretched sideways.
- No rounded font resource exists in the repo yet; typography uses weight,
  spacing and colour only. Adding Baloo 2 / Fredoka later would finish it.

## Muse round after 22730b2: greeting design 3 (Adrian's mockup pick)
- Home greeting has no speech bubble any more. The hello (first part of
  t.greet, with the child's name) is live text: each letter a different
  felt colour (coral, orange, sunshine, mint, sky, grape, rose cycle),
  extra-bold, alternating slight tilt and offset, soft shadow, centred.
  It shrinks for long names so it stays on one line. The question sits
  below in warm brown bold on a soft white cloud patch drawn in Compose
  (cream bumps over a stitched cream pill, sized by the text).
- Portrait and tablet: greeting centred at the top, Hupi and friends
  (fox, bunny, hedgehog) standing beneath; tapping Hupi still says the
  mascot line. Short landscape phones (under 560 dp tall): smaller type,
  greeting beside Hupi only, controls stay reachable.
- Same words and voice; Romanian line wraps inside the cloud patch.
  FeltSpeechBubble remains for game prompts. Opaque world tiles and
  solid adventure banner from the previous round unchanged.

## Greeting colour/shape refinement (2026-12-10)
Adrian liked greeting design 3 overall, not the colours/shape. Softened
letter palette to muted felt tones (dusty coral E2725B, apricot EE9B5F,
goldenrod D9A441 instead of washed-out sunshine, sage 7FB069, dusty blue
6FA8C9, lavender 9B8BD4, rose D97B9F), tilt reduced to 1.5 degrees with
cream halo copy behind each letter (felt cut-out feel). Question cloud
redrawn as one smooth organic cloud path (cream fill, dashed stitched
border following outline, soft offset shadow) instead of pill with bumps.
Layout, words, voice and responsive sizes unchanged.

## Greeting centred (2026-12-10)
Adrian asked for the greeting elements centred. The hello letters and the
question cloud now sit on the screen centre axis (same axis as the
adventure banner) in portrait phone, landscape phone and tablet:
greeting column is full-width/width-capped with CenterHorizontally in a
centred box, cloud centred under the hello, question text centred.
Previously phone portrait left-aligned the greeting beside Hupi, and
landscape/tablet centred the greeting-plus-friends group, leaving the
text left of centre. Hupi/friends now overlay the bottom end of the
greeting box (portrait Hupi 76 dp so he clears the centred hello and
stands in front of the cloud edge, not the text), so greeting height and
worlds fit are unchanged. Colours, cloud shape, words, voice and type
sizes from the colour/shape refinement unchanged.

## Real colours, Shapes and Colors tiles (2026-12-10)
Adrian: colours were hard to see. Greeting letters back to real vivid
colours (red E53935, orange FB8C00, deep yellow F9A825, green 2E9E4F,
blue 1E88E5, purple 7B1FA2, pink D81B60) with stronger cream halo and
shadow; centred layout unchanged. World tile colour wash 0.82 to 0.94
alpha and game tile cream wash 0.72 to 0.92, game tile labels now ink
for contrast, so tiles read saturated and opaque over the scene.
Shapes game tile: just the shapes drawn in Compose (red circle, blue
triangle, yellow square, white dashed stitch outlines), no extra logo
or glyph, same tile style as the others. Colors game tile: two objects
of clearly different real colours drawn in Compose (red apple with
green leaf, blue balloon), same tile style. Other games keep felt
icons; icon_shapes and icon_rainbow no longer used on tiles.

## Colours/Shapes minigames (2026-12-10, Adrian)
Choices are free forms, not square patches: Colours = saturated real-colour
circle with stitched outline and a felt animal/object of that colour in front
(no watercolour wash, no eyes); Shapes = the form itself (circle/square/
triangle/star/heart/diamond) in a real colour with white dashed stitch and
soft shadow, invisible tile keeps the tap target. Shape prompt eyes removed.
Logic, prompts, voice and difficulty unchanged.


## Round: colours/shapes polish + repeat button + cuter game tiles (Muse)
- Colours minigame: palette (aquarele) prompt icon removed; prompt area
  empty until solved, choices centred in the play area.
- Shapes minigame: question-mark prompt icon removed; shapes centred and
  crochet style (scalloped yarn-loop edge, layered dashed stitch rings,
  soft shadow, real colours, free forms not in squares).
- Minigame repeat button: speaker/volume replaced by felt round button
  with a big question mark inside a circular arrow (RepeatQuestionButton
  in Common.kt), used in PickGame, Balloons, Spell and Quiz; same tap
  behaviour. Speaker kept outside minigames (letter cards, animals, story).
- World-page game tiles: icons much bigger, filling the tile on a soft
  cream circle with coloured ring, gentle bob/tilt; unique icon per game
  and real colours kept, no emoji.

## Colours/Shapes no table, realistic icons (Muse, 2026-12-10)
Adrian: remove the table/board from Colours and Shapes, centre choices in
the middle of the screen, shapes in the same felt style as Hupi/animals,
minigame logos more realistic. PickRound.noBoard: no prompt bubble/board,
choices centred full play area, solved example floats at top. Shape/colour
forms: puffy radial felt gradient, fibre flecks, highlight, soft shadow,
subtle crochet edge. Game tiles: felt icon larger, directly on the patch,
flat white circle removed.

## Felt toy shapes + grapes/hat/frog + tile style (Muse, 2026-12-10)
Claude added the 6 felt toy shapes (shape-circle/square/triangle/star/
heart/diamond), icon-grapes and icon-top-hat in 2609144; frog was already
in drawable. Wiring: FeltIcons maps frog/grapes/top-hat emoji to the felt
images, so Colours purple/green/black show felt, not phone emoji. Shapes
choices are the felt toy images, centred with no board; every choice in a
round gets the same real-colour tint (greyscale felt under a translucent
wash clipped to the toy alpha, tint varies per round) so fixed asset
colours cannot give the answer away and texture/stitching stay visible.
World tiles: Shapes = felt toy star + circle, Colors = felt rainbow +
grapes, same felt-photo style as Free Draw; flat Compose drawings removed.
Logic, prompts, voice and difficulty unchanged.


## Colours clarity + story minimap (2026-12-10, Muse)
- Colours minigame: choice discs are solid saturated real colours (ArtColors
  vivid: red E30613, orange FF7B00, yellow FFC400, green 00B140, blue 0066FF,
  purple 7B1FA2, pink FF2E88, brown 7B3F00, black 111111, white) with dark
  outline and white stitch ring; gradient/highlight/flecks removed, felt
  picture shrunk to 44% so colour dominates. Solved prompt shows same disc.
- Story minimap: vivid chapter patches, chapter icon as felt picture on cream
  circle, cream felt ribbon path with marching coloured stitch animation,
  done/next stops solid chapter colour with white border and felt star,
  stop faces as felt pictures, grown Hupi (stage + scarf preserved) hopping
  gently beside next stop. Music box, taps, pacing unchanged; no skip.

## One design everywhere: brief for Muse (2026-12-10, Adrian via Claude)
Adrian wants **the same felt design on every screen, with every animation updated too**.
The reference is what is on `develop` now (10c0d9d): the Colours and Shapes minigames and the
story's questions. They share one question screen and the felt pieces below.

### The building blocks (reuse them, don't redraw them per screen)
Paths are under `app/src/commonMain/kotlin/com/cojocari/alphabet/`.
- **Background:** `App.kt` already lays `LinenBackground` under every screen. A screen must not
  paint its own sky, gradient or white page over it.
- **Colours:** `FeltColors` (`ui/components/Felt.kt`), plus the vivid `ArtColors` for colour
  learning. No new ad-hoc pastels or gradients.
- **Cards, bubbles and panels:** cream felt (`FeltColors.Cream`) with `stitchedBorder`, or
  `FeltCard` and `FeltSpeechBubble`. **No `background(Color.White)` cards.**
- **Pictures:** always go through `FeltPicture(emoji, size)` or `FeltAnimalPicture(key, emoji, size)`
  (`ui/components/FeltIcons.kt`). Never a big `Text(emoji)`. If an emoji has no felt image yet,
  add the image to `composeResources/drawable/` and one line to `feltIconForEmoji`.
- **Buttons:** `RoundButton` (felt icons), and `RepeatQuestionButton` for listen-again.
- **Mascot and stars:** `FeltHupi`, `FeltStar`, `StarCounter`.
- **Questions:** every question screen uses `PickLayout` (`ui/games/PickGame.kt`): the prompt on the
  felt speech bubble, or `noBoard = true` for choices floating centred; big `ChoiceTile`s. For
  colours and shapes use `ColorChoiceForm` and `ShapeChoiceForm` (`ui/games/Rounds.kt`).
- **Listen again:** in minigames it's `ListenAgainRow` at the bottom centre. In the story, tapping
  Hupi (with his felt speaker badge) repeats the instruction; no other speaker button.
- **Touch:** `bouncyClick` (squish + felt poof) for everything tappable.

### Screens still in the old look (to do, roughly in order)
1. **Story leftovers:**
   - `story/Hupi.kt`: Hupi in the story is still the code-drawn owl. He needs to become the felt
     Hupi. He must still **grow** with one item per chapter: 0 a fluffy chick, then scarf (1),
     backpack (2), glasses (3), book (4), purse (5), pencil (6) and graduation cap (7). He must also
     keep his **moods** (Normal, Happy, Puzzled, Surprised, Sleepy) and his animations (breathing,
     blinking, flapping when happy, hopping when tapped).
     Suggestion: a felt Hupi base image plus 7 felt item overlays and a few mood faces or eyes,
     animated in Compose. The same Hupi then serves the map, scenes, show, house and diploma.
   - `Egg` (hatch scene, `story/Hupi.kt`): felt egg with felt cracks; keep the shake and 4 taps.
   - `Magpie` and `TreasureChest` (`story/StoryArt.kt`): felt magpie with the same flapping, and a
     felt chest with the same opening and glow.
   - `DiplomaStep` and `ShowOffStep` (`story/ScenePlaySteps.kt`): the diploma has a yellow gradient
     card; make it felt.
   - `PlaceBackground` (`story/ScenePlaySteps.kt`) is no longer used; delete it.
2. **Hupi's house** (`story/StoryHouseScreen.kt`): gradient page, gradient shelf and gradient learned
   badges. Make it felt shelves on the linen.
3. **World path map** (`story/PathMapScreen.kt`): sky gradient and gradient stops. Make it the same
   as the adventure map (`StoryMapScreen.kt`): stitch path, solid patches, felt stop pictures.
4. **Animals** (`ui/animals/AnimalsScreen.kt`): gradient banner, gradient big view, white cards.
5. **Memory** (`ui/games/MemoryScreen.kt`): gradient card backs; make them felt card backs.
6. **Balloons** (`ui/games/BalloonsScreen.kt`): felt balloons, a felt target badge and felt pops.
7. **Spelling** (`ui/games/SpellScreen.kt`): white letter slots; big emoji word picture.
8. **Letters** (`ui/letters/LettersScreen.kt`) and **Quiz** (`ui/quiz/QuizScreen.kt`): white cards.
9. **Tracing** (`ui/draw/DrawScreen.kt`, `ui/draw/TracePad.kt`): white pad; make it cream felt.
   Keep the stroke arrows, the guide dot and the checking exactly as they are.
10. **Free draw** (`ui/games/FreeDrawScreen.kt`): the canvas can stay plain paper, but its frame and
    tools should be felt.
11. **Sticker scene** (`ui/StickerSceneScreen.kt`): sky, sea and space gradients; felt scenery.
12. **Grown-ups' screens:** demo end (`ui/components/Demo.kt`), paywall (`ui/parent/PaywallScreen.kt`),
    grown-ups' corner (`ui/parent/ParentScreen.kt`) and rest (`ui/RestOverlay.kt`). These should look
    calmer but in the same felt. **The parental gate's logic and wording stay untouched.**

### Animations, updated everywhere
- **Celebration** (`ui/components/Celebration.kt`) still rains phone emoji (⭐ 🌟 🎉 ✨ 🎈 💖). Make it
  felt confetti: felt stars, hearts and pompoms.
- **Story animations:** Hupi's (above), the egg cracking, the magpie flying, the chest opening, the
  show's dancing friends and the reward's growing-up sparkle.
- **Map and game animations:** the map's pulsing next stop, the hint glow and 👆 on a story tile, the
  wrong-tile wobble and fade, the right-tile bounce, the catch game's floating bubbles, and the
  balloons rising and popping.
- Keep them gentle: squish, bob, blink, wobble. No buzzers or red ✗. Keep every timing that the
  pacing depends on (see "Pacing" in `CLAUDE.md`).

### Images to fix
- **Pale halos** around felt cut-outs: banana, orange, bee and mouse (other icons may have them too).
  Cut them on clean transparency, with no white rim and no specks.
- **Shapes:** the felt toy shapes carry a pale shadow, and the Shapes tint colours it, so each shape
  sits on a solid patch. They need shapes with no shadow. The heart, star and square still have bits
  of the neighbouring shapes at their edges.
- **World tiles:** in the Shapes tile, the star's halo cuts a notch into the circle. In the Colors
  tile, the wheel is cut off on the left, with a stray fragment beside it.

### Rules (unchanged)
- No changes to logic, Romanian or English strings, the voice, or timings.
- Every screen must still fit a phone (402 dp wide) and the tablet (2560×1600).
- Push in steps (one screen or one area per push). Claude builds each push, fixes compile errors,
  installs it and sends screenshots to Adrian.

### One design everywhere — Area 1 done (Muse, uncompiled)
Story felt Hupi: felt base image with felt accessory overlays per stage
(0 chick smaller + belly patch + tuft, 1 scarf recoloured to chosen colour,
2 backpack, 3 glasses, 4 book, 5 purse, 6 pencil, 7 graduation cap),
5 moods (happy/sleepy eye overlays, surprised eyes+beak, puzzled brows + ?,
sleepy 💤), breathing/blinking/flap/hop timings unchanged, tap repeats.
Felt egg (speckled, stitched outline, stitched cracks), felt magpie
(button eye, stitched belly/wing/tail), felt chest (stitched edges,
solid glow + felt stars, no gradient), felt diploma (cream stitched card,
felt stars, no gradient/🎓), show-off card cream stitched + felt star,
reward sparkles/treasure felt. PlaceBackground deleted (unused).
Next areas: house + world path, then games, then grown-ups/animations/images.

### One design everywhere — Area 2 done (Muse, uncompiled)
Hupi's house: linen (no gradient page), cream stitched title pill with felt
house picture, scarf dots with cream border + stitched ring, treasure shelf
solid sunshine felt card with stitched border, felt chapter/treasure/gift
pictures on cream stitched patches; learned/practising/new shelves solid
felt badges (sunshine/linen-dark/cream) with stitched borders, felt star
for learned, dusty dot for practising. World path map: linen, solid
stitched title patch with felt picture, marching stitch path + hopping
grown Hupi via shared ChapterSection (same as adventure map), felt star +
trophy at path end. No logic/strings/voice/timing changes.
Next areas: games (animals/memory/balloons/spelling/letters/quiz/tracing),
then free draw/sticker scene/grown-ups, animations, images.

### One design everywhere — Areas 3+4+5 done (Muse, uncompiled, test at final)
Area 3 games: Animals/Memory/Balloons/Spelling/Letters/Quiz/Tracing felt
(solid felt, stitched cream cards, FeltPicture/FeltStar, balloon stitching,
quiz shared ChoiceTile + bottom ListenAgainRow; tracing arrows/checking
exact, only pad/frame colours). Area 4: FreeDraw felt frame/trays (saved
image unchanged), sticker scene solid felt scenery (no gradients),
parental gate/paywall/grown-ups cream stitched cards + felt pictures
(gate logic/wording, price/restore/ScreenTime/code entry exact), demo end
and rest felt. Area 5 animations: Celebration felt confetti (stars/heart/
balloon/pompoms, 2200ms exact), felt hint glow + star badge (500ms pulse
exact), ChoiceTile felt wobble tilt + star pop on existing spring.
No logic/strings/voice/timing changes. Remaining: image fixes (halos,
shape shadows/edges, tile notches), felt lock/undo/bin/save/brush icons,
free-draw placed stamps still emoji in saved image.

### Claude fixes round (Muse, uncompiled)
Chick stage 0: cream belly oval removed from drawFront so felt scarf is
fully visible; shrink + tuft keep young read. Answer tiles: patch tint is
now SrcAtop on the felt image itself (no square wash behind rounded
corners on tablet), shadow shape proportional; text cap/wobble unchanged.
Sticker scene: felt scenery finish (stitched sun/clouds/hills/tree meadow,
scalloped stitched wave bands/fish/coral sea, stitched nebula/moon/planet
space; no gradients; drag/bin/save exact). World/game tiles: icons sized
by min(width,height) with insets, Shapes star+circle and Colors
rainbow+grapes separated (no halo notch/cutoff), opaque tile background.
Kept: HupiRepeat badge layout, Shapes own colours (no tint/greyscale),
subtraction/Compare layouts, prompt bubble fill, tile text cap.
No logic/strings/voice/timing changes.

### Sea band, tile label, cookie/car (Muse, uncompiled)
Sticker sea: plain white/cream band across the top replaced by a felt
sky strip with stitched sun and clouds and a thin foam scallop at the
waterline. Game tile labels shrink with tile width (19-27sp) and may
wrap to two lines so "More or less" fits whole on a phone; tablet
unchanged at 27sp, icon reserve increased for the second line.
FeltIcons: cookie and car emoji mapped to icon_cookie / icon_car
(images from hupi-felt-fix-icons.zip, added by Claude; fish and banana
were already mapped). No logic/strings/voice/timing changes.

### Counting pictures mapped (Muse, uncompiled)
FeltIcons emoji map: ladybug and strawberry mapped to the new felt
pictures (icon_ladybug / icon_strawberry, added by Claude from the
archive); star, balloon, chick and duck emoji now also map to the
existing felt resources (icon_star / icon_balloon / icon_chick /
icon_duck — chick and duck were previously only in the animal-key
map). Sums (addition, subtraction, Compare) now show felt counting
pictures instead of system emoji. No logic/strings/voice/timing
changes.
