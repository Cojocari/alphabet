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
