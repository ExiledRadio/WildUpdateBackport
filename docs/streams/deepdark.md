# Stream DD: the deep dark, ancient cities and reinforced deepslate

Package `deepdark`, config `deepDark` (`enabled`), no entities or packets used (ids 20-24 and 60-64 stay free), dev
server port 25872. Branch `wu-deepdark`, cut from `playtest` (sculk, warden and items in).

## Changelog

- **Reinforced deepslate**: 1.19's block, the ancient city portal's frame. Strength 55, blast resistance 1200, drops
  nothing, cannot be pushed, withers and the dragon cannot break it. It has an item (creative only, as in 1.19).
- **The deep dark**: sculk veins and sculk patches on its cave floors, with catalysts. Nothing spawns there naturally.
  - In Caves & Cliffs' 1.18 terrain worlds it is 1.19's own biome, at 1.19's heights. A `deep_dark` biome is
    registered, so that terrain reports and spawns from it.
  - In other worlds it sits under high ground, y 1 to 40.
- **Ancient cities**: built from 1.19.2's own templates and pools, laid out piece for piece as 1.19.2 lays them out, on
  1.19's grid. Every city has its shriekers that can summon wardens, sculk, soul lanterns and 1.19's loot. Chests hold
  echo shards, disc fragments, Swift Sneak books, enchanted golden apples and the rest; the ice box has its own table.
  `/locate structure minecraft:ancient_city` finds them.
  - In Caves & Cliffs' 1.18 terrain worlds, cities stand where 1.19.2 puts them for the seed: the same chunks as
    Chunkbase's 1.19 map, with the floor at y -51.
  - In other worlds the floor is at y 8.
- **Deepslate**: the cities are built of Caves & Cliffs' deepslate. Without Caves & Cliffs, this mod registers its own
  copies: deepslate, cobbled, polished, bricks, tiles, chiseled, cracked bricks and tiles, and stairs, slabs and walls
  of the four sets. They match Caves & Cliffs' states, strength, sounds and recipes.
- The temporary stronghold and dungeon fallback for echo shards, disc fragments and Swift Sneak (*Decided* 3) is gone:
  they come from ancient cities now.

## How it works

### Reinforced deepslate (`BlockReinforcedDeepslate`)

Values are from 1.19.2's `Blocks.REINFORCED_DEEPSLATE`:

- strength 55, `setResistance(2000)` (1.12.2 reads that as 1200, as obsidian's);
- `PushReaction.BLOCK`, no loot table;
- in `#wither_immune` and `#dragon_immune` (`canEntityDestroy`);
- deepslate's sound type (`DeepslateCopies.deepslateSound()`, registered even when Caves & Cliffs is installed).

### Where the deep dark is (`DeepDark`)

- **1.18 terrain** (Backport Core 1.2.0's `ModernGeneration`, read by reflection, so the mod still compiles and runs
  against Core 1.1.0):
  - `DeepDark.at` uses the 3D biome Caves & Cliffs reports for the block.
  - The ancient city check (`noiseAt`) uses 1.19's `Structure.isValidBiome`: the *noise* biome of the stub's quart,
    not the zoomed biome a block reports, which can be a neighbor's. Caves & Cliffs keeps that biome in its terrain
    core's `BiomeSource`, reached through `ModernGenerator.biomes3d.source.biome(qx, qy, qz)` by reflection until
    Core offers it (`CORE_REQUESTS.md` DD-1).
  - With reflection, all 256 of seed 12345's grid candidates agree with vanilla, the 11 cities among them included.
    Without it the zoomed biome is used, with a warning.
- **Any other overworld**: 1.19 puts the deep dark at the bottom where erosion is low, under mountains and high ground.
  1.12.2 has no erosion, so the column's 1.12 biome stands in for it:
  - in: base height 0.45 or more, or Forge's `HILLS` or `MOUNTAIN`;
  - out: oceans, rivers and beaches;
  - heights: 1.19's -58 to -19, moved up 59 to y 1-40.
  - weight: Backport Core's `wildupdatebackport:deep_dark` line (Core 1.6.0's Biome Weights page) scales it with
    `BiomeWeights.hit` over 128-block cells (`DeepDark.column`): 1 is the rule above, 0 none, below 1 only some
    cells' high ground, above 1 all high ground and some cells' other land (never oceans, rivers or beaches). 1.18
    terrain places it by the climate, where the weight does nothing.
