<div align="center">
  <img src="logo.png" alt="Music Player Extended" width="96" />
  <h1>Music Player Extended</h1>
  <p>Standalone multi-version Fabric music player mod for Minecraft <strong>1.21.11, 26.1.2, 26.2, 26.3, and 26.4</strong>.</p>
</div>

## Overview

**Music Player Extended** is a Fabric-only, standalone fork of [Music Player](https://modrinth.com/mod/music-player) by U-Team (HyCraftHD). External dependencies like `uteamcore` and `owo-lib` have been removed in favor of native Minecraft widgets, Stonecutter multi-version builds, and an updated Lavaplayer audio engine.

- **Open GUI:** Press `F8` (configurable in Controls)
- **Audio Engine:** Powered by Lavaplayer (`YouTube`, `SoundCloud`, `Bandcamp`, `Vimeo`, `Twitch`, HTTP URLs, and local audio files/folders)
- **Features:** Playlist & queue management, YouTube/SoundCloud search (`Add All` support), HUD music display overlay, audio output device selector, playback speed & pitch controls, and in-GUI keybind support

See [CHANGELOG.md](CHANGELOG.md) for release notes.

## Screenshots

![ingame overlay](https://cdn.modrinth.com/data/cached_images/99105109bcf033a05c08d85aedd1fc3e571438ab.jpeg)
*In-game overlay*

![main menu / playlists](https://cdn.modrinth.com/data/cached_images/370c1c3c10e2a111fcad989dbb0e3bbe450c9bdb_0.webp)
*Main menu / playlists (`F8`)*

![playlist view](https://cdn.modrinth.com/data/cached_images/2d4087fca5ded069094cb8985c9bd6ac75bf3091_0.webp)
*Playlist view*

![search & add track](https://cdn.modrinth.com/data/cached_images/67f3c0b9b27081591444c3551da6bca325b89112_0.webp)
*Search & add track*

![setting menu](https://cdn.modrinth.com/data/cached_images/5de992490185be6595f3305665d6ffc08acf6252_0.webp)
*Settings menu*

## Building from Source

Requires **JDK 21** (for `1.21.11`) and **JDK 25** (for `26.1.2`, `26.2`, `26.3`, `26.4`).
Gradle itself must run on a **Java 21+** JVM (Loom/Stonecutter requirement), so make sure `JAVA_HOME` points at JDK 21 or 25.

```bash
# Build all Minecraft versions
./gradlew build

# Build a specific Minecraft version
./gradlew :26.4:build

# Build everything and collect the release JARs into build/release/
./gradlew buildAndCollect
# ...or use the helper script (auto-detects JDK 21/25)
./scripts/build-release.sh
```

Compiled JARs are output to `versions/<mc_version>/build/libs/` and collected into `build/release/` by `buildAndCollect`
(one JAR per Minecraft version, e.g. `build/release/music-player-extended-fabric-1.3.0+26.4.jar`).

> The project uses **Fabric Loom 1.19.7** and the **Gradle 9.9.4** wrapper — older Loom versions crash on 26.4
> (`NumberFormatException: For input string: "3-mojang"` from the LWJGL 3.4 metadata), and Loom 1.19 requires Gradle 9.8+.

### Dev builds for testers

Kamu **tidak perlu** bikin build terpisah. Semua JAR hasil `buildAndCollect` sudah ada di `build/release/`.

1. `git push` ke repo → workflow **`build`** jalan otomatis dan meng-upload artifact:
   - `music-player-extended-jars` → semua 5 versi
   - `music-player-extended-26.2` → 1 file untuk tester issue (contoh)
2. Buka tab **Actions → run terakhir → Artifacts**, unduh JAR yang dibutuhkan, lalu kirim ke tester (atau tempel link).
3. Untuk "rilis dev" yang permanen: jalankan workflow **`release`** lewat **Run workflow** (manual). Secara default hasilnya dibuat sebagai **pre-release** (`Dev build <sha>`), jadi aman untuk tester.

### Releasing

Push a tag (e.g. `git tag v1.3.0 && git push origin v1.3.0`) or run the **release** workflow manually (`workflow_dispatch`).
The workflow builds every Minecraft version, uploads a `music-player-extended-release` artifact and — on tag pushes — attaches the JARs to a GitHub Release.

> Tag `v*` = Release penuh. Manual dispatch = pre-release/dev build (bisa dimatikan lewat opsi `prerelease`).
> Disarankan: publish ke Modrinth sebagai **Beta** dulu sampai fix dikonfirmasi, baru naikkan ke **Release**.

## License & Credits

Licensed under the [Apache License 2.0](LICENSE).

- **Original Work:** Copyright 2017-2025 U-Team (https://u-team.info)
- **Extended Fork:** Copyright 2026 Naoticaa

Bug reports & feature requests: [GitHub Issues](https://github.com/Naotica2/Music-Player-Extended/issues)
