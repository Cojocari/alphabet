# Recorded voice

Hupi's voice is recorded ahead of time with Microsoft Azure AI Speech (synthetic voices) instead
of being made on the device by text-to-speech. Each sentence the app can say is one MP3 clip in
`app/src/androidMain/assets/voice/<lang>/<clip>.mp3`. Android reads them from the assets; iOS
copies the same folder into the app bundle (`iosApp/project.yml`).

| Language | Voice |
|---|---|
| English (`en`) | `en-US-AnaNeural` (a child's voice) |
| Romanian (`ro`) | Cartesia **Miruna** (childish, slower pace), since 2026-12-11; before that `ro-RO-Ioana:MAI-Voice-2.1` |

The Romanian clips come from Cartesia (Pro plan, commercial licence), made by Muse from
`recording/hupi-voice-ro-for-muse.json` and delivered as a zip of `<clip>.mp3` files, then re-encoded to
64 kbps mono (49 MB instead of 90). `generate.sh ro` still records with Azure's Ioana, a different voice: for a
new or changed Romanian sentence use **`cartesia.sh`** instead (same voice and settings as the set; key in
`~/cartesia-key.txt`, outside the repo; needs ffmpeg). Speeds: 0.85 normal, 0.7 slow lines, 0.6 counting.
Miruna sometimes skips a number in the long counts ("cincisprezece"): record a few takes and listen.
Since 2026-12-11 the whole set plays 10% faster than recorded (the greeting 20%), except the counting lines
and the animal lines: after recording a normal line at 0.85, speed it up the same way,
`ffmpeg -i <clip> -af atempo=1.1 -ac 1 -c:a libmp3lame -b:a 64k <out>`. The animal lines ("Vaca face muu!") are
recorded with Cartesia's speed tag before the sound, so only the sound is drawn out:
`SAY='Vaca face <speed ratio="0.6"/> muuuuuuu!' tools/voice/cartesia.sh 0.85 <hash>`.

At runtime (`audio/RecordedSpeaker.kt`) a text is split into sentences (`voiceSentences`); if every
sentence has a clip, the clips are played one after another. Otherwise the device voice says the
whole text, so one text never switches voices halfway. Debug builds log each sentence without a
clip: `adb logcat -s VoiceMiss`.

The child's name is never recorded: a sentence with the name plays the recording without it
("Hi Maria!" → "Hi!", see `stripName`).

## After changing any text

1. List every sentence again (writes `catalog-en.tsv` and `catalog-ro.tsv` here):

   ```
   ./gradlew testDebugUnitTest --tests "*VoiceCatalogTest*"
   ```

   The test calls every phrase in `Strings` and `StoryStrings` with all the values the game uses,
   and runs the game and story question generators. A new phrase function with a parameter it
   doesn't know fails the test with "No values for …": add its values in `domain()`.

2. Record the missing clips (and delete clips no longer used):

   ```
   tools/voice/generate.sh ro en
   ```

   It needs the Azure Speech key in a file outside the repository, `~/azure-speech.txt`
   (or the path in `AZURE_SPEECH_FILE`), never committed:

   ```
   AZURE_SPEECH_KEY=...
   AZURE_SPEECH_REGION=eastus
   ```

   Only missing clips are recorded, so it can be stopped and restarted. The free tier (F0) allows
   about 20 requests a minute and 500,000 characters a month; all ~5,800 sentences are about
   150,000 characters and take about 5 hours.

   At the end it runs `tools/voice/trim.sh`, which cuts the quiet tail off each clip (the voices
   add up to 1.5 s of near-silence, which made "A." + "A is for Apple!" sound far apart). It
   decodes with JLayer, downloaded from Maven Central into `build/` and not shipped in the app.

## Pitfalls

- On Windows, text passed to `curl` as a command-line argument loses its diacritics (ă, ș, ț
  become a, s, t). The script writes each request to a UTF-8 file and sends that.
- English reads a lone capital "A" as the article ("uh"), so "A is for Apple!" sounded like
  another letter. The script marks lone capitals as letters (`say-as characters`), except "A"
  or "I" before a word other than "is" ("A treasure chest!", "I can…").
- The clip name is the FNV-1a hash of the sentence, so changing one comma means a new clip.

## Recording the Romanian voice yourself

`recording/` holds every Romanian line as a recording list, for a person (or Muse) to record:
`hupi-voce-ro.html` (printable script with instructions in Romanian), `hupi-voce-ro.csv` (spreadsheet) and
`hupi-voice-ro-for-muse.json` (the same lines with the rules in English). Each line has a running number
(R0001…) and the file name the app looks for (`<hash>.mp3` in `app/src/androidMain/assets/voice/ro/`).
Recordings named by number are renamed to those file names, converted to MP3 and trimmed before they go in.
After a text changes, regenerate the catalogue (above) and then the lists, from the repo root:

```
perl tools/voice/recording/script.pl tools/voice/catalog-ro.tsv tools/voice/slow.txt tools/voice/recording
perl tools/voice/recording/muse.pl tools/voice/catalog-ro.tsv tools/voice/slow.txt tools/voice/recording/hupi-voice-ro-for-muse.json
```
