# Endel privilege model — research notes

Recon performed against the official Play build `3.140.178`
(versionCode `314017800`, `installerPackageName=com.android.vending`) on a
Galaxy S25 Ultra, Android 17.

## 0. BLOCKER: PairIP detects LSPosed injection itself

**Runtime hooking of Endel 3.140.178 is not possible with LSPosed/Vector.** PairIP
does not only verify the APK signature — `libpairipcore.so` also detects that a
module has been injected into the process and crashes it before any module code
runs.

Measured on the official Play build (`3.140.178`, untouched APK):

| Test | Result |
| :-- | :-- |
| Module absent | launches, `libpairipcore` never faults |
| Module enabled, all hooks installed | SIGSEGV in `libpairipcore.so` |
| Module enabled, **hook mask = None** (only binds prefs and logs) | SIGSEGV, identical |
| `staticScope=false` and `staticScope=true` | SIGSEGV, identical |
| `Modification: none` — APK signature untouched | still SIGSEGV |

Crash signature, identical in every case:

```
signal 11 (SIGSEGV), code 1 (SEGV_MAPERR), fault addr 0xefda2462d84051e7
#00 pc 0000000000047d50  ...split_config.arm64_v8a.apk!libpairipcore.so
```

Two facts settle it:

1. **The same fault address every time**, including the earlier re-signed-build
   attempts from the Morphe investigation. A detection path that aborts would
   not land on one fixed garbage pointer; a corrupted VM table does.
2. **`Endelium` never logs a single line**, not even from `onModuleLoaded`. The
   module is not misbehaving — the process dies before LSPosed finishes loading
   it.

`0x47d50` is inside a table-driven interpreter loop:

```
ldr  x19, [x8, w9, uxtw]   ; operand/table slot
ldrsw x1, [x19]            ; dereference -> fault
```

i.e. the VM walks an entry that LSPosed's extra in-process dex has invalidated.
That also explains why the re-signed build died at the same place: PairIP's
bytecode key/table and the process's dex set have to agree exactly.

This is documented upstream, for other PairIP apps as well:

- JingMatrix/Vector #576 ("able to detect LSPosed and crash the app every time
  you target it with ANY LSPosed module, even one that does absolutely nothing")
- JingMatrix/Vector #405 (ChatGPT, same SIGSEGV in `libpairipcore.so`)
- JingMatrix/Vector #727 ("any module in scope causes SIGSEGV in libpairipcore")

Consequence: the only routes that work on a PairIP build are the ones that
attack `libpairipcore.so` itself (the wild Endel mods ship a patched
`libpairipcore.so` plus their own `libyrf.so`), or pinning an app version that
predates PairIP. Neither produces an LSPosed module.

The hook design below remains correct — it is simply unreachable until PairIP is
neutralised by other means.

## 1. Why an Xposed module and not a patched APK

Endel ships **PairIP** (`com.pairip.application.Application` in the manifest,
`libpairipcore.so` in the native split, `com.pairip.VMRunner` +
`com.pairip.VmDecryptor` in dex).

`com.pairip.SignatureCheck.verifyIntegrity()` compares the SHA-256 of the APK
signing certificate against a hard-coded base64 value
(`konDDO4wykAnhQTV03XJOs5wXr9XpESp4woxMtM0XRk=`) and throws
`SignatureTamperedException` on mismatch. Any repack — Morphe, ReVanced, LSPatch
— re-signs the APK and trips it. A previous attempt on this app died exactly
there: the re-signed build crashed in `VMRunner.<clinit>` with
`UnsatisfiedLinkError: dlopen failed: library "XA穹" not found` because the
native layer refused to unwrap its bytecode.

An LSPosed module never touches the APK, so the signature check does pass — but
that is not sufficient: PairIP also detects the injection itself and crashes the
process (see section 0). The signature argument alone, which this document
originally rested on, was wrong.

`VMRunner` reads `assets/<opaque-name>` chunks (the ~155 KB files named
`0ysV2X9Pn1YvJbww`, `22TlwR64fpBXifLK`, …) and executes them in a native VM.
That is a subset of the app's methods, not the whole app: the entitlement model
is ordinary dex in `classes4.dex`, confirmed by decompilation.

## 2. The entitlement model

```
com.endel.endel.models.LicenseType   : trial | promo | active | ended
com.endel.endel.models.LicenseStore  : playStore | stripe | appStore | shopify | paddle | ...
com.endel.endel.models.LicenseState  : type, store, prevStore, promoType, promoTag,
                                       validUntilMs, period, isMultipleSubscriptions
```

Derived helpers in `LicenseStateKt`:

```java
public static boolean isPaid(LicenseState s)     // type == active
public static boolean isSubscribed(LicenseState s) // type == promo || active
```

`LicenseState` is built in `Models_ApiKt.licenseState(subscription)` from the
subscription JSON returned by the API, then attached to `User`, then read
through `User.getLicenseState()` (22 call sites) and the two helpers.

Because *every* consumer funnels through that value, hooking it covers premium
mode access, paywall routing, "locked" badges and the account screen at once.

## 3. Feature-level gates

