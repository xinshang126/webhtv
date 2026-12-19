"""Verify TV and shared-source boundaries. Optionally inspect one or more built TV APKs."""
from pathlib import Path
import sys
import xml.etree.ElementTree as ET
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "app/src"
TV = Path("java/com/fongmi/android/tv")
ANDROID = "{http://schemas.android.com/apk/res/android}"
EXCLUDED = ("lab/", "lab_template.json", "mpv-libs/", "lut_presets/", "plugin/", "manage.html")


def check(condition, message):
    if not condition:
        raise SystemExit(message)


def verify_sources():
    gradle = (ROOT / "app/build.gradle").read_text()
    leanback = gradle.split("leanback {", 1)[1].split("mobile {", 1)[0]
    check('applicationId "com.X.tv"' in leanback, "TV ID must match com.X.tv exactly")
    check("signingConfigs.jktv" in leanback and "signingConfigs.debug" not in leanback,
          "TV signing must stay independent")
    for flavor in ("main", "leanback", "arm64_v8a", "armeabi_v7a",
                   "leanbackArm64_v8a", "leanbackArmeabi_v7a"):
        assets = SRC / flavor / "assets"
        for item in assets.rglob("*"):
            if item.is_file():
                check(not item.relative_to(assets).as_posix().startswith(EXCLUDED), item)
    for abi in ("Arm64_v8a", "Armeabi_v7a"):
        assets = SRC / ("mobile" + abi) / "assets"
        check(any(assets.glob("mpv-libs/*/libmpv.so")), assets)
    exclusive = (
        "lab/LabActivity", "gitcloud/GitCloudAccountStore", "remote/RemoteAgentService",
        "utils/LoginStateSync", "playback/PlaybackWebhookSender", "playback/PlaybackRemoteSyncer",
        "ui/activity/ViewingReportActivity", "plugin/PluginController",
        "web/ext/WebHomeExtensionRegistry", "setting/CustomCspSetting",
        "server/process/Manage", "ui/web/GameWebActivity", "server/proxy/MultiThreadProxy",
        "ui/dialog/LutDialog", "player/engine/MpvPlayerEngine",
    )
    for item in exclusive:
        path = TV / (item + ".java")
        check((SRC / "mobile" / path).is_file(), path)
        for flavor in ("main", "leanback"):
            check(not (SRC / flavor / path).exists(), path)
    for flavor in ("main", "leanback"):
        manifest = ET.parse(SRC / flavor / "AndroidManifest.xml")
        for node in manifest.findall("./application/*"):
            name = node.get(ANDROID + "name", "")
            check(not name.startswith((".lab.", ".remote.")), name)
            check(not name.endswith(("PluginManagerActivity", "GameWebActivity",
                                     "ViewingReportActivity", "ManageService")), name)
    main = SRC / "main" / TV
    tv = SRC / "leanback" / TV
    routes = (main / "server/Nano.java").read_text() + (tv / "PlatformServices.java").read_text()
    for name in ("Action", "Proxy", "DriveCheck", "Local", "M3u8", "SpiderApi", "WebResourceGateway"):
        check("new " + name + "()" in routes, name)
    for name in ("Manage", "RemoteTrustSetup", "SyncAction", "PlaybackProgressApi"):
        check("new " + name + "()" not in routes, name)
    home = (tv / "ui/activity/HomeActivity.java").read_text()
    click = home.split("void onItemClick(Class item)", 1)[1].split("    }\\n", 1)[0]
    check("item.isHome()" in click and "showDialog();" in click, "Home click")
    check("if (item.isHome()) showHomeContent();" in home, "Home focus")
    layouts = SRC / "leanback/res/layout"
    for file in layouts.glob("*.xml"):
        ET.parse(file)
    for name in ("adapter_site", "adapter_site_switch"):
        row = ET.parse(layouts / (name + ".xml")).getroot()
        check(row.get(ANDROID + "layout_height") == "40dp", name)
    print("TV source checks passed")


def verify_apk(path):
    with ZipFile(path) as apk:
        names = apk.namelist()
        for entry in names:
            if entry.startswith("assets/"):
                check(not entry[7:].startswith(EXCLUDED), entry)
            check(not entry.endswith(("/libmpv.so", "/libplayer.so")), entry)
        check(any(entry.startswith("assets/webhome/") for entry in names), "WebHome missing")
        check("AndroidManifest.xml" in names and "classes.dex" in names, "Invalid APK")
    print("TV package checks passed", path)


if __name__ == "__main__":
    verify_sources()
    for arg in sys.argv[1:]:
        verify_apk(arg)
