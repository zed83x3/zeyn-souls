# Zeyn Souls (Fabric)

A Soul currency, chance-based mob rewards and a Soul Shop.

## Status: source only, not yet compiled
This project was written without a Java compiler, Gradle or network access to Minecraft/Fabric.
**No JAR has been built and nothing has been run in game.** No version is confirmed compatible yet.

| Check | Result |
|---|---|
| Java syntax parse (16 files) | passed |
| JSON/YAML parse, catalog list shape (184 entries) | passed |
| Compile 26.2 / 26.3 / 26.4 / 26.4.1 | **not run** |
| Server boot test | **not run** |
| In-game test | **not run** |

## Build the four JARs
**GitHub (no setup):** create a repository, upload everything in this folder (including the hidden
`.github` folder), then open **Actions**. Each version is compiled and booted on a real server
separately. A JAR is offered under *Artifacts* only if both steps pass. By running it you accept the
Minecraft EULA for the CI test server.

**On a computer:** install JDK 25 and Gradle 9.8.0, then `./build-all.sh` (JARs go to `dist/`).
The Gradle wrapper is not included; `gradle wrapper --gradle-version 9.8.0` creates it.

| Minecraft | Fabric API | Loader (minimum) |
|---|---|---|
| 26.2 | 0.161.2+26.2 | 0.19.3 |
| 26.3 | 0.170.0+26.3 | 0.19.5 |
| 26.4 | 0.169.4+26.4 | 0.20.0 |
| 26.4.1 | 0.170.1+26.4.1 | 0.20.0 |

Built with Loader 0.20.1, Loom 1.19.7, Java 25.

## Install
Install Fabric Loader, put Fabric API and the matching `Zeyn-Souls-<version>.jar` in `mods/`,
on both the server and each client.

## Use
- Press **O** for the shop (rebindable), or `/souls shop`.
- `/souls`, `/souls balance`: your balance.
- Operators: `/souls balance <player>`, `/souls add|remove|set <player> <amount>` (online players).

## Implemented
- Per-player balance stored in the player's data file; kept on death; never negative; no transfers.
- Server-side purchases with balance and inventory checks, session token, request numbering and a
  short cooldown against double buys.
- Shop: Ores (custom quantity, shift = 10), Blocks (64 per click), Items (fixed quantity), search,
  category tabs, preview, balance always visible.
- "+1 Soul" above the hotbar with a quiet pickup sound; custom purple icon.

## Drop chances (player kills)
| Chance | Mobs |
|---|---|
| 100% | wither, ender dragon (last player to hit it, if online) |
| 15% | elder guardian, warden, evoker, ravager |
| 10% | wither skeleton, hoglin, zoglin, ghast, piglin brute, shulker |
| 8% | zombified piglin, piglin, magma cube, blaze, breeze, vex, creaking, illusioner |
| 5% | cave spider, witch, enderman, vindicator, guardian, phantom, bogged |
| 2% | other hostile mobs, including frostbite |
| 0% | passive mobs, villagers, traders, golems |

Hostile mobs get at least 8% in the Nether and 10% in the End.

**Cave rule:** a naturally spawned Overworld mob that appears more than 5 blocks below the surface
has 5%, whatever its type (bosses stay 100%). This includes harmless bats and glow squid, which makes
them easy Soul sources. To stop that, check `chance == 0` before the cave override in `DropRules.onDeath`.
Spawner, egg and summoned mobs never get the cave rule (they use the normal table).
Mobs that existed before the mod was installed are not tagged as cave mobs.

## Design choices
- The reference image shows a quantity box on Cobblestone; the written rules fix blocks at 64,
  so only ores have one.
- Balance note: an anvil costs 12 Soul, while its 31 iron ingots would cost 93.

## Manual test checklist
Open the shop on each version; buy one ore, block and item; try with too little Soul and a full
inventory; die and relog and check `/souls`; restart the server; kill a cave mob and the dragon.
