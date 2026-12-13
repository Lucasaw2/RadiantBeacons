# Changelog

## 0.1.0 (in progress)

- Project setup: config with an on/off switch per feature, translations in 9 languages, automated GameTests.
- Mineral bonuses, in proportion to each mineral's share of the pyramid:
  - iron: more range (full iron pyramid: +50%),
  - gold: effects last longer after leaving the range (full gold pyramid: +60 seconds),
  - diamond: the primary effect gets one more level when diamond is at least half of the pyramid.
  Metals and gems from other mods count through the `c:storage_blocks/*` tags (steel, silver, ruby...).
- 5th pyramid layer: an 11x11 layer under a full pyramid gives level 5, with a base range of 60 blocks and longer
  effects. Level 5 is the level that will unlock the area effects.
