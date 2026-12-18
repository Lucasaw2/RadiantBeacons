# Changelog

## 0.1.0 – 2026-12-14

- First release. A config with an on/off switch for every feature, and translations in 9 languages.
- Fabric version: needs Fabric API and Forge Config API Port (it gives Fabric the same config files as NeoForge).
- Mineral bonuses, in proportion to each mineral's share of the pyramid:
  - iron: more range (full iron pyramid: +50%),
  - gold: effects last longer after leaving the range (full gold pyramid: +60 seconds),
  - diamond: the primary effect gets one more level when diamond is at least half of the pyramid.
  Metals and gems from other mods count through the `c:storage_blocks/*` tags (steel, silver, ruby...).
- 5th pyramid layer: an 11x11 layer under a full pyramid gives level 5, with a base range of 60 blocks and longer
  effects. Level 5 unlocks the area effects below.
- Area effects of a level-5 beacon, in its whole range (each one can be turned off):
  - no monster spawns (natural spawns only: spawners and spawn eggs still work),
  - faster plants: crops, saplings, sugar cane, cactus, bamboo, berries, nether wart, cocoa, vines... grow twice as
    fast (block tag `radiantbeacons:area_growth`, modded crops through `c:crops`),
  - villager discounts: 20% off every trade.
- Emerald makes the area effects stronger: a full emerald pyramid makes plants grow 3 times as fast and gives 40% off.
- Netherite: with at least 20% netherite in the pyramid, a new "Netherite" tab of the beacon screen (which shows the pyramid's netherite share) unlocks 4 more
  primary effects: Night Vision (never blinks), Fire Resistance, Slow Falling and Saturation. Like the vanilla primary
  effects, they can be combined with Regeneration or their own level II at level 4.
- Range preview: look at a beacon to see its zone as a frame in the world (green when the area effects work), a line on
  the ground at the border, and its level and range above the hotbar. Can be turned off in the client config.
- Beacon stats: an "i" in the beacon screen. The mouse over it shows the level, range, effect duration, area effects
  (with their strength) and the share of each mineral. It stays inside the beacon window, so it never goes under JEI.
  Can be turned off in the client config.