- `DeepDark.shift(world)` is 0 where the world starts below 0, else 59. The minimum comes from `DeepDark.minY`, which
  asks `WorldHeights.minY` inside `WorldHeights.enterFullHeight()` and keeps the answer per world. Farmer's Future
  Delight answers 0 inside the legacy scope it populates in and -64 outside it. Asking from the populate step put its
  cities 59 blocks too high (floor at y 8), while `/locate` used -64. The city's start height, layout, biome check,
  beard, chunk box and the features' heights all use `DeepDark.minY` and `DeepDark.maxYExclusive`.

### Deep dark features (`DeepDarkFeatures`, an `IWorldGenerator`)

1.19.2's `CavePlacements` place two features, a half chunk in as 1.12.2 populates:

- **`sculk_vein`**: 204-250 tries, x and z in the chunk, y uniform from the bottom to 256 (1.19 heights, shifted), kept
  in the deep dark. It is `MultifaceGrowthFeature` ported:
  - search range 20, on floors, walls and ceilings;
  - only on stone, andesite, diorite, granite, deepslate, tuff, calcite and dripstone;
  - one spread from the new face toward a random direction (`VeinSpreader.spreadFromFaceTowardRandomDirection`,
    added to stream S's spreader).
- **`sculk_patch_deep_dark`**: 256 tries, kept in the deep dark, each placed where it lands (1.19.2's placement has no
  environment scan; the patch starts only in air or water beside a full block). It is stream S's
  `SculkPatch.DEEP_DARK`. The first version scanned down to a floor, which placed about four times vanilla's patches:
  in the same city, 384 catalysts, 1,494 sensors and 190 shriekers against vanilla's 89, 392 and 53.

Two things keep it close to 1.19's generation in 1.12.2:

- **No neighbor updates** (`QuietGen`): Forge's block snapshot capture is on while features and cities are placed, and
  the snapshots are dropped afterwards rather than restored. 1.19's `WorldGenRegion` never updates neighbors either.
  Without this, sculk discharging next to ladders whose wall `block_rot` removed popped 55 ladders into items per city.
- **No cascading generation, no sculk lost** (`DeepDarkPending`): 1.19 decorates inside a 3 x 3 chunk region; 1.12.2
  only guarantees the 2 x 2 below the populate offset, and a vein's search (20 blocks) or a patch's charges reach
  further. So a populated chunk's deep dark decoration (the city's sculk patches in its area, then the two features)
  waits until the 4 x 4 chunks it can touch are loaded, and then runs whole, from a random of the chunk's own: on its
  own populate if they are, else on a later populate nearby, else on a server tick (every 20) once they are. The
  waiting list is saved with the world. The check was "generated" until 2026-11-17. A pregenerator unloads chunks as
  it goes, so the decoration reloaded saved, unpopulated chunks, and each load populated the neighbors it completed:
  205 cascading warnings around a Farmer's Future Delight city. The first
  version skipped the tries that reached too far instead, which lost half the sculk (16,184 blocks in the test city,
  against 35,882 now).

Spawns (`DeepDarkFeatures.Spawns`):

- In other worlds, natural spawns are denied in the deep dark (`CheckSpawn`); spawners and summoned wardens are not
  natural spawns.
- In 1.18 terrain the registered `BiomeDeepDark` has empty lists, which Caves & Cliffs' spawner reads.

### Ancient cities (`city/`)

