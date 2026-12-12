# Changelog

## v1.3.0
- Added Minecraft 26.4 support (`>=26.4 <26.5`) — Fabric API `0.169.3+26.4`, ModMenu `22.0.0-rc.1`, Fabric Loader `0.20.1`, Java 25
- Ported the GUI to the 26.4 render API: `Renderable#extractRenderState(GuiGraphicsExtractor)` (no mouse/partial-tick arguments), `AbstractButton#extractContents(GuiGraphicsExtractor)`, `GuiPipeline.TEXTURED` for texture blits, `NarratableEntry#narrationPriority(NarrationTrigger)`, the new `ScreenEvents.AfterExtract` signature, and single-argument `HudElement` lambdas. Older versions (1.21.11 – 26.3) keep their original code paths via Stonecutter.
- Fixed `GuiMixin` / `GuiGraphicsExtractor` overlay injection on 26.4 (`musicplayer.mixins.json` strips the mixin for `>=26.2`)
- Updated Fabric Loom to `1.19.7` (fixes the LWJGL `3.4.x-…-mojang` version parse crash on 26.4) and the Gradle wrapper to `9.9.4`
- Added release pipeline: `./gradlew buildAndCollect` collects every version JAR into `build/release/`, and the `release` GitHub Actions workflow publishes them on tag push / manual dispatch

### Audio (Linux / PipeWire / PulseAudio)
- Fixed the audio device conflict reported in [#2](https://github.com/Naotica2/Music-Player-Extended/issues/2): Lavaplayer's Java Sound output picked the **first available mixer**, which on Linux is a raw ALSA `DirectAudioDevice` (`plughw:CARD=...`). That made the mod grab the exclusive hardware device and mute Minecraft's own OpenAL output.
  - The default shared mixer ("Direct Audio Device" from *Sun*/*Oracle*, routed through the OS audio server) is now preferred, with automatic fallback when a line cannot be opened.
  - `AudioUtil` now lists the shared default mixer first in the device selector (`... (default)`).
  - Switching devices closes the previous line before resolving the new mixer, so the old device is released instead of staying busy.
  - The audio thread no longer dead-ends if the line is closed mid-write / `drain()`.
  - A saved device that no longer exists falls back to the default device instead of selecting a wrong one.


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
