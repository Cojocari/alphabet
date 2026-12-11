# Animal sound credits

The animal sounds in the Animals world are real recordings, used under free licences.
Each file in `app/src/main/res/raw/animal_*` was shortened to its first few seconds (Ogg pages
cut without re-encoding). The same list is shown in the app: grown-ups' corner → Open-source
licences.

| Animal | Recording | Author / source | Licence |
|---|---|---|---|
| Cow | Cow moos #2 (2382) | Joseph Sardin, [BigSoundBank](https://bigsoundbank.com) | CC0 |
| Sheep | Sheep #1, #3, #6 (2343, 2345, 2348) | Joseph Sardin, BigSoundBank | CC0 |
| Goat | Bleating Goat #1 (0279) | Joseph Sardin, BigSoundBank | CC0 |
| Horse | Horse Neighing #3 (0863) | Joseph Sardin, BigSoundBank | CC0 |
| Hen | Hen lays #1 (0975) | Joseph Sardin, BigSoundBank | CC0 |
| Rooster | Rooster Song (0283) | Joseph Sardin, BigSoundBank | CC0 |
| Chick | Chick 1 (0430) | Joseph Sardin, BigSoundBank | CC0 |
| Duck | Ducks (0276) | Joseph Sardin, BigSoundBank | CC0 |
| Dog | Barking dog #3 (2955) | Joseph Sardin, BigSoundBank | CC0 |
| Cat | Meow Cat #2 (1890) | Joseph Sardin, BigSoundBank | CC0 |
| Mouse | Mouse screams (0459) | Joseph Sardin, BigSoundBank | CC0 |
| Owl | Tawny Owl #1 (1763) | Joseph Sardin, BigSoundBank | CC0 |
| Frog | One frog (0819) | Joseph Sardin, BigSoundBank | CC0 |
| Bee | Bumblebee #1 (1000) | Joseph Sardin, BigSoundBank | CC0 |
| Bird | Robin #1 (1667) | Joseph Sardin, BigSoundBank | CC0 |
| Cricket | Nocturnal insect #2 (0425) | Joseph Sardin, BigSoundBank | CC0 |
| Parrot | Cockatiel parakeet #17 (2785) | Joseph Sardin, BigSoundBank | CC0 |
| Pig | [Piglet squeal](https://commons.wikimedia.org/wiki/File:618483_foleyhaven_piglet-squeal-01.flac) | Foleyhaven (Freesound 618483), via Wikimedia Commons | CC0 |
| Donkey | Donkey, braying #2 (1550) | Joseph Sardin, BigSoundBank | CC0 |
| Lion, Tiger | [Lion roaring](https://commons.wikimedia.org/wiki/File:Lion_raring-sound1TamilNadu178.ogg) | த*உழவன், Wikimedia Commons (tiger: same recording, slowed down) | Public domain |
| Elephant | [Elephant voice – trumpeting](https://commons.wikimedia.org/wiki/File:Elephant_voice_-_trumpeting.ogg) | தகவலுழவன், Wikimedia Commons | CC0 |
| Monkey | [Pant-hoot call made by a male chimpanzee](https://commons.wikimedia.org/wiki/File:Pant-hoot_call_made_by_a_male_chimpanzee.ogg) | Pawel Fedurek et al., Scientific Reports (PMC5674848) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) |
| Wolf | [Wolf howls](https://commons.wikimedia.org/wiki/File:Wolf_howls.ogg) | Wikimedia Commons | Public domain |
| Bear | [Bear growl](https://commons.wikimedia.org/wiki/File:Bear_growl.ogg) | Shizhao, Wikimedia Commons | [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) |
| Whale | [Humpback whale moo](https://commons.wikimedia.org/wiki/File:Humpback_whale_moo.ogg) | U.S. National Park Service, Glacier Bay | Public domain |
| Dolphin | [Dolphins calling underwater, Caribbean Sea](https://commons.wikimedia.org/wiki/File:161691_felixblume_dolphin-screaming-underwater-in-caribbean-sea-mexico.wav) | Felix Blume (Freesound 161691), via Wikimedia Commons; the clearest 3 s, high-passed and normalised | CC0 |
| Snake | synthesised in the app (`AnimalSynth`) | — | — |

Every sound lasts at least 2 seconds (`MinSoundMs` in `AnimalSoundPlayer`): shorter recordings
(goat, pig, elephant, parrot) are repeated with a short pause, and the sheep plays three different
bleats.

CC BY recordings (monkey, bear) require this credit; it is shown in the app. CC0 and public
domain recordings need no credit, but they are listed here too.

## Voice

The spoken sentences are synthetic voices, recorded in advance and shipped with the app: English
from Microsoft Azure AI Speech (`en-US-AnaNeural`), Romanian from Cartesia (Miruna, childish
style, used under the Cartesia Pro plan's commercial licence; since 2026-12-11); see
`tools/voice/README.md`. Anything without a recording uses the device's text-to-speech.
