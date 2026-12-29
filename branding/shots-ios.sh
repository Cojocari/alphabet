#!/bin/bash
# Takes the raw App Store screenshots on a Mac: builds the debug app for the simulator and runs it with demo progress
# (-demo YES) on an iPhone 6.9" and an iPad 13", English and Romanian, into shots/. Used by Codemagic
# ("App Store screenshots" in codemagic.yaml) and GitHub Actions (appstore-shots.yml). Needs the Xcode project
# (iosApp/scripts/prepare-resources.sh, then xcodegen). Framed afterwards by branding/frame-appstore.sh.
set -eo pipefail
cd "$(dirname "$0")/.."

set -o pipefail
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
  -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' -derivedDataPath build/dd \
  ARCHS=arm64 CODE_SIGNING_ALLOWED=NO build 2>&1 | tee build.log | grep -E "^e: |error:|BUILD" || true
grep -q "BUILD SUCCEEDED" build.log

app=build/dd/Build/Products/Debug-iphonesimulator/CleverOwl.app
runtime=$(xcrun simctl list runtimes -j | python3 -c '
import json, sys
rts = [r for r in json.load(sys.stdin)["runtimes"] if r["isAvailable"] and r["name"].startswith("iOS")]
print(rts[-1]["identifier"])')
devtype() { # the first device type whose name matches, newest models first
  xcrun simctl list devicetypes -j | python3 -c '
import json, sys, re
names = sys.argv[1:]
types = json.load(sys.stdin)["devicetypes"]
for n in names:
    for t in types:
        if re.fullmatch(n, t["name"]):
            print(t["identifier"]); sys.exit()
sys.exit("no device type for %s" % names)' "$@"
}
phone=$(devtype "iPhone 17 Pro Max" "iPhone 16 Pro Max")
tablet=$(devtype "iPad Pro 13-inch \(M5.*\)" "iPad Pro 13-inch \(M4.*\)")
echo "Runtime $runtime, phone $phone, tablet $tablet"
mkdir -p shots
for kind in phone tablet; do
  type=$phone; [ $kind = tablet ] && type=$tablet
  udid=$(xcrun simctl create "shots-$kind" "$type" "$runtime")
  xcrun simctl boot "$udid"
  xcrun simctl bootstatus "$udid" -b
  xcrun simctl status_bar "$udid" override --time 9:41 --dataNetwork wifi --wifiMode active --wifiBars 3 \
    --cellularMode active --cellularBars 4 --batteryState charged --batteryLevel 100 || true
  xcrun simctl install "$udid" "$app"
  if [ -n "$DIAGNOSE" ]; then # Codemagic "iOS start check": how the app starts here, readable in the log, then stop
    xcodebuild -version
    for args in "" "-demo YES -route home"; do
      xcrun simctl terminate "$udid" com.cojocari.alphabet 2>/dev/null || true
      xcrun simctl launch --stdout=/tmp/app.out --stderr=/tmp/app.err "$udid" com.cojocari.alphabet $args || true
      for wait in 15 45; do
        sleep $wait
        xcrun simctl spawn "$udid" launchctl list | grep cojocari || echo "app not running"
        xcrun simctl io "$udid" screenshot /tmp/s.png > /dev/null 2>&1
        sips -s format jpeg -s formatOptions 45 --resampleWidth 220 /tmp/s.png --out /tmp/s.jpg > /dev/null
        echo "PICTURE[$args][$wait]:$(base64 -i /tmp/s.jpg | tr -d '\n'):END"
      done
      echo "--- app output"; head -c 3000 /tmp/app.out; head -c 3000 /tmp/app.err; echo
    done
    echo "--- system log"
    xcrun simctl spawn "$udid" log show --last 3m --style compact --predicate 'process == "CleverOwl" AND (messageType == error OR messageType == fault)' | cut -c1-300 | tail -25
    ls ~/Library/Logs/DiagnosticReports | tail -5
    for f in ~/Library/Logs/DiagnosticReports/CleverOwl*; do [ -e "$f" ] && head -c 5000 "$f"; done
    exit 0
  fi
  for lang in en ro; do
    language=English; [ $lang = ro ] && language=Romanian
    shot() { # name, then launch arguments
      name=$1; shift
      premium=YES; [ $name = unlock ] && premium=NO # the purchase screen, not "thank you"
      xcrun simctl terminate "$udid" com.cojocari.alphabet 2>/dev/null || true
      xcrun simctl launch "$udid" com.cojocari.alphabet -demo YES -progress.premium $premium \
        -settings.language $language -AppleLanguages "($lang)" "$@" > /dev/null
      sleep 14
      xcrun simctl io "$udid" screenshot "shots/$lang-$kind-$name.png" > /dev/null
      echo "shot $lang-$kind-$name"
    }
    shot home -route home
    shot story30-3 -route story:30 -step 3
    shot trace -route game:TraceUpper
    shot letters -route world:Letters
    shot house -route house
    shot balloons -route game:LetterBalloons
    shot experiments -route world:Experiments
    shot lava -route exp:LavaLamp -step 4
    shot unlock -route unlock
  done
  xcrun simctl shutdown "$udid"
done
ls shots | wc -l
# A crash leaves the home screen in every shot (v4.6's first run): print crash reports and
# warn when the shots are mostly identical.
for f in ~/Library/Logs/DiagnosticReports/CleverOwl*; do
  [ -e "$f" ] && { echo "CRASH $f"; head -c 6000 "$f"; echo; }
done
distinct=$(md5 -q shots/*.png | sort -u | wc -l | tr -d ' ')
echo "$distinct different screenshots"
[ "$distinct" -ge 30 ] || echo "::warning title=Screenshots::Only $distinct different screenshots: the app probably crashed."
