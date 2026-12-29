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
# The newest iOS that runs on both (some runtimes are for a single iPhone model).
runtime=$(xcrun simctl list runtimes -j | python3 -c '
import json, sys
def fits(r): return {t["identifier"] for t in r.get("supportedDeviceTypes", [])} >= set(sys.argv[1:])
rts = [r for r in json.load(sys.stdin)["runtimes"] if r["isAvailable"] and r["name"].startswith("iOS") and fits(r)]
print(rts[-1]["identifier"])' "$phone" "$tablet")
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
    set +e
    xcodebuild -version; ls -d /Applications/Xcode*; xcrun simctl list runtimes; sysctl -n hw.model machdep.cpu.brand_string
    picture() { # name
      xcrun simctl io "$udid" screenshot /tmp/s.png > /dev/null 2>&1
      sips -s format jpeg -s formatOptions 40 --resampleWidth 160 /tmp/s.png --out /tmp/s.jpg > /dev/null
      echo "PICTURE[$1]:$(base64 -i /tmp/s.jpg | tr -d '\n'):END"
    }
    start() { # name, app
      echo "=== $1"; for m in "$2"/CleverOwl "$2"/*.dylib; do vtool -show-build "$m" | grep -E "minos|sdk"; done
      xcrun simctl terminate "$udid" com.cojocari.alphabet; xcrun simctl uninstall "$udid" com.cojocari.alphabet
      xcrun simctl install "$udid" "$2"
      xcrun simctl launch --console-pty "$udid" com.cojocari.alphabet > /tmp/app.out 2>&1 &
      sleep 40; picture "$1"
      echo "--- output"; head -c 2500 /tmp/app.out
      echo "--- errors"
      xcrun simctl spawn "$udid" log show --last 1m --style compact --predicate 'process == "CleverOwl" AND (messageType == error OR messageType == fault)' | cut -c1-260 | sort -u -k5 | tail -20
    }
    start "built for this iOS" "$app"
    cp -R "$app" /tmp/old.app
    for m in /tmp/old.app/CleverOwl /tmp/old.app/*.dylib; do
      [ -e "$m" ] && vtool -set-build-version iossim 15.0 26.0 -replace -output "$m.new" "$m" && mv "$m.new" "$m" && chmod +x "$m" && codesign -f -s - "$m"
    done
    codesign -f -s - /tmp/old.app
    start "marked as built for iOS 26" /tmp/old.app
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
