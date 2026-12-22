# Radiant Beacons

![Radiant Beacons](docs/banner.png)

A **vanilla+** NeoForge mod for Minecraft **26.4 and 26.4.1** that reworks the vanilla beacon. No new block, no fuel:

- **Mineral bonuses** – every mineral of the pyramid (iron, gold, emerald, diamond, netherite) gives its own bonus,
  in proportion to its share of the pyramid. Metals from other mods work through block tags.
- **5th pyramid layer** – an 11x11 layer under a full pyramid unlocks the **area effects**:
  no monster spawns, faster crops and villager discounts in the beacon's range.
- **Range preview** – see how far your beacon reaches.
- **Beacon stats** – an "i" in the beacon screen shows everything your pyramid gives.

Other versions: Minecraft 26.3 (`mc/26.3`), 26.2 (`mc/26.2`), 26.1, 26.1.1, 26.1.2 (`mc/26.1`, one jar for all three), 1.21.1 (`mc/1.21.1`). Fabric: 26.4 and 26.4.1 (`fabric/26.4`), 26.3 (`fabric/26.3`), 26.2 (`fabric/26.2`), 26.1, 26.1.1, 26.1.2 (`fabric/26.1`) and 1.21.1 (`fabric/1.21.1`).

Every feature can be turned off in the config. Work in progress: see [CHANGELOG.md](CHANGELOG.md).

## Building

```
./gradlew build              # jar in build/libs (take the one without -sources)
./gradlew runGameTestServer  # automated in-game tests
./gradlew runClient          # dev client
```

## License

[MIT](LICENSE)