Premium is not only a boolean: Endel ships a server-driven licence matrix.

```
Specs.LicenseModes.FeatureType:
  alternateIcons  automode  backgroundAudio  bedtime  createScenario
  insights        playMode  playScenario     pomodoro reframe
  smartAlarm      spotlightSuggestion        stopTimer

Specs.LicenseModes.FeatureRestrictionType:
  permanent | activationCount(maxActivationCount, intervalLength)
```

Consumers call `FreemiumService.i1(FeatureType)` (`f9.e` in the decompiled tree)
and branch on the returned mode, e.g.:

| Feature | Call site (obfuscated class) |
| :-- | :-- |
| reframe | `dc.t3` |
| playMode | `dc.t3`, `ob.t`, `sb.s1` |
| automode | `dc.t3` |
| pomodoro | `kc.i0` |
| playScenario | `pc.m1` |
| smartAlarm / stopTimer | `qc.g0` |
| backgroundAudio | `ic.z` |
| spotlightSuggestion | `sb.s1` |

`activationCount` is the mechanism behind "N free uses per interval" — it counts
activations for non-subscribers. With `LicenseState` reporting `active`, those
branches resolve to the paid arm; no separate hook is required. If a future
build gates something before consulting the licence, the `i1(FeatureType)`
call sites above are the fallback targets — but they are R8-renamed and will
need signature-based resolution, so they are deliberately not hooked in v0.1.

## 4. Why premium content is reachable

Content ships as **Play dynamic feature modules**, not as server-licensed
streams: `split_focus_basic_album.apk`, `split_sleep_pure.apk`,
`split_asmr.apk`, `split_binaural.apk`, `split_brain_massage.apk`,
`split_tinnitus.apk`, …, each declaring `dist:module` in its manifest. The
decoder is local (`libnative-lib.so`, MediaPipe, `liblanguage_id_l2c_jni.so`).

So the binary is already on the device and the decision to play it is local.
This is consistent with the mod builds in the wild (all "premium unlocked",
all repacks of the same binaries) and is why a client-side hook is sufficient.

Not yet verified on hardware: whether any *newly* fetched album module triggers
a server-side entitlement check on download. If a specific album refuses to
download, that is the first thing to test.

## 5. Anti-tamper surface

| Check | Location | Effect on us |
| :-- | :-- | :-- |
| Signature check | `com.pairip.SignatureCheck` | none — APK untouched |
| PairIP VM | `VMRunner`, `libpairipcore.so` | none — dex is untouched, hooks are runtime |
| `"XPOSED"` string | `com.appsflyer.internal` (`"xps"`) | attribution enum, not detection |
| Root/Xposed detection | none found in dex sweep | none |

No `ro.build.tags`, RootBeer-style, or `de.robv.android.xposed` checks were
found. Module presence is not announced by anything we hook.

## 6. Interface cleanup — what is actually removable

Candidates, in rough order of value and confidence:

1. **Paywall surfaces.** The instant-offer flow is selected in
   `oc.g0.Z2(...)` returning `i0.instantOffer` vs `i0.main`, and the paywall
   screens themselves are spec-driven JSON (remote `flows`), so they can be
   skipped but not deleted. Obfuscated, so this needs runtime resolution.
2. **Upsell cards and banners.** `Specs.BannerInfo`, `AlbumPromotionRules`,
   referral prompts. Data-driven; filterable at the model layer.
3. **Onboarding/manifesto flow.** Spec-driven (`e9.s` holds the flow JSON).
4. **Analytics.** Amplitude, AppsFlyer, Adjust, Singular, Apptimize, OneSignal,
   Firebase. Hooking their senders to no-ops is possible but each is a
   per-SDK fingerprint; the payoff is battery/privacy, not UI.
5. **Premium-only features the user may not want.** `smartAlarm`, `insights`,
   `pomodoro`, `bedtime`, `spotlightSuggestion` — these should be *choices*
   (enabled by premium, individually hideable), not silently deleted.

Recommendation: implement cleanup as opt-in filters over the spec-driven model
layer, which is stable, rather than over obfuscated view classes, which are not.

## 7. Version fragility

| Layer | Stability | Notes |
| :-- | :-- | :-- |
| `com.endel.endel.models.*` | high | bound to serialization descriptors |
| `com.endel.endel.specs.Specs$*` | high | same reason; nested names appear in `@SerialName` |
| `com.endel.endel.use_cases.*` | low | R8 renames to `a`, `b`, `t3`, `i0` … |
| everything else (`e9`, `dc`, `oc`, `f9`) | none | single letters |

Hence the hook set in v0.1 targets only the high-stability layer, and every hook
is installed inside try/catch with the result published to the module log.

## 8. Toolchain notes

- `Specs` (the whole nested spec tree) decompiles to a single 3.2 MB
  `Specs.java`. `jadx --single-class 'com.endel.endel.specs.Specs$LicenseModes'`
  works; a full-project decompile silently skips the class.
- The full jadx run covers all six dex files (18 050 Java files).
- `aapt2 dump xmltree --file AndroidManifest.xml base.apk` is enough to confirm
  the app class without a full decode.
