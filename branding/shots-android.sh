#!/bin/bash
# Takes the raw Google Play screenshots on an Android emulator (debug build, demo progress: --ez demo true),
# phone (1080x2400, 420 dpi) and tablet (2560x1600, 320 dpi), English and Romanian, into build/play-raw for
# branding/frame-play.sh. Overwrites the emulator's progress and language; never run it on a real device.
# Usage: [LANGS=ro] bash branding/shots-android.sh [emulator serial, default emulator-5554]
cd "$(dirname "$0")/.."
ADB="/c/Users/Adrian/AppData/Local/Android/Sdk/platform-tools/adb.exe -s ${1:-emulator-5554}"
out=$PWD/build/play-raw; mkdir -p $out
$ADB install -r $PWD/app/build/outputs/apk/debug/app-debug.apk | tail -1
for kind in phone tablet; do
  if [ $kind = phone ]; then $ADB shell wm size 1080x2400; $ADB shell wm density 420
  else $ADB shell wm size 2560x1600; $ADB shell wm density 320; fi
  for lang in ${LANGS:-en ro}; do
    L=English; [ $lang = ro ] && L=Romanian
    $ADB shell am force-stop com.cojocari.alphabet
    printf '<?xml version="1.0" encoding="utf-8" standalone="yes" ?><map><string name="language">%s</string></map>' $L > $out/settings.xml
    # Git Bash would turn /data/local/tmp into a Windows path: no conversion here, and a Windows path for the local file.
    MSYS_NO_PATHCONV=1 $ADB push "$(cygpath -w $out/settings.xml)" /data/local/tmp/settings.xml >/dev/null
    MSYS_NO_PATHCONV=1 $ADB shell "run-as com.cojocari.alphabet cp /data/local/tmp/settings.xml shared_prefs/settings.xml"
    $ADB shell run-as com.cojocari.alphabet cat shared_prefs/settings.xml | grep -q $L || { echo "language not set to $L"; exit 1; }
    while read name route step; do
      $ADB shell am start -S -n com.cojocari.alphabet/.MainActivity --ez demo true --es route "$route" --ei step $step >/dev/null </dev/null
      sleep 13
      $ADB exec-out screencap -p </dev/null > $out/$lang-$kind-$name.png
      echo "$lang-$kind-$name $(stat -c %s $out/$lang-$kind-$name.png)"
    done <<LIST
home home 0
story30-3 story:30 3
trace game:TraceUpper 0
letters world:Letters 0
house house 0
balloons game:LetterBalloons 0
experiments world:Experiments 0
lava exp:LavaLamp 4
LIST
  done
done
$ADB shell wm size reset; $ADB shell wm density reset
echo DONE
