# R8 rules of ToolMap. Every library ships its own consumer rules (MapLibre, WebRTC, Room, Hilt, kotlinx.serialization,
# CameraX, OkHttp), so nothing is kept here by default. R8 runs on the benchmark build (ADR-057; P15.1, 2026-10-16:
# the map, the settings, the maps panel and the measure scenarios ran on the emulator without any rule added here) and
# on the release since P41.19.2 (ADR-234). Add the rule a crash report asks for here, with the stack trace that
# justified it.

# No renaming (docs/specs/app-update.md § 4.3): the problem reports (ADR-116) and the crashes keep the real names of
# classes and methods without the mapping file, which is not kept. 65 KB more than with renaming; the code is public.
-dontobfuscate
