# LiquidGlass Client

Client-side Fabric mod for **Minecraft Java Edition 1.21.8**.

The project starts with a Liquid Glass Click GUI built on the ReGlass rendering API. The codebase is organized around a small module registry so that combat, movement, render and visual features can be added independently.

## Development requirements

- JDK 21
- IntelliJ IDEA
- Fabric Loader
- Minecraft 1.21.8
- ReGlass 1.1.0 (Fabric, Minecraft 1.21.8)
- Gradle Wrapper (included)

## First milestone

- ReGlass-backed glass panels
- Right Shift opens the Click GUI
- Category navigation
- Module list and live enable/disable state
- NoHurtCam as the first working module
- Fabric Loom build and GitHub Actions build workflow

## Build

On Windows:

```powershell
.\\gradlew.bat build
```

Run the development client:

```powershell
.\\gradlew.bat runClient
```

The built mod jar is written to `build/libs/`.

## Notes

ReGlass is a required client-side dependency and is not bundled into this mod jar. Install ReGlass 1.1.0 for Minecraft 1.21.8 alongside this mod.

See [DEV_NOTES.md](DEV_NOTES.md), [BUILD_STATUS.md](BUILD_STATUS.md), and [CHANGELOG.md](CHANGELOG.md) for project notes.
