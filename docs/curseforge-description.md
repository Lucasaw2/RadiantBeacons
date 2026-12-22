![Radiant Beacons](https://raw.githubusercontent.com/Lucasaw2/RadiantBeacons/main/docs/banner.png)

**Radiant Beacons** is a **vanilla+** rework of the beacon. No new block, no fuel, no new menu to learn: the minerals you put in the pyramid finally matter, a 5th layer turns your beacon into the heart of your base, and you can see what it does.

### 📦 Versions
| Loader | Minecraft | Also needs |
|---|---|---|
| **NeoForge** | 1.21.1, 26.1, 26.1.1, 26.1.2 (one file), 26.2, 26.3, 26.4 and 26.4.1 (one file, beta) | — |
| **Fabric** | 1.21.1, 26.1, 26.1.1, 26.1.2 (one file), 26.2, 26.3, 26.4 and 26.4.1 (one file) | [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api), [Forge Config API Port](https://www.curseforge.com/minecraft/mc-mods/forge-config-api-port) |

Same features, balance and translations on every version. Install it on the **client and the server**.

### 💎 Mixed pyramids: every mineral counts
Build your pyramid with any mix of iron, gold, emerald, diamond and netherite blocks. Each mineral gives its own bonus, **in proportion to its share of the pyramid**: half iron gives half the iron bonus.

| Mineral | Bonus (full pyramid of it) |
|---|---|
| **Iron** | **+50% range** |
| **Gold** | effects last **+60 seconds** after you leave the range |
| **Emerald** | **stronger area effects** (up to ×2) |
| **Diamond** | **+1 level** to the primary effect (Haste II → Haste III), from 50% diamond |
| **Netherite** | unlocks **4 new primary effects**, from 20% netherite |

Metals and gems from other mods count too (steel, silver, tin, ruby... through the common `c:storage_blocks/*` tags).

![A mixed pyramid](https://raw.githubusercontent.com/Lucasaw2/RadiantBeacons/main/docs/screenshots/pyramid.png)

### 🔥 Netherite effects
With at least **20% netherite** in the pyramid, a **Netherite** tab opens on the left of the beacon screen with 4 new primary effects: **Night Vision** (it never blinks), **Fire Resistance**, **Slow Falling** and **Saturation**. Like the vanilla effects, they work with Regeneration or with their own level II. The tab shows how much netherite your pyramid has.

![The Netherite tab](https://raw.githubusercontent.com/Lucasaw2/RadiantBeacons/main/docs/screenshots/beacon_screen.png)

### 🏛️ The 5th layer and its area effects
Add an **11x11 layer** under a full 4-layer pyramid: the beacon reaches **level 5** (base range 60 blocks, longer effects) and unlocks its **area effects**, everywhere in its range:

- **No monster spawns** (natural spawns only: spawners and spawn eggs still work)
- **Faster plants**: crops, saplings, sugar cane, cactus, bamboo, berries, nether wart, cocoa, vines... grow **twice as fast** (modded crops too, through `c:crops`)
- **Villager discounts**: **20% off** every trade

Emerald makes them stronger: with a full emerald pyramid, plants grow **3 times as fast** and villagers give **40% off**.

![Wheat inside (left) and outside (right) the beacon's range](https://raw.githubusercontent.com/Lucasaw2/RadiantBeacons/main/docs/gifs/crops.gif)

![Villager discounts](https://raw.githubusercontent.com/Lucasaw2/RadiantBeacons/main/docs/screenshots/villager_discount.png)

### 👁️ Range preview
Look at a beacon: its zone appears as a frame in the world (**green** when the area effects work), with a line on the ground at the border, and its level and range above the hotbar. No more guessing where the effects stop.

![Range preview](https://raw.githubusercontent.com/Lucasaw2/RadiantBeacons/main/docs/screenshots/range_preview.png)

### ℹ️ Beacon stats
Move the mouse over the small **"i"** of the beacon screen to see everything your pyramid gives: level, range, effect duration, area effects with their strength, netherite, and the share of each mineral. It stays inside the beacon window, so it never goes under JEI.

![Beacon stats](https://raw.githubusercontent.com/Lucasaw2/RadiantBeacons/main/docs/screenshots/beacon_stats.png)

### ⚙️ Config & datapacks
**Every feature can be turned off**, one by one: mineral bonuses, 5th layer, netherite effects, each area effect, range preview and beacon stats. Every number can be changed (iron, gold, emerald and diamond bonuses, netherite share, crop speed, discount).

- Gameplay: `config/radiantbeacons-synced.toml` — decided by the server and sent to the players (before Minecraft 26.3 on NeoForge: `serverconfig/radiantbeacons-server.toml` in each world; before 26.4 on Fabric: `config/radiantbeacons-server.toml`)
- Client: `config/radiantbeacons-client.toml` (range preview, beacon stats)
- Datapacks: which blocks count as each mineral (`radiantbeacons:beacon_minerals/*` block tags) and which plants grow faster (`radiantbeacons:area_growth`)

### 🌍 Languages
English, Français, Deutsch, Español, Italiano, Português (Brasil), Русский, Українська, 简体中文.

### Licence
**MIT** — source code on [GitHub](https://github.com/Lucasaw2/RadiantBeacons).

### 🐞 Bugs & ideas
Found a bug or have an idea? Open an issue on [GitHub](https://github.com/Lucasaw2/RadiantBeacons/issues).
