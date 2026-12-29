<h1><img src="assets/brand/icon.png" width="56" height="56" align="absmiddle" alt=""> Cultivera (农厨纪元)</h1>

[简体中文](README.md) · **English**

![Cultivera (农厨纪元) project cover](assets/brand/cover.png)

> **The brewing overhaul is incompatible with old saves.** Use a new world and keep existing worlds on their original version. See the [release notes](docs/BREWING_CHANGES.md).

Cultivera (`cvera`) connects farming, cooking and brewing to Machinera's FE power grid and pipes. Version `4.2.0` includes five wild crops, eight hybrids, ten base machines and food containers. Installing Farmer's Delight makes all fifteen machines available.

## Gallery

The cellar screens were captured on NeoForge 1.21.1 with Ecolera. The machine wall predates the brewing overhaul. Click an image to view it at full size.

<table>
  <tr>
    <td align="center">
      <a href="docs/gallery/01-machine-wall.png"><img src="docs/gallery/01-machine-wall.png" alt="Earlier machine wall" width="260"></a><br>
      Earlier machine wall
    </td>
    <td align="center">
      <a href="docs/gallery/en/01-organic-chamber.png"><img src="docs/gallery/en/01-organic-chamber.png" alt="Organic Chamber" width="260"></a><br>
      Organic Chamber
    </td>
    <td align="center">
      <a href="docs/gallery/en/02-electric-pot.png"><img src="docs/gallery/en/02-electric-pot.png" alt="Electric Pot" width="260"></a><br>
      Electric Pot
    </td>
  </tr>
  <tr>
    <td align="center">
      <a href="docs/gallery/en/07-barrel.png"><img src="docs/gallery/en/07-barrel.png" alt="Barrel" width="260"></a><br>
      Barrel
    </td>
    <td align="center">
      <a href="docs/gallery/en/08-distiller.png"><img src="docs/gallery/en/08-distiller.png" alt="Distiller" width="260"></a><br>
      Distiller
    </td>
    <td align="center">
      <a href="docs/gallery/en/09-industrial-brewer.png"><img src="docs/gallery/en/09-industrial-brewer.png" alt="Industrial Brewer with Ecolera" width="260"></a><br>
      Industrial Brewer with Ecolera
    </td>
  </tr>
</table>

<details>
<summary>More screenshots</summary>

<table>
  <tr>
    <td align="center">
      <a href="docs/gallery/en/03-juicer.png"><img src="docs/gallery/en/03-juicer.png" alt="Juicer" width="260"></a><br>
      Juicer
    </td>
    <td align="center">
      <a href="docs/gallery/en/04-iron-barrel.png"><img src="docs/gallery/en/04-iron-barrel.png" alt="Iron Barrel" width="260"></a><br>
      Iron Barrel
    </td>
    <td align="center">
      <a href="docs/gallery/en/10-rectifier.png"><img src="docs/gallery/en/10-rectifier.png" alt="Rectifier" width="260"></a><br>
      Rectifier
    </td>
  </tr>
</table>

</details>

## Installation and compatibility

Install matching builds of Cultivera and Machinera (4.2.0 or later in the 4.x series) on both the client and the dedicated server. Farmer's Delight and Kaleidoscope Cookery are optional. Keep optional mod selections and versions identical on both sides in multiplayer. SHA-256 checksums for build dependencies are recorded in [gradle/dependencies.properties](gradle/dependencies.properties).