**Placement** (`AncientCityStructure`, a Backport Core `ScatteredStructure`):

- `ScatteredPlacement(24, 8, 20083232)`, linear: 1.19.2's `StructureSets.ANCIENT_CITIES`.
- Start height: 1.19's `absolute(-27)`, shifted, so y 32 in a 0-255 world.
- Valid when the deep dark is at the generation stub (`noiseAt` above).
- Caves & Cliffs' `StartRule` does not answer for ancient cities, so this grid is used in 1.18 terrain too.

**Layout** (`CityLayout`): 1.19.2's `JigsawPlacement.addPieces` and `Placer`, over Core's pools, elements and templates.

- The start: a rotation, then a template from `ancient_city/city_center`. Its jigsaws are shuffled and the first named
  `minecraft:city_anchor` is put on the chunk corner. The piece then moves down by its ground level delta.
- The stub is the start box's middle at the anchor's height.
- Children: breadth first to depth 7, inside a cube 116 out from the stub.
- Every shuffle is 1.19's `Util.shuffle` (n - 1 draws, the same as `Collections.shuffle`). Core 1.1.0's `Jigsaw` is
  1.16.5's: its pool shuffle is fastutil's n draws, and it has neither a start jigsaw nor a distance.
- The random is `StructureRandoms.start` (`setLargeFeatureSeed`).

**Pieces** (`CityPiece`, a Core `JigsawPiece`) place their own templates so the processor lists run as 1.19's do. Core
1.1.0 reads `block_rot` without `rottable_blocks` and has no `protected_blocks` (`CORE_REQUESTS.md` DD-2).

`CityProcessors` holds the three lists:

- **start**: rule, protected;
- **generic**: rot 0.95 of `#ancient_city_replaceable`, rule, protected;
- **walls**: as generic, plus 30% of deepslate tile slabs gone.

The rule: 30% of deepslate bricks become cracked, 30% of deepslate tiles become cracked, 5% of soul lanterns are
removed. "Protected" means `#features_cannot_replace` blocks already in the world are kept. The `ancient_city/sculk`
pool's feature element is stream S's `SculkPatch.ANCIENT_CITY` (shriekers that can summon).

**Terrain**: 1.19 uses `beard_box`. Its Beardifier adds, for each rigid piece, air through the box above its ground and
ground under it, falling off past the sides, top and bottom, plus a lighter beard at every jigsaw junction. This goes
into the terrain's density, so the cavern runs into the caves around it.

- **1.18 terrain** (Caves & Cliffs from `cc-beardbox`): the city registers with Backport Core's `TerrainAdaptation`
  as `BEARD_BOX`. `AncientCityStructure.startsNear` lays out the starts that reach a chunk before it is filled, and
  `CityPiece` gives each piece's projection, ground level delta and junctions (recorded by `CityLayout` as 1.19.2's
  `Placer` does). Caves & Cliffs adds 1.19.2's `beard_box` to its noise, exactly: `tools/terrain/beardbox119.sh` in
  its repository compares it with vanilla's Beardifier over 3.3 million blocks, 0 differences.
- **1.12.2 terrain**, or a Caves & Cliffs without `beard_box` (`DeepDark.terrainCarvesCities`): `CityBeard` computes
  the same 1.19.2 beard and adds it to a density read off the blocks, `squeeze(1)` (0.458, the final density of
  solid rock deep down in 1.18 and later) for rock and minus that for open space. It carves into each chunk's primer
  as the chunk is generated (Forge's `ReplaceBiomeBlocks`, before 1.12's carvers), so it is there before any chunk
  around is decorated. A generator that does not fire that event gets it at populate instead.

The first version cleared each piece's whole box and filled two blocks under it as the chunk was populated. That
looked pasted in: sheer walls up to the top of every box, and none of the caves above the city opened into it. The
carve came after neighboring chunks were decorated, so it also left sculk veins floating where it took away the
rock they had grown on.

