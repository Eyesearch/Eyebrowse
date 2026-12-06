"""Check that an APK contains the runnable EyeBlock extension directory."""

import glob
import json
import sys
import zipfile


matches = glob.glob(sys.argv[1])
if len(matches) != 1:
    raise SystemExit(f"Expected one APK, found {matches}")

root = "assets/extensions/ublock_origin/"
with zipfile.ZipFile(matches[0]) as apk:
    names = set(apk.namelist())
    for path in ("manifest.json", "background.html", "js/start.js"):
        if root + path not in names:
            raise SystemExit(f"EyeBlock file missing from APK: {root + path}")
    if "assets/extensions/ublock_origin.xpi" in names:
        raise SystemExit("Obsolete EyeBlock XPI is still packaged")
    manifest = json.loads(apk.read(root + "manifest.json"))
    if manifest["browser_specific_settings"]["gecko"]["id"] != "uBlock0@raymondhill.net":
        raise SystemExit("EyeBlock extension ID does not match the app")
    if manifest["version"] != "1.76.4":
        raise SystemExit("EyeBlock extension version does not match the pinned archive")

print(f"Verified EyeBlock extension directory in {matches[0]}")
