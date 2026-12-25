# Cobblemon multi-loader template

![Fabric](https://img.shields.io/badge/Fabric-1.21.1-dbcaab?style=for-the-badge&logo=curseforge) ![NeoForge](https://img.shields.io/badge/NeoForge-1.21.1-e08328?style=for-the-badge&logo=curseforge) ![Cobblemon](https://img.shields.io/badge/Cobblemon-1.7.3+-cb303c?style=for-the-badge)

Use this template to make a Cobblemon mod for both Fabric and NeoForge. You write shared code in the `common` module, and each loader has a small module of its own.

## What's included

- An example item and its creative tab
- A `/<mod_id> reload` command for operators (permission level 2)
- A JSON config file, saved as `config/<mod_id>.json`
- Listeners for two Cobblemon events (Pokémon captured, Pokémon sent out), written in Java
- A client-to-server packet using Minecraft's `CustomPacketPayload`, with a codec test
- A mixin on the title screen
- A platform helper built on Architectury's `@ExpectPlatform`
- A GitHub Actions workflow that builds your mod
- Publishing to Modrinth and CurseForge through Gradle

## In game

I took these screenshots in the Fabric development client before running the setup script, so they still say "Example Mod".

The example item has its own creative tab:

![Creative inventory showing the Example Mod tab with the green example item](docs/images/creative-tab.png)

This is the chat after I ran `/example_mod reload` and sent the example packet to the server:

![Chat showing "Configuration reloaded successfully!" and "The server received: Hello from the client"](docs/images/command.png)

The template has no keybind or button that sends the packet. Call `ModNetwork.sendExamplePacketToServer("...")` from your client code.

## Versions

| Component | Version |
| --- | --- |
| Minecraft | 1.21.1 |
| Java | 21 |
| Cobblemon | 1.7.3 |
| Architectury API | 13.0.8 |
| Fabric Loader / Fabric API | 0.17.3 / 0.116.7 |
| NeoForge | 21.1.214 |
| Gradle (wrapper, no install needed) | 8.12.1 |

## Before you start

Install [Git](https://git-scm.com/) and a JDK 21, such as [Temurin](https://adoptium.net/temurin/releases/?version=21). Gradle itself has to run on JDK 21, so point `JAVA_HOME` at it. Change the path below to match your installation.

Windows (PowerShell):

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

macOS or Linux:

```bash
export JAVA_HOME=/path/to/jdk-21
export PATH="$JAVA_HOME/bin:$PATH"
```

These settings last until you close the terminal. `java -version` should report 21.

On Windows, type `.\gradlew` wherever this guide says `./gradlew`.

## Set up your mod

### 1. Clone the template

```bash
git clone https://github.com/iammjdev/Cobblemon-Boilerplate.git my_mod
cd my_mod
```

To start your own Git history, delete the template's `.git` folder and initialize a new one.

Windows (PowerShell):

```powershell
Remove-Item -Recurse -Force .git
git init
```

macOS or Linux:

```bash
rm -rf .git
git init
```

### 2. Run the setup script

Run it once, from the project root:

```bash
java SetupMod.java my_mod com.yourdomain.mymod "My Mod" "Your Name"
```

| Argument | Example | Rules |
| --- | --- | --- |
| Mod ID | `my_mod` | 2 to 64 lowercase letters, digits or underscores, starting with a letter |
| Package | `com.yourdomain.mymod` | At least two lowercase parts, no Java keywords |
| Mod name | `"My Mod"` | No quotes, backslashes or `?` |
| Author | `"Your Name"` | Same as the mod name |

The script renames the packages, classes, asset folders and metadata. It also replaces `LICENSE.txt` with an "All rights reserved" notice under your name, and removes files meant only for the template author: the donation link in `.github/FUNDING.yml` and the `discord_notify.yml` and `template_check.yml` workflows.

If your terminal can't pass a character such as `é`, use a plain letter for now. Afterwards, write it in `gradle.properties` as a unicode escape, for example `Pok\u00e9mon`.

### 3. Finish the details

1. Set `mod_description` and `mod_version` in `gradle.properties`.
2. Choose a license. Update both `LICENSE.txt` and `mod_license`.
3. In `fabric/src/main/resources/fabric.mod.json`, change the `homepage` value and remove the `another-mod` suggestion.
4. Replace `icon.png` in `common/src/main/resources/assets/<mod_id>/`.
5. Delete `SetupMod.java`.
6. Replace this README with one for your mod.

### 4. Build

```bash
./gradlew build
```

The first build downloads Minecraft and the dependencies, so it takes a while. Your JARs end up here:

- `fabric/build/libs/`
- `neoforge/build/libs/`

## Run your mod in development

| Task | Fabric | NeoForge |
| --- | --- | --- |
| Game client | `./gradlew :fabric:runClient` | `./gradlew :neoforge:runClient` |
| Dedicated server | `./gradlew :fabric:runServer` | `./gradlew :neoforge:runServer` |

The first server start stops and asks you to accept the Minecraft EULA. Set `eula=true` in the `eula.txt` it creates (under `fabric/run/` or `neoforge/run/`) and start it again.

The dev server may not exit after `stop`. Once the world is saved, press Ctrl+C.

## Project layout

```
.
├── common/     Shared code, assets, mixins and tests
├── fabric/     Fabric entrypoints and fabric.mod.json
└── neoforge/   NeoForge entrypoint and neoforge.mods.toml
```

Inside `common/src/main/java/<your/package>/`:

| Folder | Put here |
| --- | --- |
| `registry/` | Items and other registered content |
| `command/` | Commands |
| `config/` | Config fields and loading |
| `event/` | Cobblemon event listeners |
| `network/` | Packets |
| `mixin/` | Mixins |
| `util/` | Platform helpers |

Write new features in `common`. Use the loader modules only for code that needs a Fabric or NeoForge API.

The server can't trust packet data, because a modified client can send anything. Check permissions, distance and cooldowns in your packet handler before changing game state.

## Optional: LuxAPI

[LuxAPI](https://github.com/Nova-Co/LuxAPI) is my MIT-licensed Kotlin library for Cobblemon mods. It covers commands, chest GUIs, player utilities, data storage and many Cobblemon features such as world bosses and dialogue. The template doesn't include it, so add it only if you want those tools.

![Animated LuxAPI promo: commands, menus and bosses for Cobblemon mods](docs/images/luxapi-promo.webp)

### The `/reload` command, with and without it

Without LuxAPI, the template builds the command with Brigadier (`command/ModCommands.java`):

```java
dispatcher.register(Commands.literal(ExampleMod.MOD_ID)
        .requires(source -> source.hasPermission(2)) // Require OP level 2
        .then(Commands.literal("reload")
                .executes(cmd -> {
                    // Reload the config when the command is run
                    if (!ModConfig.load()) {
                        cmd.getSource().sendFailure(Component.literal("Failed to reload the configuration, see the server log for details."));
                        return 0;
                    }
                    cmd.getSource().sendSuccess(() -> Component.literal("Configuration reloaded successfully!"), true);
                    return 1;
                }))
);
```

With LuxAPI, you describe it with annotations:

```java
package com.yourname.yourmod.command;

import com.novaco.luxapi.commons.command.annotation.Command;
import com.novaco.luxapi.commons.command.annotation.SubCommand;
import com.novaco.luxapi.commons.command.sender.CommandSender;
import com.yourname.yourmod.config.ModConfig;

@Command(name = "example_mod")
public class LuxReloadCommand {

    // LuxAPI needs one method for the command without a sub-command
    public void usage(CommandSender sender) {
        sender.sendMessage("Usage: /example_mod reload");
    }

    @SubCommand(name = "reload", permission = "example_mod.reload")
    public void reload(CommandSender sender) {
        sender.sendMessage(ModConfig.load()
                ? "Configuration reloaded successfully!"
                : "Failed to reload the configuration, see the server log for details.");
    }
}
```

Register it in `ExampleModFabric.onInitialize()`, and remove the `ModCommands.register()` call in `ExampleMod`:

```java
FabricCommandManager commands = new FabricCommandManager();
commands.register(new LuxReloadCommand());
CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> commands.setDispatcher(dispatcher));
```

The permissions differ. With this LuxAPI version, a player needs the `example_mod.reload` permission or OP level 4, and the console needs level 2.

### Dependencies for development

Add to `common/build.gradle`:

```groovy
dependencies {
    implementation "io.github.nova-co:commons:1.10.0"
}
```

Add to `fabric/build.gradle`:

```groovy
dependencies {
    implementation "io.github.nova-co:commons:1.10.0"
    implementation "io.github.nova-co:core:1.10.0:official"
    implementation "io.github.nova-co:cobblemon:1.10.0:official"
    modImplementation("io.github.nova-co:fabric:1.10.0") {
        exclude group: "io.github.nova-co"
        // Without this, Fabric API modules for 1.21.3 get pulled in and the game crashes
        exclude group: "net.fabricmc.fabric-api"
    }
}
```

I ran this command in the Fabric development client on Cobblemon 1.7.3. LuxAPI's `cobblemon` module is built for Cobblemon 1.8, so its Cobblemon features may not work on 1.7.3. I haven't tried NeoForge.

These lines don't bundle LuxAPI into your release JAR, so don't publish with them alone. See the [installation guide](https://github.com/Nova-Co/LuxAPI#installation) for bundling, and test the built JAR in a normal game first.

## Build for one loader

Set `enabled_platforms` in `gradle.properties` to `fabric` or `neoforge`. The default is `fabric,neoforge`.

## GitHub Actions

`build.yml` builds every push to `main` or `master` and every pull request, then uploads the JARs as an artifact.
## Publishing

1. Copy `.env.template` to `.env`.
2. Set `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN`. If either is missing, publishing is a dry run.
3. Set `DISCORD_WEBHOOK` to announce releases, or delete that line.
4. Set `modrinth_id` and `curseforge_id` in `gradle.properties`.
5. Write your release notes in `CHANGELOG.md`.
6. Run `./gradlew build publishMods`. This uploads a stable release.

Git ignores `.env`. Keep your tokens out of commits.

## Troubleshooting

| Problem | Fix |
| --- | --- |
| The setup script or Gradle complains about the Java version | Point `JAVA_HOME` at JDK 21. `./gradlew --version` shows which one Gradle uses. |
| `mod_id in gradle.properties is not 'example_mod'` | The script has already run. Clone a fresh copy to start over. |
| The server stays open after `stop` | Wait for the world to save, then press Ctrl+C. |

## License

The template is released under [CC0 1.0](LICENSE.txt), so you can use it for any mod without giving credit.

## Help

Ask on the [Nova Co. Discord](https://discord.gg/gUAA4vjHjw).

## Support

If the template saved you setup time, a tip helps me keep it updated.

[![Support me on Ko-fi](https://img.shields.io/badge/Ko--fi-Support_me-FF5E5B?style=for-the-badge&logo=kofi&logoColor=white)](https://ko-fi.com/iammjdev)
