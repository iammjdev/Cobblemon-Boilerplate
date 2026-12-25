# Cobblemon Multi-Loader Template

![Fabric](https://img.shields.io/badge/Fabric-1.21.1-dbcaab?style=for-the-badge&logo=curseforge) ![NeoForge](https://img.shields.io/badge/NeoForge-1.21.1-e08328?style=for-the-badge&logo=curseforge) ![Cobblemon](https://img.shields.io/badge/Cobblemon-1.7.3+-cb303c?style=for-the-badge)

A clean, ready-to-use template for creating Cobblemon mods that run on both **Fabric and NeoForge** simultaneously.

## Key Features

- **Cross-Platform by Design**: Write your code once in the `common` module, and it works on both Fabric and NeoForge.
- **Modern Networking**: Uses Minecraft 1.21.1's `CustomPacketPayload` system for future-proof networking.
- **Simple Configuration**: A straightforward JSON-based config system is included out of the box.
- **Kotlin Interop**: Seamlessly listen to Cobblemon's Kotlin events from your Java code.
- **Effortless Publishing**: Publish to CurseForge and Modrinth with a single Gradle command.

## Requirements

- **JDK 21**. Gradle itself must run on it, so make sure `JAVA_HOME` points to a JDK 21 (check with `./gradlew --version`).

## Getting Started

1. **Configure Your Mod**:
   - Run the setup script once from the project root. It renames the mod ID, packages, classes and metadata for you:
     ```
     java SetupMod.java my_mod com.yourdomain.mymod "My Mod" "Your Name"
     ```
   - Edit `gradle.properties` to change your `mod_version`, `mod_description`, and other details later.
   - Choose a license for your mod: the script sets `LICENSE.txt` and `mod_license` to "All rights reserved".
2. **Start Coding**:
   - Place your shared code in `common/src/main/java/`.
3. **Test**:
   - Run `./gradlew :fabric:runClient` or `./gradlew :neoforge:runClient`.
   - For a dedicated server, run `./gradlew :fabric:runServer` or `./gradlew :neoforge:runServer`. The dev server may not exit after `stop`: once the world is saved, press Ctrl+C.
4. **Build**:
   - Run `./gradlew build` to create your mod JARs in `fabric/build/libs/` and `neoforge/build/libs/`.
5. **Publish** (optional):
   - Copy `.env.template` to `.env` and set `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN`. Both are required: without them, publishing is only a dry run.
   - Set `DISCORD_WEBHOOK` to announce releases on Discord, or delete that line to skip it.
   - Set `modrinth_id` and `curseforge_id` in `gradle.properties` to your project IDs.
   - Write your release notes in `CHANGELOG.md`, then run `./gradlew build publishMods`.

To target only one loader, set `enabled_platforms` in `gradle.properties` to `fabric` or `neoforge`.

## Project Structure

```
.
├── common/      # Shared code for both loaders
├── fabric/      # Fabric-specific implementation
└── neoforge/    # NeoForge-specific implementation
```

## License

This template is released under [CC0 1.0](LICENSE.txt): use it for any mod, no credit required.

## Need Help?

Join the [Nova Co. Discord](https://discord.gg/gUAA4vjHjw) for support and questions.
