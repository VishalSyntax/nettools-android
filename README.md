# NetTools

A pocket network toolkit for Android — built by [Vishal Damodar](https://github.com/VishalSyntax)
as part of his Cloud Network Engineer journey.

Plain Java, **zero third-party dependencies** (no AndroidX, no Gradle):
the UI is built programmatically and the APK is assembled with
`aapt2 + javac + d8 + zipalign + apksigner`.

- **Package:** `com.vishalsyntax.nettools`
- **minSdk:** 26 (Android 8.0) · **targetSdk:** 34 (Android 14)
- **Permissions:** `INTERNET`, `ACCESS_NETWORK_STATE` only

## Roadmap

Building this in public, one tool at a time:

- [x] Subnet calculator (IPv4 + CIDR slider, live results)
- [ ] Subnet splitter (split a CIDR into N subnets)
- [ ] Ping (live output, stop button)
- [ ] DNS lookup (forward + reverse)
- [ ] Port checker (TCP connect + common-port presets)
- [ ] My IP (local + public address)
- [ ] CIDR cheat sheet (/8-/32)
- [ ] Unit tests for the subnet math
- [ ] Reproducible build script (aapt2 + javac + d8, no Gradle)

_Work in progress — check back as each tool lands._
