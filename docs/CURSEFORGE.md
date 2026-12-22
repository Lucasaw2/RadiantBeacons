# CurseForge project page

Everything to paste when creating the project on https://authors.curseforge.com (Create Project -> Mods).

## Name
Radiant Beacons

## Summary (max 250 characters)
Vanilla+ beacon rework: mixed pyramids where every mineral gives its own bonus, a 5th layer with area effects (no monster spawns, faster crops, villager discounts), netherite effects, a range preview and beacon stats.

## Categories
Main: **Utility & QoL** — also: **Miscellaneous**, **Farming**

## Logo
`src/main/resources/logo.png` (512x512 PNG, square, not WebP: CurseForge shows avatars at 400x400 and scales it down)

## Images (Images tab, each under 2 MB)
- `docs/banner.png` – banner (also at the top of the description)
- `docs/screenshots/pyramid.png` – a mixed pyramid and its beam
- `docs/screenshots/pyramid_top.png` – the same pyramid from above
- `docs/screenshots/beacon_screen.png` – the Netherite tab of the beacon screen
- `docs/screenshots/beacon_stats.png` – the beacon stats tooltip
- `docs/screenshots/range_preview.png` – the range preview seen from the sky
- `docs/screenshots/villager_discount.png` – a villager's prices in the zone
- `docs/screenshots/crops_start.png` + `crops_end.png` – wheat inside (left) and outside (right) the zone
- `docs/gifs/crops.gif` – the wheat growing, sped up

## Licence
MIT

## Source / Issues links
- Source: https://github.com/Lucasaw2/RadiantBeacons
- Issues: https://github.com/Lucasaw2/RadiantBeacons/issues

## Relations (Relations tab)
- NeoForge files: none
- Fabric files: Required **Fabric API** and **Forge Config API Port**
- Optional: none

## Rules checked (2026-12-14, CurseForge Moderation Policies of 2026-10-22)
- Name, summary and description in English, different from each other, no game name or version number in the name.
- The description says what the mod changes; links to other sites (GitHub) only at the bottom; no download links elsewhere.
- Every file needs a changelog; tag every game version and the NeoForge loader.
- Images and art are our own (drawn by `tools/DrawArt.java`, screenshots from the game).

## Description
Paste `docs/curseforge-description.md` in the description editor (Markdown mode). Its images come from the GitHub
repository, so the repository must be public and pushed first.

## File upload
- File: `jars/<NeoForge or Fabric>/<Minecraft version>/radiant-beacons-<loader>-<version>+mc<Minecraft version>.jar` (built on the branch of that version: `main` = NeoForge 26.4, `mc/26.3`, `mc/26.2`, `mc/26.1`, `mc/1.21.1`, `fabric/26.4`, `fabric/26.3`, `fabric/26.2`, `fabric/26.1`, `fabric/1.21.1`)
- Display name: `Radiant Beacons <version> (<Minecraft version>)` for NeoForge, `Radiant Beacons <version> (Fabric <Minecraft version>)` for Fabric
- Release type: Beta for NeoForge 26.4 (its NeoForge is still in beta), Release for every Fabric file, Release for the others (a project needs at least one Release file to show in the CurseForge App)
- Game versions: the branch's version (`mc/26.1` and `fabric/26.1`: tick 26.1, 26.1.1 and 26.1.2; `main` and `fabric/26.4`: tick 26.4 and 26.4.1, tested on both) — Mod loader: NeoForge or Fabric — Java 25 (Java 21 for 1.21.1) — Environment: Client & Server
- Changelog (required by CurseForge): copy the section of that version in `CHANGELOG.md`

---

## Description en français (si tu veux la mettre en dessous)

**Radiant Beacons** retravaille la balise, dans l'esprit vanilla : aucun nouveau bloc, aucun carburant. Chaque minerai
de la pyramide donne son bonus, selon sa part : le **fer** augmente la portée, l'**or** fait durer les effets, le
**diamant** donne un niveau d'effet en plus, l'**émeraude** renforce les effets de zone et la **netherite** débloque
4 nouveaux effets (Vision nocturne, Résistance au feu, Chute lente, Saturation). Un **5e niveau** de pyramide (11x11)
active les **effets de zone** : plus d'apparition de monstres, plantes deux fois plus rapides et réductions chez les
villageois. Un **aperçu de la portée** montre la zone dans le monde, et un **« i »** dans l'écran de la balise affiche
toutes ses stats. Tout se désactive dans la config. Traduit en 9 langues.

## Future versions (ideas)
- Maybe a Mod Menu config button on Fabric.
