<div align="center">

# Boosters

**Server-wide boosters that players buy and everyone benefits from.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/Boosters?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/boosters)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/Boosters/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/Boosters/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/14269?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/Boosters/14269)
[![Players](https://img.shields.io/bstats/players/14269?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/Boosters/14269)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/boosters) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Server-wide.** A booster applies to every online player, not only the buyer, so it is an EULA-friendly store item.
- **Any effect.** Sell multipliers, resource boosts or anything else the eco effects system can do.
- **Queueing and merging.** Boosters of the same category queue up, and matching boosters merge into a longer one.
- **A booster condition.** `is_booster_active` lets effects in other eco plugins check for a running booster.
- **Config files.** Each booster is its own file, with its own duration, messages and effects.

## Buy

| | |
| --- | --- |
| **Boosters** | [EcoHub](https://ecohub.wiki/resources/boosters), [SpigotMC](https://www.spigotmc.org/resources/99928/), [BuiltByBit](https://builtbybit.com/resources/23943/), [VoxelShop](https://polymart.org/resource/2036) or [McModels](https://mcmodels.net/products/16913/boosters/) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put Boosters and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/boosters) covers everything. Good places to start:

- [How to Make a Booster](ecohub/boosters/how-to-make-a-custom-booster.md)
- [PlaceholderAPI](ecohub/boosters/placeholderapi.md)
- [Commands and Permissions](ecohub/boosters/commands-and-permissions.md)
- [Plugin Config](ecohub/boosters/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/Boosters
cd Boosters
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:Boosters:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

Boosters is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
