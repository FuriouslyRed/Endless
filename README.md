# Endelium

An LSPosed module for [Endel](https://endel.io) (`com.endel.endel`).

It reports an active subscription to the app, so premium modes, scenarios and
features stop asking for a purchase. It never modifies the installed APK:
Endel runs exactly as shipped from Play, and the module changes what the app
sees at runtime.

## Status: blocked by PairIP

Endel ships PairIP, and `libpairipcore.so` detects LSPosed injection itself: with
the module enabled — even with **every hook disabled** — the app dies with
`SIGSEGV` in `libpairipcore.so` before any module code runs. Untouched APK,
matching signature, two different `staticScope` values: identical crash at
identical fault address. Any module in scope reproduces it.

This is not a defect in this module and cannot be fixed from inside one. See
[`docs/RESEARCH.md`](docs/RESEARCH.md) §0 for the evidence and the upstream
Vector issues. The hook set is implemented and correct; it is unreachable until
PairIP is neutralised natively.

## Requirements

| Requirement | Detail |
| :-- | :-- |
| Target app | Endel `com.endel.endel` |
| Android | 8.0 (API 26) and newer, tested target API 36 |
| Framework | LSPosed 2.0+ / Vector 2.1+, libxposed API 102 |
| Root | KernelSU / APatch / Magisk with one Zygisk provider |

`Vector` is the maintained continuation of LSPosed and the only framework that
states support for Android 16/17. On KernelSU you also need a standalone Zygisk
provider (NeoZygisk, ReZygisk, or Zygisk Next).

Rootless LSPatch is **not** supported and cannot work for this app: Endel ships
PairIP, which verifies the signing certificate at startup, and a patched APK is
re-signed by definition.

## Install

1. Install Vector, enable the module, and add `Endel` to its scope.
2. Force-stop Endel (or reboot) so the hooks are injected.
3. Open Endelium to configure. Toggles are picked up by the next licence read.

On a KernelSU install the LSPosed manager has no launcher icon of its own — it
runs inside `com.android.shell`. Reach it from the module-installed notification,
or `adb shell am start -n com.android.shell/org.lsposed.manager.ui.activity.MainActivity`.

## How it works

Endel models entitlement as a single value, `LicenseState(type = trial | promo |
active | ended)`, and derives every gate from it. Endelium hooks the three
places that value is consumed:

| Hook | Effect |
| :-- | :-- |
| `LicenseStateKt.isSubscribed(LicenseState)` | returns `true` |
| `LicenseStateKt.isPaid(LicenseState)` | returns `true` |
| `LicenseState.getType()` | returns `LicenseType.active` |

Those classes live in `com.endel.endel.models`, which Endel keeps unobfuscated
because the models are bound to kotlinx.serialization descriptors. That makes
them far more update-stable than the R8-renamed UI classes.

Hook resolution is logged to the LSPosed module log, so a renamed target in a
future Endel release shows up as `MISS` instead of silently doing nothing.

## Build

```sh
export JAVA_HOME=~/.local/opt/temurin-21
export ANDROID_HOME=~/Android/Sdk
./gradlew :app:assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`.

Release builds are signed with `keystore.properties` when present
(`storeFile`, `storePassword`, `keyAlias`, `keyPassword`), otherwise with the
debug key. CI builds are unsigned artifacts; sign locally before publishing.

## Disclaimer

Personal, non-commercial project for interoperability research. Not affiliated
with, endorsed by, or sponsored by Endel Sound GmbH. If you listen to Endel
regularly, buy the subscription.
