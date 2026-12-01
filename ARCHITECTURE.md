# Architecture

Wild Update Backport brings Minecraft 1.19 (The Wild Update) and its 1.19.x drops to 1.12.2. The plan is in
[docs/PLAN.md](docs/PLAN.md); this file only says where things are.

Code: `src/main/java/com/exiledradio/wildupdatebackport/`. Entry points: `WildUpdateBackport` (the `@Mod` class) and
`ModConfig` (`config/wildupdatebackport.cfg`).

## Layout

| Class | Path |
| --- | --- |
| `ModConfig` | `ModConfig.java` (root) |
| `Content` | `common/Content.java` |
| `ClientSetup` | `client/ClientSetup.java` |
| `Owners` | `common/Owners.java` |
| `NetworkHandler` | `network/NetworkHandler.java` |
| `LookAndFeel` | `lookfeel/LookAndFeel.java` |

Other top-level classes:

- `PatchCheck` (root): release-jar check; with `-Dwildupdatebackport.loadPatched=true` loads every class the coremod
  patches. Run by `tools/release/boot-server.sh`.
- `WildUpdateBackport.BIOME_WEIGHTS`: registers this mod's biomes with Backport Core's one `biomes.weights` list and reads
  them (Core 1.6.0 `worldgen.BiomeWeights`, set on Core's Biome Weights page).
- `common/Compat`: soft integrations by reflection; composting through Village & Pillage's composter.
- `common/Guard`: catches errors in our worldgen hooks so other mods' generators carry on.
- `common/ModBuilding`: stairs, slabs and walls shared by every stream.
- `common/VanillaRecipes`: keeps vanilla's "any planks" recipes from taking mangrove planks.

## Features

| Package | What it is | Vanilla version |
| --- | --- | --- |
| `allay` | The allay, its outpost cage | 1.19 |
| `asm` | The coremod | - |
| `boat` | Mangrove boat, boats with chests | 1.19 |
| `changes` | Other 1.19.x changes (door models, jukeboxes, mob and item changes, hurt tilt) | 1.19-1.19.4 |
| `client` | `ClientSetup` | - |
| `common` | Shared registration, ownership, compat | - |
| `deepdark` | Deep dark biome, ancient cities (`city/`), reinforced deepslate, deepslate copies | 1.19 |
| `frog` | Frogs, tadpoles, frogspawn, froglights, bucket of tadpole | 1.19 |
| `goat` | Goats (for goat horns), copied from Caves & Cliffs Backport when it is absent | 1.17 |
| `items` | Recovery compass, echo shard, disc 5 and fragments, Swift Sneak, goat horns | 1.19 |
| `lookfeel` | Panorama, splashes, menu music, options, F3, defaults | - |
| `mangrove` | Mangrove wood set, roots, propagule | 1.19 |
| `mud` | Mud, packed mud, mud bricks and their stairs, slab and wall | 1.19 |
| `music` | Swamp and deep dark biome music | 1.19 |
| `network` | `NetworkHandler` | - |
| `sculk` | Sculk, vein, catalyst, sensor, shrieker, sculk patches (`gen/`) | 1.19 |
| `swamp` | Mangrove swamp biome and its generation | 1.19 |
| `warden` | The warden and Darkness; keyframe animation library in `client/anim` | 1.19 |

Stream notes: [docs/streams/](docs/streams/).

## What comes from Backport Core

From imports of `com.exiledradio.backportcore`:

- `gameevent.*`: game events, vibration listeners, position sources, tags (sculk, warden, allay).
- `waterlog.*`: `Waterloggable`, `Waterlogging`.
- `boat.*`: `Boats`, `BoatWood`, `ItemWoodBoat`, `EntityWoodBoat`, `EntityWoodChestBoat`.
- `structure.*`, `locate.StructureLocate`: jigsaw pools and pieces, templates, scattered structures (ancient cities,
  outpost cage).
- `terrain.WorldHeights`, `worldgen.FlatWorlds`.
- `presentation.*`, `settings.Setting`: the look system (`Look119`, splashes, menu and game music, options, F3).
- `creative.CreativePlacement`, `trade.TradeRegistry`, `mechanics.AgeLockable`.

See [Core's API](https://github.com/ExiledRadio/BackportCore/blob/main/docs/API.md).

## Moving into Core 1.6.0

- Q1 (mob-model and animation library; still testing, branch `claude/q1-model-lib`): `warden/client/anim`
  (`AnimatedPart`, `AnimationChannel`, `AnimationDefinition`, `Keyframe`, `KeyframeAnimations`, `Vec3f`) moves to
  Core's `client.anim`.
- Q2 (coremod helpers, merged into Core's `release-1128`; this repo's `claude/q2-asm-helpers` not merged yet):
  `asm/Asm` is deleted for Core's `asm.AsmUtil`; `PatchCheck` keeps its target list and calls Core's
  `util.PatchCheck.verifyPatchedClasses`.
- Q3 (wood sets, boats, biome weights, composting; merged into Core's `release-1128`; this repo's `claude/q3-helpers`
  not merged yet): `common/BiomeWeights` goes to Core's `worldgen.BiomeWeights`; `common/Compat` (composting, its only
  job) goes to Core's `compat.Composting`. Boats already use Core's `boat.*`.

## Coremod

`asm/WildUpdateCore` (the `IFMLLoadingPlugin`, sorting index 1001). Five transformers in `asm/`:
`ChangesTransformer`, `DeepDarkTransformer`, `RulesTransformer`, `ShadersTransformer` (OptiFine), `SwampTransformer`;
helpers in `asm/Asm`. Every patch: [docs/PATCHES.md](docs/PATCHES.md).

## Self-tests

Tests live in `src/selftest/java/com/exiledradio/wildupdatebackport/selftest/` and are compiled in only for a test run.

```
./gradlew runServer -Pselftest=all            # every test
./gradlew runServer -Pselftest=sculk,warden   # by name
./gradlew runClient -Pclienttest=darkness     # client tests: darkness, eggs, rootscrack
```

Names: `allay`, `boats`, `changes`, `deepdark`, `flat`, `frogs`, `goatcarry`, `goats`, `items`, `lookfeel`, `mangrove`,
`mud`, `music`, `rules`, `scaffold`, `sculk`, `swamp`, `vibrations`, `warden`, `waterlog`. `flat` and `goatcarry` run
by name only, not in `all`. Results: `eclipse/selftest-report.txt` and `SELFTEST DONE pass=N fail=M` in the log.
Options: `-PselftestNear=x,z` (where the deep dark test looks for a city), `-PnoFluidlogged`, `-PqueryConfirm`
(for `goatcarry`).

A test run leaves its classes in the jar: run `./gradlew build` after the last test run.

- `tools/flat/selftest.sh [preset]`: the `flat` test in a fresh superflat world, then restores `server.properties`.
- `tools/darkness/check.sh <OptiFine jar>`: checks the OptiFine patches against that jar.
- `tools/release/boot-server.sh`: boots release jars on a dedicated server and runs `PatchCheck`.

## tools/

| Path | What it does |
| --- | --- |
| `allay/`, `boats/`, `changes/`, `frogs/`, `items/`, `mangrove/`, `mud/`, `sculk/`, `vibrations/`, `warden/` | `generate.py`: each stream's assets from 1.19.2 |
| `goats/generate.py` | Goat assets copied from Caves & Cliffs Backport |
| `lookfeel/generate.py` | Look-and-feel assets from 1.18.2-1.19.4 releases |
| `deepdark/generate.py`, `deepdark/deepslate.py` | Reinforced deepslate, ancient city templates and loot; deepslate copies |
| `deepdark/oracle.sh`, `deepdark/oracle/` | Runs a 1.19.2 ancient city oracle, writes `deepdark/oracle119.txt` for the self-test |
| `deepdark/census.py`, `deepdark/anvil.py` | Compares an ancient city's surroundings across worlds (region readers in `anvil.py`) |
| `deepdark/strays.py`, `deepdark/vanilla26/` | Counts the self-test's city census in a vanilla world; `run.sh` generates one on 26.3 |
| `darkness/` | `check.sh` + `OptiFineCheck.java`: OptiFine patch check |
| `flat/selftest.sh` | Superflat self-test |
| `release/boot-server.sh` | Release-jar boot and patch check |
| `lang/` | `build_langs.py` (the family's 18 languages), `vanilla_keys.py` (vanilla key map) |
| `assets.py` | Shared helpers for the generators: 1.19.2 jar and 1.19 asset index |
| `check_assets.py` | Checks every block state and item has a model, texture and name, from a self-test's dumps |

## docs/

Plain Markdown: hand-written plans, API notes, patch notes and checklists, read on GitHub and in the editor and diffed
with the code, nothing generated.

- [PLAN.md](docs/PLAN.md): scope, ownership, streams, decisions.
- [PATCHES.md](docs/PATCHES.md): every bytecode patch.
- [CORE_REQUESTS.md](docs/CORE_REQUESTS.md): what this mod needs from Core.
- [CREATIVE_TABS.md](docs/CREATIVE_TABS.md): where items go in the vanilla tabs.
- [streams/](docs/streams/): one note per stream, with the values it used.
- [curseforge/](docs/curseforge/): `CHANGELOG.md`, `DESCRIPTION.md`, `SCREENSHOTS.md`.
