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

## Upstream and licensing

- BananaNative (official upstream): https://git.eden-emu.dev/Wick3dPhant0m/BananaNative, base commit `03effde76d07cdda34e9a2afffc1b47e9e0a52d3`.
- Peanuts Native: https://github.com/igawa6/peanuts-native, source commit `f96bf82a465bbf9f93af7d937a2ceaf6753ae175`, GPL-3.0. Thanks to igawa6, darkwuta, davdxpx and the Peanuts contributors.
- This is not an official release of either project. Retained upstream MIT and third-party notices remain authoritative for their individual files. The combined Android touch-control modification is GPL-3.0-only; see [Android notices](android/NOTICE.md) and [GPL license](android/LICENSE.Peanut-GPL-3.0.txt).
