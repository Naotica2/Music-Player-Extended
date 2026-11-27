<div align="center">
  <img src="logo.png" alt="Music Player Extended" width="96" />
  <h1>Music Player Extended</h1>
  <p>Standalone multi-version Fabric music player mod for Minecraft <strong>1.21.11, 26.1.2, 26.2, and 26.3</strong>.</p>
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

![playlist view](https://cdn.modrinth.com/data/cached_images/2d4087fca5ded069094cb9898c9bd6ac75bf3091_0.webp)
*Playlist view*

![search & add track](https://cdn.modrinth.com/data/cached_images/67f3c0b9b27081591444c3551da6bca325b89112_0.webp)
*Search & add track*

![setting menu](https://cdn.modrinth.com/data/cached_images/5de992490185be6595f3305665d6ffc08acf6252_0.webp)
*Settings menu*

## Building from Source

Requires **JDK 21** (for `1.21.11`) and **JDK 25** (for `26.1.2`, `26.2`, `26.3`).

```bash
# Build all Minecraft versions
./gradlew build

# Build a specific Minecraft version
./gradlew :26.3:build
```

Compiled JARs are output to `versions/<mc_version>/build/libs/`.

## License & Credits

Licensed under the [Apache License 2.0](LICENSE).

- **Original Work:** Copyright 2017-2025 U-Team (https://u-team.info)
- **Extended Fork:** Copyright 2026 Naoticaa

Bug reports & feature requests: [GitHub Issues](https://github.com/Naotica2/Music-Player-Extended/issues)