**Height**: 1.12.2's `MapGenStructure` clips each chunk to y 1-255. The city's start widens the clip to the world's
whole height, otherwise a 1.18 terrain city at y -51 placed nothing.

**Assets** (`tools/deepdark/generate.py`):

- the 58 templates, copied unchanged from the 1.19.2 jar, and the empty stand-in below;
- the seven pools, written from 1.19.2's `AncientCityStructurePools`, which builds them in code;
- named-only processor lists;
- empty loot table files.

`ancient_city/walls/no_corners` names `intact_horizontal_wall_stairs_5`, which 1.19.2 does not ship. It stays in the
pool so the shuffle draws as 1.19.2's does. 1.19.2's `StructureTemplateManager.getOrCreate` quietly hands it an empty
template, so `generate.py` writes the same empty template (no blocks, size 0 0 0). It has no jigsaws and never joins,
and Core no longer logs it as missing.

**Blocks** come through Core's `ModernPalette`:

- this mod is a source: `reinforced_deepslate`, `sculk_sensor`, and the deepslate copies under 1.19's names;
- Caves & Cliffs' deepslate set and candles, and Village & Pillage's lantern, lectern and campfire, by the ownership
  table;
- stand-ins only when nobody provides a block: `soul_lantern` becomes a lantern, `polished_basalt` becomes smooth
  basalt, `blue_ice` becomes packed ice;
- anything else nobody provides is left out (Core logs it once).

### Loot (`AncientCityLoot`)

1.19.2's `chests/ancient_city` (5-10 rolls, total weight 88) and `chests/ancient_city_ice_box` (4-10 rolls), entry for
entry, built at load:

- Swift Sneak is held as the enchantment object, so the book's id is the world's.
- 1.12.2 differences: the enchanted golden apple is metadata 1; the potion is `minecraft:strong_regeneration` by NBT;
  the suspicious stew's effect is written in 1.14's `Effects` layout, which Village & Pillage reads.
- Other backports' items: Caves & Cliffs' Otherside disc, candles, amethyst shards and glow berries; Nether Update's
  soul torches; Village & Pillage's suspicious stew. Any that are absent become empty entries of the same weight, so
  every other entry keeps 1.19's chance.

### Deepslate copies (`DeepslateCopies`, `tools/deepdark/deepslate.py`)

Registered only when `deepDark.enabled` is on and Caves & Cliffs is absent. Everything matches Caves & Cliffs'
`DeepslateContent`:

- names, metadata (pillar axis 0/4/8, slabs bottom 0 and top 8), strength (3; 3.5), sounds;
- the crafting and smelting recipes, and ore dictionary entries (`cobblestone`, `stone`);
- walls with `up` and none/low/tall sides.

## Tested

The oracle is `tools/deepdark/oracle.sh`: vanilla 1.19.2's own code (Mojang-named client jar, JDK 17). It runs
`Structures.ANCIENT_CITY.findGenerationPoint` and the overworld noise biome for seeds 42, 12345, -7346534567 and
8675309, over 8 x 8 regions each, and writes `tools/deepdark/oracle119.txt`: 1,024 grid candidates, 23 of them cities
in the deep dark, and the full piece lists of 12 cities.

`-Pselftest=deepdark` passed 42 of 42 in a fresh Default world (seed 1013):

- **Oracle checks**:
  - all 1,024 grid chunks are vanilla's;
  - all 1,024 generation stubs are vanilla's;
  - all 12 cities lay out piece for piece as 1.19.2's: same order, element, rotation and box (76 to 106 pieces each).
- **Blocks**: reinforced deepslate's numbers, no drops, cannot be pushed, has an item. The deep dark biome is
  registered with no spawns. The deepslate copies exist exactly without Caves & Cliffs, all 24 resolve, and their
  strengths and drops match.
- **Loot**: over 4,000 chests, echo shards, disc fragments, Swift Sneak books and enchanted golden apples per chest match
  1.19's rates; never more than 10 rolls; the ice box has snowballs.
