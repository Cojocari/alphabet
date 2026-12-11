#!/bin/bash
# Records Romanian clips with Cartesia (voice Miruna), with the settings Muse used for the whole set:
# sonic-3, language ro, emotion "excited", then a childish pitch shift with ffmpeg, MP3 64 kbps mono 44.1 kHz.
#
# Usage, from anywhere:   tools/voice/cartesia.sh <speed> <hash> [<hash>...]
#   speed: 0.85 normal lines, 0.7 lines in slow.txt, 0.6 counting sequences ("Unu, doi, trei…").
#   Each hash is a clip name from tools/voice/catalog-ro.tsv; its text is what gets recorded, and the clip is
#   written straight to app/src/androidMain/assets/voice/ro/<hash>.mp3. Set SAY="…" to send a different spelling
#   to Cartesia (the file name stays the catalogue's). Cartesia gives a different take each time: listen.
#
# Needs a key file OUTSIDE the repository (default ~/cartesia-key.txt, or CARTESIA_KEY_FILE) with one line:
#   CARTESIA_API_KEY=sk_car_...
# and ffmpeg (winget install Gyan.FFmpeg). Never commit or print the key.
set -eu
cd "$(dirname "$0")/../.."
keyfile=${CARTESIA_KEY_FILE:-$HOME/cartesia-key.txt}
[ -f "$keyfile" ] || { echo "No key file at $keyfile"; exit 1; }
set -a; eval "$(tr -d '\r' < "$keyfile"; echo)"; set +a
ff=$(command -v ffmpeg || ls -d "$HOME"/AppData/Local/Microsoft/WinGet/Packages/Gyan.FFmpeg*/ffmpeg-*/bin/ffmpeg.exe 2>/dev/null | head -1)
[ -n "$ff" ] || { echo "ffmpeg not found"; exit 1; }
speed=$1; shift
out=app/src/androidMain/assets/voice/ro
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
for h in "$@"; do
  text=${SAY:-$(grep -P "^$h\t" tools/voice/catalog-ro.tsv | cut -f2-)}
  [ -n "$text" ] || { echo "$h: not in the catalogue"; continue; }
  TEXT="$text" SPEED="$speed" perl -MJSON::PP -CSD -e 'binmode STDOUT; my $t = $ENV{TEXT}; utf8::decode($t);
    print JSON::PP->new->utf8->canonical->encode({model_id => "sonic-3", transcript => $t,
      voice => {mode => "id", id => "26aa0590-65e4-436e-8dd9-b02e6caa5a37"}, language => "ro",
      output_format => {container => "mp3", sample_rate => 44100, bit_rate => 64000},
      generation_config => {emotion => "excited", speed => $ENV{SPEED} + 0}})' > "$tmp/body.json"
  code=$(curl -s -o "$tmp/raw.mp3" -w '%{http_code}' -X POST https://api.cartesia.ai/tts/bytes \
    -H "X-API-Key: ${CARTESIA_API_KEY}" -H "Cartesia-Version: 2025-04-16" -H "Content-Type: application/json" \
    --data-binary @"$tmp/body.json")
  if [ "$code" != 200 ]; then echo "$h: HTTP $code $(head -c 200 "$tmp/raw.mp3")"; continue; fi
  "$ff" -v error -nostdin -y -i "$tmp/raw.mp3" -af "asetrate=44100*1.22,aresample=44100,atempo=0.96" \
    -map_metadata -1 -ac 1 -c:a libmp3lame -b:a 64k "$out/$h.mp3"
  echo "$h: recorded"
done
