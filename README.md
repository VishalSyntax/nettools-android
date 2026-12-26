# NetTools

I kept needing subnet calculations and ping tests while studying networking,
so I started building a small Android app with the tools I use most.
Writing it in plain Java, no libraries. I wanted to understand how an
Android app is actually put together instead of letting a framework hide it.

Works on Android 8.0 and above. Only asks for internet permission.


## Roadmap

Building this one tool at a time and pushing as I go:

- [x] Subnet calculator (IPv4 + CIDR slider, live results)
- [ ] Subnet splitter (split a CIDR into N subnets)
- [ ] Ping (live output, stop button)
- [ ] DNS lookup (forward + reverse)
- [ ] Port checker (TCP connect + common-port presets)
- [ ] My IP (local + public address)
- [ ] CIDR cheat sheet (/8-/32)
- [ ] Unit tests for the subnet math
- [ ] Reproducible build script (aapt2 + javac + d8, no Gradle)

Still a work in progress, more tools coming.