- **A built city**: `/locate structure minecraft:ancient_city` finds one at 848, 912, starting in the located chunk with
  its stub in the deep dark. Its 97 pieces sit at y 7-37. After every chunk of it is generated:
  - 56 reinforced deepslate;
  - 29 of 29 chests with the city's loot table;
  - 5,012 deepslate tiles;
  - 16,184 sculk, and 36 shriekers, all able to summon;
  - 9,931 sculk veins around it;
  - at most a quarter as many dropped items as pieces (see below);
  - natural spawns denied at the stub, and no deep dark at y 100.
  - No cascading-generation warnings.

The same test in a **`cavesandcliffs` world, seed 12345** passed 42 of 42. Setup: Caves & Cliffs' `cc118-all`
release jar in `eclipse/mods`, `-Pcore_version=cc118all` with Core `cc118-all`'s dev jar, `level-type=cavesandcliffs`.

- Every one of the seed's 256 oracle candidates starts a city exactly when 1.19.2 does (11 cities). These are the
  positions Chunkbase shows for 1.19.
- The city found at -288, -288: 90 pieces at y -52 to -22, 56 reinforced deepslate, 18 of 19 chests with city loot
  (one of 1.19.2's template chests has no table, in vanilla too), 5,206 tiles.
- Spawns come from our biome (empty).
- No cascading-generation warnings.

**Full suite** (`-Pselftest=all`, Default world): 1,619 pass, 0 fail. One earlier full run had 9 allay failures (item
throw timing, duplication). Allay alone passed 98 of 98, and the next full run passed everything, so that run was
flaky; nothing in this stream touches allays.

`python tools/check_assets.py`: 62 blocks, 1,195 states, 68 item models, 704 sound files, 0 errors.
`tools/lang/vanilla_keys.py`: the four deepslate double slabs are mapped to their slabs' vanilla names.

### The terrain and sculk fix (2026-11-13)

A player reported that a city in a `cavesandcliffs` world looked pasted into the world: a flat, box-like cavern, sculk
mostly on the city, and floating sculk veins. There were three causes:

- the box stand-in for `beard_box`;
- the cascade guard skipping half the sculk;
- the patch's environment scan, which 1.19.2 does not have and which, once nothing was skipped, placed four times
  vanilla's patches.

All three are fixed as described above, on branch `wu-deepdark-terrain`, with Caves & Cliffs' `cc-beardbox`.

**Census** (`tools/deepdark/census.py`, `tools/deepdark/anvil.py`). These scripts read region files of either format.
The area is the player's city on seed 852203380978249405 (start -564, -27, -1504): 191 x 191 blocks, y -64 to 0.

| | vanilla 1.19.2 | before (the player's world) | after |
|---|---|---|---|
| open space | 26.8% | 17.7% | 26.7% |
| sculk family | 41,924 | 20,493 | 42,790 |
| floors under open space with sculk | 30.0% | 16.1% | 28.4% |
| sculk / veins | 33,324 / 14,005 | 13,711 / 8,703 | 32,315 / 15,127 |
| catalysts / sensors / shriekers | 89 / 392 / 53 | 67 / 215 / 17 | 79 / 379 / 63 |

Vanilla's world came from 1.19.2's own server (the Mojang-named client jar), with the area force-loaded. The census
picture (the floor from above and two slices through the start) shows the after-fix cavern opening into the caves
above it, as vanilla's does. The before picture shows flat-topped boxes.

**Tests**:

- `tools/deepdark/oracle.sh` now also dumps vanilla's Beardifier around the cities it lays out, using their pieces,
  ground level deltas and junctions. It adds the player's seed: 5 seeds, 1,280 candidates, 15 layouts, 4,800 beard
  values. The self-test computes `CityBeard.density` over our layouts at the same blocks: every value is equal, bit for
  bit.
- `-Pselftest=deepdark`, Default world, seed 1013: 48 of 48.
  - City at 848, 912: 35,882 sculk and 18,745 veins, with sculk on 43% of the floors.
  - No chunk of the city left waiting.
  - No rock where the beard carves.
  - Fewer than 1 vein in 200 floating.
  - No cascading-generation warnings.
- The same in a `cavesandcliffs` world on the player's seed, at the player's city (`-PselftestNear=-564,-1504`):
  - Caves & Cliffs `cc-beardbox` in `eclipse/mods`, `-Pcore_version=playtest` with Core playtest's dev jar.
  - All 256 of the seed's candidates start a city exactly where 1.19.2 does.
  - The beard carves the cavern: of the 28,863 blocks it carves past the pieces, 460 are rock (1.6%: aquifer
    barriers, tuff and gravel blobs) and some dripstone grew into it. At the same blocks, vanilla 1.19.2's world has
    327 rock (1.1%). The self-test writes the blocks to `eclipse/beard-carved.txt`, so they can be looked up in
    another world.
  - No cascading-generation warnings.

## Not tested

- Anything visual: the models and textures of reinforced deepslate and the deepslate copies, and how a city looks.
- A city's portal, wardens summoned in a city (the shrieker and warden are streams S and W, tested there), and
  hand-opening chests.
- Extended-height mods without `ModernGeneration` other than Farmer's Future Delight (tested below).

## Not done

- **Ancestry** (`music.overworld.deep_dark`) and the deep dark's mood: biome music needs a biome music player shared by the
  family, which stream Sw asks of Core on its branch; DD-4 adds the deep dark's track to that request.
- **F3 shows `deep_dark`** only in 1.18 terrain. The 1.12.2 stand-in region has no biome of its own on the client.
- **Sculk features at 1.19's place in the feature order**: in 1.18 terrain they run after Caves & Cliffs' own
  decoration, with a random of the chunk's own, not 1.19's per-feature seed (DD-3). So block-for-block sculk differs
  from vanilla's; its amounts match (see the census), and positions, layouts and the beard are exact.
- **Dropped items**: 1.12.2's own populate (a water spring's first tick) still updates blocks next to the city. A
  ladder whose wall `block_rot` removed then drops, about ten per city. Vanilla 1.19 leaves them floating.

### Farmer's Future Delight (2026-11-17)

FFD 1.4.6, `level-type=ffd_cac` (1.18 terrain, y -64 to 319), seed -3892104814965596348, Forge 2860. The city at 576,
-304, area pregenerated with Chunk Pregenerator (radius 12).

Before:
- The city was whole but 59 blocks too high (floor y 8, blocks y 8-37), because the populate step saw FFD's legacy
  minimum of 0.
- `walls/intact_horizontal_wall_stairs_5` was logged as missing.
- 10 cascading-generation warnings from this mod.

After (release jar):
- The city's blocks span y -51 to -22, with its floor at -51, as in 1.19.2. 56 reinforced deepslate, 30 chests.
- `/locate` finds it at 576, -304, before and after the area is generated.
- No missing structures.
- No cascading-generation warnings from this mod (FFD logs 5 of its own).
- After the pregenerator, 26 populate chunks in the city were still waiting for their neighbors to be loaded together.
  With the world spawn on the city and the server restarted, the spawn chunks loaded and the tick ran them: 0 left.
- Self-tests: `-Pselftest=all`, Default world, 2,579 pass, 0 fail. The city at 848, 912 is unchanged (97 pieces,
  y 7-37, tiles 4,803, sculk 37,220, shriekers 44 of 44). `-Pselftest=deepdark` in a `cavesandcliffs` world, seed 12345,
  with Caves & Cliffs 1.1.0: 51 of 51, the city at -288, -288 (90 pieces, y -52 to -22). That run needed the self-test's
  `ClientMirror` to use the world's heights instead of 0-255.

### Lava, water and floating lichen in cities (2026-11-23)

Reported in an RTG world: cities full of lava and water source blocks, glow lichen hanging in the air around them.
Not RTG-specific: Default worlds had the same, and 1.18 terrain (Caves & Cliffs' `cavesandcliffs`) did not.

Causes, in 1.12 terrain (vanilla's and RTG's):
- **Lava (about 85%)**: 1.12.2's carvers (`MapGenCaves`, `MapGenRavine`) fill with lava up to y 10. That is 1.19's -49
  moved up by the 59 shift, so every cave and ravine near a city's floor (y 8) was a lava lake. 1.19's carvers fill
  with lava only at and below -56 (here 3). Nearly all the sources were at y 8-10.
- **Water and the rest of the lava**: 1.12.2's springs (`WorldGenLiquids`, and RTG's falls, which use it) and lakes
  (`WorldGenLakes`). 26.3's deep dark has neither. Springs on the cavern walls ran into the city, and a populate after
  the city's area was built could still pour into it. A run with every lake and spring turned off removed all the
  flowing liquid and all non-carver sources, except the sauna's own pool (1.19.2's template water).