| Target | Java | Loader | Farmer's Delight (optional) |
| --- | ---: | --- | --- |
| Forge 1.19.2 | 17 | 43.5.0 | [1.2.4](https://www.curseforge.com/minecraft/mc-mods/farmers-delight/files/5051241) |
| Forge 1.20.1 | 17 | 47.4.28 | [1.3.4](https://www.curseforge.com/minecraft/mc-mods/farmers-delight/files/8765179) |
| NeoForge 1.21.1 | 21 | 21.1.265 | [1.3.4](https://www.curseforge.com/minecraft/mc-mods/farmers-delight/files/8765184) |
| NeoForge 26.1.2 | 25 | 26.1.2.128 | Not yet integrated |
| NeoForge 26.2 | 25 | 26.2.0.95 | Not yet integrated |

Forge 1.20.1 and NeoForge 1.21.1 also support [Kaleidoscope Cookery](https://modrinth.com/mod/kaleidoscope-cookery) 1.7.x and 1.8.x. Install either cooking mod to unlock the Kitchen Base and all three appliances. When both are installed, select recipes from either mod on the same machine. Only Farmer's Delight enables the Soil Enricher. The ten base machines remain available without either mod.

All five targets support JEI, EMI ([EMI Port Forward](https://modrinth.com/mod/TfSvU3a3) on 26.x), Curios, Jade, The One Probe, WTHIT (with matching Bad Packets), Wikiera, and Ecolera. Back up your world and check stored items before adding or removing optional food mods; see [docs/optional.md](docs/optional.md) for details.

## Wikiera

Press `H` by default to open the encyclopedia. Start with Crop breeding in Machinera, then open Field breeding in Cultivera. Follow a bottle or toasted chip to its recipe, or open the Brewing guide for cask finishes, food pairings and alcohol. Each industrial brew has its own ingredient and rectification tables. Sneak and use the Era Handbook on a crop to open the corresponding page.

[Crop breeding](docs/gallery/en/11-wiki-crop-breeding.png) · [Field breeding](docs/gallery/en/12-wiki-field-breeding.png) · [Brewing guide](docs/gallery/en/13-wiki-brewing.png)

[Toasted chips and blends](docs/gallery/en/14-wiki-casks.png) · [Industrial brewing and culture medium](docs/gallery/en/15-wiki-industrial.png) · [Diareed forms](docs/gallery/en/16-wiki-diareed.png)

## Core features

1. Look for grapes, hops, corn, sorghum and flax in the wild. Craft a Pollination Brush with a stick, a feather and string. Collect pollen from a flowering or ripe plant. Put the loaded brush in your off hand and inspect a mother plant with the Cropnalyzer. Adjust the canopy or the block under the farmland before pollinating. Some Machinera crops on crop sticks can supply pollen too.
2. Right-click a ripe pollinated plant with an empty hand to collect its offspring. Use shears to forgo the crop and save the mother's line instead. For Lantern Fruit in produce mode, shears collect the whole cluster. Sneak while shearing to save seeds. Breed successive generations on crop sticks. Once all traits are stable, including flavor if present, you can propagate the line in bulk. Enable field mode on the Crop Harvester to gather produce. It skips pollinated plants and reserved parents. The Organic Chamber still propagates ordinary samples.
3. One bunch of Juicy Grapes yields 250 mB of juice. For late harvest wine, leave late-ripening grapes on the vine. Milling sorghum yields two portions of flour, while brewing sorghum takes just three grains per batch of mash. Cook grains into porridge or mix sweet sorghum syrup with dewberry juice for punch. Fill a Meal Flask with juice, purée or porridge. Add four glass bottles per batch to a barrel. Toasted wood chips add aromas during aging. Use a book in your main hand on either barrel to read the cellar journal. Use it again to advance, or sneak to go back. For ethanol, connect an industrial brewer to a rectifier. Beverage bottles and mash stay out of the fuel line.
4. Place the Electric Pot, Electric Board or Electric Skillet on a powered Kitchen Base. Select a preset, supply ingredients from above, tools or containers from the left, and oil or soup buckets from the front. Extract results below the base. Adjust flexible recipes by left- or right-clicking an ingredient preview.

[Addon development and datapacks](docs/catalog.md) · [Optional integrations and save safety](docs/optional.md) · [Testing guide](docs/testing.md)

## Build and test

Building uses the included Gradle 9.2.1 wrapper and ModDevGradle 2.0.148 with JDK 17, 21, and 25 plus Python 3.9+ (running Gradle itself on JDK 21 is recommended). Shared domain logic in `src/common` targets pure Java 17, and art and sound assets are tracked in the repository.

1. In the neighboring Machinera checkout, build all five targets including Forge reobfuscation from the commit pinned for `Alexme9125/Machinera` in the [build workflow](.github/workflows/build.yml). The setup script verifies SHA-256 checksums. Incremental builds can leave different debug information in the JARs. For a full rebuild, run `./gradlew --no-build-cache --rerun-tasks :forge:1.19.2:reobfJar :forge:1.20.1:reobfJar :neoforge:1.21.1:jar :neoforge:26.1.2:jar :neoforge:26.2:jar` in Machinera.
2. Run the setup and build commands below from the repository root. For supported targets the setup script downloads Cookery and Farmer's Delight compile dependencies into `.deps/` (or reads a local cache via `--farmer-dir <path>`); Wikiera common interfaces resolve from the neighboring `WikiEra` checkout or `-Pwikiera_common_jar`.

```bash
python3 tools/setup_dependencies.py --machinera ../Machinera
./gradlew spotlessApply check
./gradlew build :forge:1.19.2:reobfJar :forge:1.20.1:reobfJar
python3 tools/test_packaged.py 1.20.1 --inspect
```

Release artifacts are written under `src/<loader>/<mc_version>/build/libs/` (use the `reobfJar` outputs for Forge). To regenerate sound effects or procedural textures, run `python3 tools/generate_sounds.py` (requires FFmpeg with `libvorbis`) or `python3 tools/generate_assets.py` (requires Pillow).

Run the commands below for local development or automated tests (see [docs/testing.md](docs/testing.md) for full server and optional-mod verification).

```bash
./gradlew :forge:1.20.1:runClient
./gradlew :forge:1.20.1:runServer
python3 tools/test_machines.py --standalone
python3 tools/test_machines.py
```

## License and notice

- Source code is licensed under `LGPL-3.0-only` (see [LICENSE](LICENSE)).
- Original artwork and audio are licensed under `CC BY-SA 4.0` (see [LICENSE-ASSETS](LICENSE-ASSETS) and [assets/SOURCES.md](assets/SOURCES.md)).
- Attribution and project notices are listed in [NOTICE.md](NOTICE.md).
