# Inventory Stealer (Fabric, Minecraft 26.3)

Server-side Fabric mod that adds a custom **Inventory Stealer** enchant.
Players do **not** need to install anything.

- If a player is killed with an item that has this enchant, their **entire inventory**
  (hotbar, main inventory, armor, offhand) drops on the ground, **even if `keepInventory` is on**.
  Their XP is wiped too (see `CLEAR_XP` in `StealerEvents.java`).
- After it takes someone's inventory, the item **destroys itself**.
- Works with melee and with projectiles (the bow/crossbow/trident that fired it is the item that breaks).

> Not compiled or tested by the author (the sandbox it was written in had no internet).
> If the build reports an error, paste it back and it can be fixed quickly - Minecraft's
> internal names move around between versions.

## Requirements
- Minecraft 26.3, Fabric Loader 0.19.5+, **Fabric API 0.160.5+26.3** (install it on the server too)
- Java 25

## Build
1. Install JDK 25 and Gradle 9.x (or copy `gradlew`, `gradlew.bat` and the `gradle/` folder from the
   official Fabric example mod into this folder).
2. In this folder run: `gradle build` (or `./gradlew build`)
3. Take `build/libs/inventorystealer-1.0.0.jar` (NOT the `-sources` jar).
4. Upload it to your server's `mods` folder (with Fabric API), then restart.

Versions are set in `gradle.properties`; check https://fabricmc.net/develop/ if one fails to resolve.

## Using the enchantment
It is a real enchantment, so it works like any vanilla one:
- `/enchant <player> inventorystealer:inventory_stealer` (tab-completes) on the item in their main hand
- Shows up as an enchanted book in the **creative menu**; combine a book with an item in an **anvil**
- Works on swords, axes, bows, crossbows, tridents and maces (see `data/inventorystealer/tags/item/stealer_enchantable.json`)

It is NOT in enchanting tables, villager trades or loot by default (it is meant to be rare). To make it
obtainable, add `inventorystealer:inventory_stealer` to the vanilla enchantment tags, e.g. a file
`data/minecraft/tags/enchantment/in_enchanting_table.json` with
`{"values": ["inventorystealer:inventory_stealer"]}` (also `tradeable`, `non_treasure`).

## How it works
The enchantment itself is a datapack file inside the mod jar. The mod hooks Fabric's `ALLOW_DEATH` event,
which fires before vanilla death handling and before the `keepInventory` gamerule is checked. If the killing
item has the enchantment, the victim's inventory is dropped right there, so vanilla has nothing left to keep,
and the item is removed from the killer.

## GitHub Actions
`.github/workflows/build.yml` builds on every push/PR and uploads the jar as a workflow artifact.
Push a tag such as `v1.0.0` to also publish a GitHub Release with the jar attached:

```
git tag v1.0.0
git push origin v1.0.0
```