- **Floating lichen**: Caves & Cliffs' glow lichen at the last column of one populate area (x or z = 7 mod 16), on rock
  at the first column of the next. That area's city pieces then removed the rock. Every floating lichen was on that
  line. It is the same edge problem the sculk veins had (`updateVeinsAtEdges`). Lichen placement itself checks for an
  attached face, as 26.3's does.

Fixes:
- `CityLiquids.Carvers` wraps the cave and ravine generators (`InitMapGenEvent`, lowest priority). After each one,
  lava from y 4 to 10 within 16 blocks of a city piece becomes air, in the primer: 1.19's lava level around the city.
- Patches P19 and P20 (`docs/PATCHES.md`): no spring and no lake whose liquid could reach a city's space (pieces plus
  12 blocks of beard, plus 8 for the run).
- `CityBeard.carve` (the populate-time carve) clears liquid as well as rock where the beard carves: anything another
  mod left in the cavern before the city is built.
- `updateVeinsAtEdges` also gives the area's glow lichen a neighbor update, so faces whose rock went are dropped.
- 1.18 terrain is untouched: its carvers, aquifers and features are 1.18's.

Census (`CityStrays`, in `-Pselftest=deepdark`): the city's box grown by 12, liquid in a piece's box or where the
beard carves, the sauna's pool left out, and glow lichen with no face on a solid face. The test now requires 0 liquid
in 1.12 terrain and at most 1% floating lichen.

