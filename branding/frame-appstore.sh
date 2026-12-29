#!/bin/sh
# Frames the App Store screenshots: takes the raw simulator shots from the ci-appstore-shots branch
# (.github/workflows/appstore-shots.yml), adds the felt frame and a caption (appstore-frame.html via
# frame-page.pl, the same look as the Play screenshots, frame-play.sh) and writes the upload-ready files:
#   branding/screenshots/appstore/{en,ro}/iphone-1..8.jpg  1320×2868 (iPhone 6.9", required)
#   branding/screenshots/appstore/{en,ro}/ipad-1..8.jpg    2064×2752 (iPad 13", required)
#   branding/screenshots/appstore/{en,ro}/iap-review.png   the purchase screen, for the in-app purchase review
# Run from Git Bash on Windows (uses headless Edge): sh branding/frame-appstore.sh
set -e
cd "$(dirname "$0")/.."
edge="/c/Program Files (x86)/Microsoft/Edge/Application/msedge.exe"
raw=build/appstore-raw
out=branding/screenshots/appstore
# The story question shown second (raw name); change it if another step looks better.
story=${STORY:-story30-3}

# RAW_READY=1: the raw shots are already in build/appstore-raw (the artifacts of Codemagic's "App Store screenshots").
if [ -z "$RAW_READY" ]; then
  git fetch -q origin ci-appstore-shots
  rm -rf "$raw" && mkdir -p "$raw"
  for f in $(git ls-tree --name-only origin/ci-appstore-shots | grep '\.png$'); do
    git show "origin/ci-appstore-shots:$f" > "$raw/$f"
  done
fi
profile=$(mktemp -d)
# Each shot gets its own page from the template: the screen keeps its proportions under the caption.
page() { perl branding/frame-page.pl branding/appstore-frame.html "$@"; } # page file (next to the image), width, height, raw image, caption

# Order and captions as on Google Play (docs/store-listing.md): number|raw shot|English|Romanian
captions="1|home|Learn through play: letters, numbers, reading|Învață jucându-te: litere, cifre, citire
2|experiments|50 experiments to do at home|50 de experimente de făcut acasă
3|lava|Step by step, with a grown-up|Pas cu pas, împreună cu un adult
4|$story|Hupi's Adventure: teach Hupi and learn along|Aventura lui Hupi: îl înveți pe Hupi și înveți și tu
5|trace|Trace letters and numbers with helpful arrows|Scrie literele și cifrele cu săgeți ajutătoare
6|letters|\"Learn with Hupi\" in every world|„Învață cu Hupi” în fiecare lume
7|house|See what your child has learned|Vezi ce a învățat copilul
8|balloons|24 games on 3 levels|24 de jocuri, pe 3 niveluri"

for lang in en ro; do
  mkdir -p "$out/$lang"
  echo "$captions" | while IFS='|' read -r n shot en ro; do
    cap=$en; [ $lang = ro ] && cap=$ro
    cap=$(printf '%s' "$cap" | sed 's/\\"/"/g')
    for kind in iphone ipad; do
      if [ $kind = iphone ]; then src=phone; w=1320; h=2868; else src=tablet; w=2064; h=2752; fi
      dest="$out/$lang/$kind-$n.png"
      page "$raw/frame.html" $w $h "$raw/$lang-$src-$shot.png" "$cap"
      rm -f "$dest"
      # msedge.exe returns at once and writes the picture a few seconds later: wait for it. A new profile
      # each time, or Edge hands the page to the instance still running and draws nothing.
      "$edge" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=1 --virtual-time-budget=10000 \
        --user-data-dir="$(cygpath -w "$profile/$lang-$kind-$n")" \
        --window-size=$w,$h --screenshot="$(cygpath -w "$PWD/$dest")" \
        "$(cygpath -w "$PWD/$raw/frame.html")" 2>/dev/null
      for i in $(seq 1 60); do [ -s "$dest" ] && break; sleep 1; done
      [ -s "$dest" ] || { echo "Edge made no $dest"; exit 1; }
      sleep 2 # let that Edge quit before the page is rewritten
      echo "$dest"
    done
  done
  # JPEG quality 92 like the Play screenshots: a fifth of the PNG size, no visible difference.
  powershell -NoProfile -Command "Add-Type -AssemblyName System.Drawing;
    \$codec = [System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() | Where-Object { \$_.MimeType -eq 'image/jpeg' };
    \$p = New-Object System.Drawing.Imaging.EncoderParameters 1;
    \$p.Param[0] = New-Object System.Drawing.Imaging.EncoderParameter ([System.Drawing.Imaging.Encoder]::Quality, [long]92);
    Get-ChildItem '$(cygpath -m "$PWD/$out/$lang")' -Filter '*-?.png' | ForEach-Object {
      \$jpg = [System.IO.Path]::ChangeExtension(\$_.FullName, '.jpg');
      \$i = [System.Drawing.Image]::FromFile(\$_.FullName); \$i.Save(\$jpg, \$codec, \$p); \$i.Dispose();
      if ((Get-Item \$jpg).Length -gt 0) { Remove-Item \$_.FullName } }"
  # App Store Connect (2026) opens on the 6.1"/6.3" iPhone slot, which takes only 1206×2622 (or 1179×2556);
  # 6.9" is under Media Manager. Copies at 1206×2622 for that slot (the aspect ratio differs by 0.07%).
  powershell -NoProfile -Command "Add-Type -AssemblyName System.Drawing;
    \$codec = [System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() | Where-Object { \$_.MimeType -eq 'image/jpeg' };
    \$p = New-Object System.Drawing.Imaging.EncoderParameters 1;
    \$p.Param[0] = New-Object System.Drawing.Imaging.EncoderParameter ([System.Drawing.Imaging.Encoder]::Quality, [long]92);
    Get-ChildItem '$(cygpath -m "$PWD/$out/$lang")' -Filter 'iphone-?.jpg' | ForEach-Object {
      \$src = [System.Drawing.Image]::FromFile(\$_.FullName); \$dst = New-Object System.Drawing.Bitmap 1206, 2622;
      \$g = [System.Drawing.Graphics]::FromImage(\$dst);
      \$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic;
      \$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality;
      \$g.DrawImage(\$src, 0, 0, 1206, 2622);
      \$dst.Save((Join-Path \$_.DirectoryName (\$_.Name -replace '^iphone-', 'iphone63-')), \$codec, \$p);
      \$g.Dispose(); \$dst.Dispose(); \$src.Dispose() }"
  # The purchase screen for Apple's in-app purchase review. Apple wants a full device size (1320×2868), so the
  # debug build's developer switch is painted over with the card's white instead of cut off.
  powershell -NoProfile -Command "Add-Type -AssemblyName System.Drawing;
    \$i = New-Object System.Drawing.Bitmap ([System.Drawing.Image]::FromFile('$(cygpath -m "$PWD/$raw/$lang-phone-unlock.png")'));
    \$g = [System.Drawing.Graphics]::FromImage(\$i);
    \$g.FillRectangle((New-Object System.Drawing.SolidBrush \$i.GetPixel(660, 2460)), 110, 2470, 1100, 190);
    \$i.Save('$(cygpath -m "$PWD/$out/$lang/iap-review.png")'); \$g.Dispose(); \$i.Dispose()"
done
rm -rf "$profile"
