# Versions

This folder contains per-version builds/sources of TradeFinder.

## Structure

- `26.1.2/` — current source for Minecraft 26.1.2 (Fabric).
- Add more versions as separate folders (for example `1.21.1/`, `1.20.1/`) when ported.

## Notes

- Each version folder is intended to be a self-contained build for that Minecraft version.
- When porting, copy the closest version folder and update `gradle.properties`, `build.gradle`, and code as needed for that Minecraft/Fabric API version.
