#!/bin/sh
# Frames the Google Play screenshots: takes the raw emulator shots from build/play-raw (branding/shots-android.sh),
# adds the felt frame and a caption (appstore-frame.html via frame-page.pl, the same look as the App Store ones) and
# writes the upload-ready files (docs/store-listing.md, "Graphics"):
#   branding/screenshots/{en,ro}/phone-1..8.jpg     1080×1920
#   branding/screenshots/{en,ro}/tablet-1..8.jpg    1920×1080 (7-inch tablet slot)
#   branding/screenshots/{en,ro}/tablet10-1..8.jpg  2560×1440 (10-inch slot; Play rejects the same files in both)
# Run from Git Bash on Windows (uses headless Edge): sh branding/frame-play.sh
set -e
cd "$(dirname "$0")/.."
edge="/c/Program Files (x86)/Microsoft/Edge/Application/msedge.exe"
raw=build/play-raw
out=branding/screenshots
story=${STORY:-story30-3}
[ -s "$raw/en-phone-home.png" ] || { echo "No raw shots in $raw: run bash branding/shots-android.sh first"; exit 1; }
profile=$(mktemp -d)
page() { perl branding/frame-page.pl branding/appstore-frame.html "$@"; }

# Order and captions as in docs/store-listing.md: number|raw shot|English|Romanian
captions="1|home|Learn through play: letters, numbers, reading|Învață jucându-te: litere, cifre, citire
2|$story|Hupi's Adventure: teach Hupi and learn along|Aventura lui Hupi: îl înveți pe Hupi și înveți și tu
3|map|7 story chapters, step by step|7 capitole de poveste, pas cu pas
4|trace|Trace letters and numbers with helpful arrows|Scrie literele și cifrele cu săgeți ajutătoare
5|letters|\"Learn with Hupi\" in every world|„Învață cu Hupi” în fiecare lume
6|house|See what your child has learned|Vezi ce a învățat copilul
7|balloons|32 games on 3 levels|32 de jocuri, pe 3 niveluri
8|experiments|8 interactive science experiments|8 experimente interactive de știință"

for lang in en ro; do
  mkdir -p "$out/$lang"
  echo "$captions" | while IFS='|' read -r n shot en ro; do
    cap=$en; [ $lang = ro ] && cap=$ro
    cap=$(printf '%s' "$cap" | sed 's/\\"/"/g')
    for kind in phone tablet tablet10; do
      case $kind in
        phone) src=phone; w=1080; h=1920 ;;
        tablet) src=tablet; w=1920; h=1080 ;;
        tablet10) src=tablet; w=2560; h=1440 ;;
      esac
      dest="$out/$lang/$kind-$n.png"
      page "$raw/frame.html" $w $h "$raw/$lang-$src-$shot.png" "$cap"
      rm -f "$dest"
      # msedge.exe returns at once and writes the picture a few seconds later: wait for it. A new profile each
      # time, or Edge hands the page to the instance still running and draws nothing. The virtual time budget
      # waits for the web font (without it the caption was sometimes missing).
      "$edge" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=1 --virtual-time-budget=10000 \
        --user-data-dir="$(cygpath -w "$profile/$lang-$kind-$n")" \
        --window-size=$w,$h --screenshot="$(cygpath -w "$PWD/$dest")" \
        "$(cygpath -w "$PWD/$raw/frame.html")" 2>/dev/null
      for i in $(seq 1 60); do [ -s "$dest" ] && break; sleep 1; done
      [ -s "$dest" ] || { echo "Edge made no $dest"; exit 1; }
      sleep 2
      echo "$dest"
    done
  done
  # JPEG quality 92: a fifth of the PNG size, no visible difference.
  powershell -NoProfile -Command "Add-Type -AssemblyName System.Drawing;
    \$codec = [System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() | Where-Object { \$_.MimeType -eq 'image/jpeg' };
    \$p = New-Object System.Drawing.Imaging.EncoderParameters 1;
    \$p.Param[0] = New-Object System.Drawing.Imaging.EncoderParameter ([System.Drawing.Imaging.Encoder]::Quality, [long]92);
    Get-ChildItem '$(cygpath -m "$PWD/$out/$lang")' -Filter '*-?.png' | ForEach-Object {
      \$jpg = [System.IO.Path]::ChangeExtension(\$_.FullName, '.jpg');
      \$i = [System.Drawing.Image]::FromFile(\$_.FullName); \$i.Save(\$jpg, \$codec, \$p); \$i.Dispose();
      if ((Get-Item \$jpg).Length -gt 0) { Remove-Item \$_.FullName } }"
done
rm -rf "$profile"
