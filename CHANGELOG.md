# Changelog

## v1.2.0
- Added Minecraft 26.3 support (Java 25, `Blaze3D` URI/path helpers, `InputConstants.Type.KEYBOARD`, removed `org.lwjgl.glfw`)
- Updated Fabric Loader (`0.20.1`), Fabric API, ModMenu, Fabric Loom (`1.17.21`), and `appdirs` (`1.5.0`) across Minecraft 1.21.11, 26.1.2, 26.2, and 26.3
- Updated Lavaplayer stack (`2.2.7-fix-j8`, `youtube-source e41dd95f8bd134b51e75080fb28cc805fecb431a-SNAPSHOT` with `Ios`/`Android`/`Web` client routing, `lavasrc 4.8.3`, `lavadsp 0.7.8`) and switched repository to `maven.lavalink.dev`, fixing YouTube skip/playback failures and SoundCloud search/playback
- Added consecutive track load-failure protection & exception logging in `TrackManager`, thread-safe playlist track loading, and Windows URL `Path.of` crash protection in Search screen
- Fixed `Keybinds in GUI` support across all Minecraft versions, added YouTube/SoundCloud search toggle, `Add All` results button, Enter-to-submit inputs, longer URL input support, and proper folder loading for local tracks
- Added persistent Audio Output Device selector and Speed/Pitch `1.0x` reset buttons in Settings
- Fixed `GuiMixin` packaging on 26.2+, `ScreenUtil` compatibility, playlist/track loading race and bounds bugs, volume slider recreation on track change, overlay duration edge cases, JSON error recovery, and `de_de` keybind category translation key

## v1.1.0
- Added Minecraft 26.2 (Chaos Cubed) support
- Added Minecraft 1.21.11 support
- Removed owo-lib dependency — GUI is now fully standalone using native widgets
- Multi-version builds via Stonecutter (26.1.x & 26.2 from one codebase)

## v1.0.0
- Initial release for Minecraft 26.1.x (Fabric)
