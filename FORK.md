# BananaNative — Peanuts-style touch controls (unofficial fork)

This fork adds Peanuts Native-style on-screen gamepad controls to BananaNative without replacing its Switch runtime, renderer, game profiles, packer, or save handling.

## Changes

- Peanuts Native's default dark, filled control artwork, bold labels, pressed feedback, shaded stick knobs, and default portrait/landscape positions.
- Independent **Fixed**, **Floating**, and **Hidden** modes for left and right sticks. Both default to Floating. The floating area's centre follows the finger on touch-down; dragging tilts the corresponding existing native analog stick. Hidden leaves the stick visible only while held and accepts unoccupied touches on its own half of the screen. Normal buttons and the D-pad take priority.
- Switch between a cross-shaped and round D-pad. Drag and pinch individual controls in the existing layout editor; tap to hide/show. Existing moved legacy groups are retained beneath the new individual offsets.
- Stick modes and D-pad style use existing default/per-game settings; individual positions use the existing screen-shape profile. Existing physical-controller Auto/On/Off behavior and haptics are retained.

Floating zones capture touch input intended for analog controls. If a title uses in-game touchscreen or mouse input in these zones, use Fixed instead. This fork does not import Peanuts skins, its controller device mapping, or the Peanuts build engine.

## Test status

This is source work, not a released Android APK. The Java checks cover stick selection, button and D-pad priority, two simultaneous pointers, coordinate translation and layout bounds. A native input-map test exercises the original host with two parked sticks and a held face button, including cancellation. The Java UI was compiled against an Android SDK API jar with compile-only launcher/resource stubs; the full launcher/NDK build and physical phone tests have not yet been run. No game files, Nintendo firmware, game keys, or proprietary binaries are included by this modification.

## Build

Follow upstream's Android build guide at [android/README.md](android/README.md). The native packer stage must be built normally; the fake stage is not a playable build. Use a separate test application ID (the upstream `-PnxApp=peanutpad` setting) and make a save backup before testing. Do not uninstall the official app to install a differently signed build.

### Android build metadata repair

The upstream base shipped a translator source lock and generated shader-chain
headers that no longer matched its checked-in sources. The Android preview
recomputes the source fingerprint and both chain headers using the upstream
generators; the native translator still builds from source and must pass
`xlate_tree.py --check-lib`. This does not refresh the upstream desktop DLLs
or their fingerprints. Use the upstream desktop release for desktop packing;
this fork's preview targets on-device preparation. Existing shader caches may
need rebuilding with the new chain. No translator integrity check was removed.

## Button styles

Settings › On-screen controls look (and the in-game Controls panel) has a Button style row: Default (the vector look), Xbox, Xbox with the classic
Back / Start, PlayStation, or Switch 2 (graphite, each button's own letter; the D-pad and sticks share one set of pictures). The pictures are in `android/app/src/main/assets/padskin/` (supplied by the fork's owner for this project); `PadSkin.java`
maps each control to its picture and `PadSkinArt.java` loads them. Face buttons follow position, as a physical pad does on a Switch game: the right button
(the game's A) shows Xbox B / Circle, the bottom one (B) Xbox A / Cross. The Cross D-pad setting draws the whole D-pad (with diagonals); off, four separate
arms. `test_android_peanuts_pad.py` checks the mapping and that every picture named is shipped.

Opacity reaches fully solid at 100 % in every style: above 70 % the default look's fills, stick base and pressed white ramp to opaque (before, 100 % still
drew the dark fill at 80 % and the stick base at 56 %); the pictures are solid from 80 %.

The layout editor's Snap button (on by default, kept between sessions) pulls a dragged control's centre onto another control's line, its mirror on the other
side of the screen or the screen's middle within 10 units, showing a guide line, else onto a 5-unit grid; a pinch keeps sizes in 5 % steps (`PadSnap.java`).

## Signing and versions

From v0.1.4-preview every release is signed with one permanent key (certificate SHA-256
`e48e4559eb0a1fbbe80930e96ca5f52e09846f3f42d5f0e147be93f2a424398f`), so each release installs over the one before it. The key is kept only in the
repository's Actions secrets `ENHANCED_KEYSTORE_B64` and `ENHANCED_KEYSTORE_PASSWORD` and in the owner's offline backup, never in the repository; the
workflow builds nothing without them and checks the APK's certificate against the one above. Releases up to v0.1.3-preview were signed with throwaway
CI debug keys, so v0.1.4-preview needs one uninstall and reinstall (after a save backup). The version and its code come from
`android/enhanced-release.txt`; raising them there and pushing builds and releases the next preview.

## Upstream and licensing

- BananaNative (official upstream): https://git.eden-emu.dev/Wick3dPhant0m/BananaNative, base commit `03effde76d07cdda34e9a2afffc1b47e9e0a52d3`.
- Peanuts Native: https://github.com/igawa6/peanuts-native, source commit `f96bf82a465bbf9f93af7d937a2ceaf6753ae175`, GPL-3.0. Thanks to igawa6, darkwuta, davdxpx and the Peanuts contributors.
- This is not an official release of either project. Retained upstream MIT and third-party notices remain authoritative for their individual files. The combined Android touch-control modification is GPL-3.0-only; see [Android notices](android/NOTICE.md) and [GPL license](android/LICENSE.Peanut-GPL-3.0.txt).
