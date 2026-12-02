# Wild Update Backport: screenshots

The R1 reshoot (`Releases/screenshot-scenes/REVAMP_PLAN.md`). Every shot and GIF is taken in the Prism instance
**Backport Showcase** with the family Complementary shader preset from `SCENES.md`, in world `Wild Update Showcase`
(seed 2832, Caves & Cliffs world type, y -64 to 319, 1.19 biomes; it matches Chunkbase's 1.19 map for the seed). Only
the settings screen is taken without shaders. Shader-less drafts are for framing only and are never uploaded.

The scenes are hand-built in new places: two new ancient cities, a fresh deep dark cave, two mangrove swamps, a swamp
pond, a meadow, a snowy peak and a river. They were built on the showcase build server
(`G:/VBPTest/showcase119`, world `WildUpdateShowcase`, scene scripts `tools/scenes/r1_*.py`); copy those regions into
the Showcase world while the game is closed before shooting. Mobs are posed (no AI, silent, invulnerable) unless a GIF
needs them live. Dark scenes are lit by hidden `cavesandcliffsbackport:light` blocks.

How to take each one:

* **Spectator mode** (`/gamemode 3`), then paste the teleport: it is the exact camera position and facing. The
  compass and goat horn shots are the exception: creative mode, so the hand shows.
* **FOV 70**, F1 for no HUD, chat closed, toasts gone.
* Set the time given. With shaders it matters underground too (light comes in through cave openings).
* Mean brightness must be at least 60 out of 255 (`tools/lumcheck.py`); check every final.
* Save each with the name below. Stills become JPEG under 2 MB.
* GIFs use the family 2 MB format (`Releases/screenshot-scenes/gifs-2mb/README.md`): 840x473, up to 50 fps, about
  4 s, under 1.9 MB, a full first frame then transparent deltas on one global palette. They are recorded in real time
  with GifProbe at 1280x720 using the GIF copy of the preset (`ComplementaryReimagined_r5.7.1_GIF.zip`) and cut with
  `tools/gif50/cut.py`. The recorder for these four is `G:/VBPTest/showcase119/tools/rec50.py`.

## Finals (2026-12-02)

Shot with shaders (Complementary Reimagined r5.7.1, the family preset) on the showcase rig: a copy of Backport
Showcase's mod set (Backport Core 1.6.0, Wild Update 1.3.0 and the other release jars, OptiFine HD U G5) joined to the
build server. Stills are 1920x1080 JPEG in `Releases/screenshot-scenes/wu-review/finals/`, brightness in
`wu-review/lumcheck_finals.txt`. GIFs are in `Releases/screenshot-scenes/gifs-2mb/wild-update/`.

Shaders darken the underground and shaded scenes well below the shader-less drafts, so the times below changed and
extra hidden light blocks went in. Four finals are still under 60 even so: featured 39, deep dark 47, ancient city 54,
mangrove swamp 49 (each the best of several times, light layouts and pitches); the warden GIF is dark the same way.

| File | Size | Brightness |
| --- | --- | --- |
| `wu-featured.jpg` | 0.79 MB | 39 |
| `wu-deep-dark.jpg` | 0.78 MB | 47 |
| `wu-ancient-city.jpg` | 0.62 MB | 54 |
| `wu-mangrove-swamp.jpg` | 0.82 MB | 49 |
| `wu-blocks.jpg` | 0.90 MB | 117 |
| `wu-frogs.jpg` | 0.60 MB | 75 |
| `wu-allay.jpg` | 0.66 MB | 130 |
| `wu-recovery-compass.jpg` | 0.65 MB | 74 |
| `wu-goat-horn.jpg` | 0.44 MB | 171 |
| `wu-disc-5.jpg` | 0.59 MB | 67 |
| `wu-boats.jpg` | 0.87 MB | 138 |
| `wu-catalyst-bloom.gif` | 1.42 MB | 840x473, 50 fps, 4 s |
| `wu-warden.gif` | 1.90 MB | 840x473, 50 fps, 6 s (the whole emergence) |
| `wu-frog-eats.gif` | 1.00 MB | 840x473, 50 fps, 4 s |
| `wu-allay-delivers.gif` | 1.56 MB | 840x473, 33 fps, 4 s |

`wu-settings` was not reshot: it is a GUI capture (no shaders), and the live one stays unless Core's settings screen
changed.

## What each replaces on the live page

| New | Replaces (live description image) |
| --- | --- |
| `wu-featured.jpg` | the gallery's current featured image |
| `wu-deep-dark.jpg` | `wu-deep-dark-jpg.jpg` (attachments/2215/386), sculk sensors and shriekers |
| `wu-catalyst-bloom.gif` | nothing: new, under #1 |
| `wu-warden.gif` | `wu-warden-jpg.jpg` (2215/400), the warden still |
| `wu-ancient-city.jpg` | `wu-ancient-city-jpg.jpg` (2215/382) |
| `wu-mangrove-swamp.jpg` | `wu-mangrove-swamp-jpg.jpg` (2215/398) |
| `wu-blocks.jpg` | `wu-blocks-jpg.jpg` (2215/385), the mud brick hut |
| `wu-frogs.jpg` | `wu-frogs-jpg.jpg` (2215/396) |
| `wu-frog-eats.gif` | nothing: new, under #6 |
| `wu-allay.jpg` | `wu-allay-jpg.jpg` (2215/383) |
| `wu-allay-delivers.gif` | nothing: new, under #7 |
| `wu-recovery-compass.jpg`, `wu-goat-horn.jpg`, `wu-disc-5.jpg`, `wu-boats.jpg` | `wu-items-jpg.jpg` (2215/397), the boats, goat horn and compass shot, split into four |
| (kept) | `wu-settings-jpg.jpg` (2215/399) |

## Featured image

The first picture on the project page. Upload it to the gallery and mark it as featured. It is not used in the
description.

| File | Teleport | Time | In frame |
| --- | --- | --- | --- |
| `wu-featured` | `/tp @p -1426.5 -42.5 -960 90 -2` | `/time set 12000` | Ancient city A's plaza: the warden half out of the floor between a sculk shrieker and a bloomed catalyst, soul lanterns on posts either side, candles, the reinforced deepslate frame behind. Spawn it with `/sch warden -1431.5 -42 -960.5 -90` under `/tick freeze`, then `/tick step 50` (head and claws out) |

## Description images

| # | File | Section | Teleport | Time | In frame |
| --- | --- | --- | --- | --- | --- |
| 1 | `wu-deep-dark` | The deep dark, after the sculk paragraph | `/tp @p -361.3 -52.6 -405.4 -90 12` | `/time set 12000` | A sculk catalyst beside a lava pool, a zombie dying next to it, fresh sculk spreading from the catalyst. Under `/tick freeze`: `/kill @e[tag=victim]`, then `/tick step 12` |
| 1g | `wu-catalyst-bloom.gif` | Under #1 | as #1 | any | GIF: the zombie dies, sculk spreads over the floor, the catalyst blooms |
| 2 | `wu-warden.gif` | The deep dark, after the warden paragraph | as the featured image | any | GIF: the warden digs up out of the floor between the shrieker and the catalyst and stands up |
| 3 | `wu-ancient-city` | The deep dark, after the ancient city paragraph | `/tp @p -1791.5 -36.7 898.6 180 15` | `/time set 12000` (low sun shafts through the cave mouths) | From a balcony over ancient city B: lit candles, soul lanterns on wall posts, soul fire braziers down a paved street, the city frame beyond |
| 4 | `wu-mangrove-swamp` | Mangrove swamps, under the paragraph | `/tp @p 1306.5 62.7 -301.5 -90 -6` | `/time set 9000` | Afternoon, low under the mangrove root arches of a swamp channel, propagules hanging in front |
| 5 | `wu-blocks` | Mangrove swamps, at the end | `/tp @p 2254.0 65.6 248.0 -128 4` | `/time set 10500` | A stilt house over swamp water: mud brick walls on mangrove log corners, packed mud floor, mangrove stilts, deck, door, trapdoor shutters, a mangrove stair roof, a lantern, a barrel and a potted propagule |
| 6 | `wu-frogs` | Mobs, after the frog paragraph | `/tp @p 1155 63.2 935.5 90 10` | `/time set 12300` | A swamp pond at sunset: the three frogs on lily pads, each before a mangrove post topped with its froglight, a small magma cube, frogspawn and tadpoles |
| 6g | `wu-frog-eats.gif` | Under #6 | as #6 | `/time set 12000` | GIF: the warm frog on a mud bank catches a small magma cube with its tongue; a pearlescent froglight drops |
| 7 | `wu-allay` | Mobs, after the allay paragraph | `/tp @p -179.4 112.8 177.5 -90 1` | `/time set 2000` | A meadow at 3-4 blocks: an allay holding a dandelion over a note block with the dandelions it brought, a second allay with an amethyst shard at a jukebox playing disc 5 |
| 7g | `wu-allay-delivers.gif` | Under #7 | as #7 | `/time set 2000` | GIF: an allay picks up a dandelion and throws it onto the note block |
| 8a | `wu-recovery-compass` | Items, under the list | `/tp @p -1469.5 120 -1059.4 180 18` | `/time set 12100` | Golden hour under dark oaks: the recovery compass in hand, the gear dropped at the death spot on the leaf litter. Die at `-1470 ~ -1064` first (`/kill` there), respawn, come back, hold the compass. Creative mode, HUD hidden, hand shown |
| 8b | `wu-goat-horn` | Items, after #8a | `/tp @p -701.5 168 -767.5 -45 17` | `/time set 1500` | A spruce lookout on a snowy peak: a goat horn in hand, a goat missing its left horn beside the stone it rammed. `/give @p wildupdatebackport:goat_horn 1 0 {instrument:"minecraft:ponder_goat_horn"}`. Creative mode, HUD hidden, hand shown |
| 8c | `wu-disc-5` | Items, after #8b | `/tp @p -1526.9 -48.9 -999.1 142 24` | `/time set 6000` | A ruined room in ancient city A: a jukebox playing disc 5, a chest, candles, an echo shard and two disc fragments on the floor |
| 9 | `wu-boats` | Items, at the end | `/tp @p 673.5 62.95 -494.5 -90 3` | `/time set 9000` | A river: a wandering trader rows a mangrove chest boat, an allay holding an emerald beside him |
| 10 | `wu-settings` | The rest of 1.19, at the end | (your own screen) | | Backport Core settings screen on the Wild Update page. No shaders |

## Markers for DESCRIPTION.md

The integrator puts these where the table says, and replaces each with the image link once the pictures are on the
project's Media page. The old item-frame and dock shot (`wu-items`) is gone.

```
<!-- PENDING image: wu-deep-dark -->
<!-- PENDING image: wu-catalyst-bloom.gif -->
<!-- PENDING image: wu-warden.gif -->
<!-- PENDING image: wu-ancient-city -->
<!-- PENDING image: wu-mangrove-swamp -->
<!-- PENDING image: wu-blocks -->
<!-- PENDING image: wu-frogs -->
<!-- PENDING image: wu-frog-eats.gif -->
<!-- PENDING image: wu-allay -->
<!-- PENDING image: wu-allay-delivers.gif -->
<!-- PENDING image: wu-recovery-compass -->
<!-- PENDING image: wu-goat-horn -->
<!-- PENDING image: wu-disc-5 -->
<!-- PENDING image: wu-boats -->
<!-- PENDING image: wu-settings -->
```

## Layout on the page

* **The deep dark**: #1 and its GIF under the sculk paragraph, the warden GIF #2 under the warden paragraph, #3 under
  the ancient city paragraph.
* **Mangrove swamps**: #4 under the paragraph, #5 after it (the blocks).
* **Mobs**: #6 and the frog GIF, then #7 and the allay GIF.
* **Items**: #8a, #8b and #8c, then the boats #9.
* **The rest of 1.19**: #10, the settings screen, at the end, as on the other pages.