| world (seed, mods) | city | before: sources / flowing / floating lichen | after |
|---|---|---|---|
| Default 1013, C&C 1.1.3 | 848, 912 | 2,120 (1,938 lava) / 153 / 166 of 265 | 0 / 0 / 0 of 87 |
| RTG 1013, C&C 1.1.3 | 848, 912 | 1,569 (1,240 lava) / 80 / 180 of 272 | 0 / 0 / 0 of 108 |
| RTG 777, C&C 1.1.3 | 128, 192 | (not run) | 0 / 0 / 0 of 41 |
| Default 1013, WU alone | 848, 912 | (not run) | 0 / 0 / no lichen without C&C |
| `cavesandcliffs` 12345, C&C 1.1.3 | -288, -288 | 165 / 0 / 0 of 0 | unchanged |

Vanilla 26.3's own server (`tools/deepdark/vanilla26/run.sh`), seed 12345, the same city (`tools/deepdark/strays.py` on its save, with the piece list the
self-test writes to `eclipse/city-pieces-city.txt`): 164 lava sources (105 in the beard, 59 in pieces), 20 flowing
lava, 117 flowing water, 2 glow lichen, none floating. Ours in a `cavesandcliffs` world has the same 105 and 59 lava
sources: they are 1.18 aquifer lava that 26.3 has too. Our 1.12-terrain cities now have none.
