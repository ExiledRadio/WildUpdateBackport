# 1.3.0

*   **Biome weights moved to Backport Core 1.6.0**: how often the mangrove swamp generates is now set in the Biome Weights section of the settings screen's Family page, or in `config/backportcore.cfg` under `biomes.weights` as `wildupdatebackport:mangrove_swamp`. This mod's own `biomes.weights` is gone: the first start with this version copies your values across, then removes the old key.
*   **A biome weight for the deep dark**: the Biome Weights page (and `biomes.weights` in `config/backportcore.cfg`, as `wildupdatebackport:deep_dark`) now also sets how much of the underground under hills and mountains is deep dark, in Default and other 1.12 worlds. 1 is as before, 0.5 leaves about half of it, 2 adds about as much again under other land (never under oceans, rivers or beaches), 0 turns it off; ancient cities follow it. Only new chunks change. Caves & Cliffs worlds place the deep dark by 1.19's climate.
*   Fixed: a frog next to its prey (on a lily pad, or just landed) waited up to 20 seconds before using its tongue. It now eats a small magma cube or slime beside it at once, as in 1.19.
*   Fixed: a sculk vein placed with /setblock (or by another mod) with no face to cling to showed as a full cube. It now breaks, as a vein with no faces does in 1.19.
*   Fixed: with Damage Indicators, the warden's portrait was black except its ribs (no pale bone on its arms, no glowing spots), and after looking at a warden the blocks in the hotbar drew flat, without their shaded sides. The warden's glowing layers and the allay's translucent body now draw the same in another mod's HUD as in the world, and leave its drawing state as they found it.
*   The coremod's shared helpers now come from Backport Core 1.6.0 (`AsmUtil`) instead of a copy in this mod. No change in game.
*   For mod authors: the biome weights and the composter hand-over now use Backport Core's shared code instead of copies of it. Nothing changes in game.
*   The warden's animations now use Backport Core's shared animation code. Nothing changes in game.
*   **Goats are now Backport Core's** (Core 1.6.0), with this mod's goat settings when Caves & Cliffs Backport is not installed. Goats in your worlds and goat spawn eggs load unchanged, as Core's, and they now have Caves & Cliffs' goat fixes: walking long jumps, spawning on powder snow, and the hitbox staying centered when a kid grows up. Goat horns drop as before. With an older Caves & Cliffs Backport (1.2.x) its goat is used and does not drop horns: update both.

Needs Backport Core 1.6.0 or newer.

# 1.2.1

*   **Fewer mangrove swamps with Biomes O' Plenty**: Biomes O' Plenty copied the mangrove swamp into all four of its hot climates at the swamp's weight, so it took a quarter of the savanna climate and more ground than savannas. It now generates in BoP's hot desert, tropical and hot swamp climates at BoP's swamp weight, and never in its savanna or wasteland climates. Default worlds are unchanged.
*   **Biome weights**: `biomes.weights` sets how often the mangrove swamp generates (`mangrove_swamp=1` is the default, 2 doubles it, 0 turns it off). Only newly generated chunks change. Caves & Cliffs' 1.18 worlds place it by 1.19's climate instead.
*   With Dynamic Trees - Backport: where Dynamic Trees refuses a tree's spot (its soil, no room), worldgen leaves it empty, as Dynamic Trees' own worldgen does, instead of placing a static mangrove there.

Needs Backport Core 1.5.1 or newer.

# 1.2.0

*   **Faster deep dark generation**: sculk veins replaced while the sculk patches generate no longer slow down the chunk.
*   **How Did We Get Here? now needs Darkness**, as in 1.19 (through Backport Core 1.5.0).
*   **Darkness works with Backport Core 1.5.0's 26.1 lightmap**: its pulse and Darkness Pulsing reach Core's lightmap directly.
*   **Sculk sensors and wardens hear more**, through Backport Core 1.5.0, as in 1.19: a spawner spawning a mob, a chicken laying an egg, stripping, tilling and making paths, a daylight detector toggled, a snow golem's snow, villagers planting crops, a cauldron filling, releasing a bow or crossbow, lowering a shield, and chorus fruit teleports.
*   **Biome music**, as in 1.19: swamps and mangrove swamps play *Aerie*, *Firebugs* and *Labyrinthine*, and the deep dark plays *Ancestry* (in Caves & Cliffs Backport's 1.18 worlds, where the deep dark is). As 1.19's, each comes 10 to 20 minutes apart and lets a track already playing finish.
*   **Splash and lingering water bottles put out burning mobs and players** within 4 blocks, as in 1.19.3. It has its own setting.
*   **The polar bear spawn egg has 1.19.3's colors.** It has its own setting.
*   **The warden warning level now survives death**, as in 1.19.3: a sculk shrieker's warnings (and their cooldown) carry over when you respawn or leave the End. They still wear off one level every 10 minutes without a warning.
*   **Endermen can pick up mud and muddy mangrove roots**, as in 1.19.
*   **Frogspawn can sit on the water a waterlogged block holds**, with Fluidlogged API, as in 1.19. It still needs still water, and it washes away if that water goes.
*   **With Caves & Cliffs Backport, axolotls hunt tadpoles**, as in 1.19, and then wait out their two-minute hunting cooldown as they do after any hunt.
*   **With Nether Update Backport, sculk spreads over crimson and warped nylium, basalt, blackstone and soul soil**, as in 1.19.
*   **The hurt tilt shows which way a hit came from**, as in 1.19.4, in singleplayer and on servers with this mod. It has its own setting.
*   **The swamp tracks on the title screen play at 1.19's lower volume** (0.4).
*   **Game Drops Backport's TNT cube follows `tntExplosionDropDecay`**, as TNT does (26.2), so its explosion drops every block by default.
*   **Worldgen errors no longer crash the game**: if another mod's worldgen is in a bad state when ancient cities, deep dark features or the mansion and outpost allays generate, that piece is skipped for the chunk and the error is logged once.

Needs Backport Core 1.5.0 or newer.

# 1.1.4

*   **Dynamic mangroves** with Dynamic Trees - Backport installed: mangrove swamps grow its dynamic mangroves, prop roots and all, and mangrove propagules grow into them.

Needs Backport Core 1.4.9 or newer.

# 1.1.3

*   **1.19's look and feel is now Backport Core's**, so it shows with any 1.19 or later backport, with or without this mod: the title logo, the button, check box and creative tab textures, the Accessibility icon, the Mojang Studios logo, the multiplayer warning, 1.19.x's splashes and wording, F3 + F's removal and the F3 "Allocation rate" line, Auto-Jump off by default, and Damage Tilt, Glint Speed and Glint Strength. Your settings are kept. The mangrove swamp panorama, the menu music and Darkness Pulsing stay in this mod.

Needs Backport Core 1.4.7 or newer.

# 1.1.2

*   **Realistic Terrain Generation** (and RTG Unofficial): mangrove swamps now generate in RTG worlds, on RTG's swamp terrain. RTG turned them into plains. Needs Backport Core 1.4.5.
*   **1.19.3's creative tabs**: Building Blocks, Colored Blocks, Natural Blocks, Functional Blocks, Redstone Blocks, Tools & Utilities, Combat, Food & Drinks, Ingredients and Spawn Eggs, with 1.19.3's tab sprites. Operator Utilities shows with Operator Items Tab in Controls. Needs Backport Core 1.4.5; with an older Core the tabs stay 1.12.2's.
*   **Boats are now Backport Core's**, one boat and one boat with chest for every backport's wood. Mangrove boats and boats with chest look, float, steer and drop as before, and boats already in your worlds are kept, with their wood, the chest's contents and whoever rides them.
*   **A boat with chest broken by a creative player now drops what was inside**, as in 1.19.
*   **With Game Drops Backport, golden dandelions lock tadpoles**, as in 26.1, and **ancient city chests have no name tags**.
*   **Fixed: the iron golem and snow golem spawn eggs had no texture of their own** with Backport Core's newer textures.
*   **Fixed: ancient cities were full of lava and water**, and glow lichen (from Caves & Cliffs Backport) hung in the air around them. Around a city, caves now fill with lava only below it, as in 1.19, and no springs or lakes form. New chunks only.

Needs Backport Core 1.4.4 or newer.

# 1.1.1

*   **Fixed: mangrove roots broke into black and pink particles** instead of their own texture.

# 1.1.0

*   **1.19.3 and 1.19.4 game rules**: blockExplosionDropDecay, mobExplosionDropDecay, tntExplosionDropDecay, snowAccumulationHeight, waterSourceConversion, lavaSourceConversion, globalSoundEvents, commandModificationBlockLimit and doVinesSpread. At their defaults every block TNT blows up drops; the rest plays as 1.12.2.
*   **Smaller 1.19.x changes**, each with its own setting:
    *   spawners placed without a mob are empty until a spawn egg is used on them;
    *   renamed armor stands keep their name when placed and broken;
    *   mobs no longer spawn on chorus flowers or scaffolding;
    *   the other backports' leaves can be waterlogged, with Fluidlogged API;
    *   bonus chests can hold mangrove logs.
*   **Shared vibrations**: sculk sensors, shriekers and wardens now use Backport Core's vibrations. With Trails & Tales Backport they also hear mounting, dismounting, unequipping and amethyst resonance, as in 1.20.
*   **Fixed ancient cities in other mods' extended-height worlds** generating 59 blocks too high.
*   **Fixed cascading generation around ancient cities** while pregenerating, and a missing ancient city wall piece being logged.

Needs Backport Core 1.4.0 or newer.

# 1.0.0

First release: all of 1.19 The Wild Update on Minecraft 1.12.2.

*   **The deep dark**: sculk, sculk sensors, shriekers and catalysts deep underground, and ancient cities built from 1.19's own structure files.
*   **The warden**: blind, follows vibrations and smell, brings Darkness, and digs back down when it loses interest.
*   **Mangrove swamps**: mangrove trees on their roots, mud, packed mud, mud bricks and every mangrove wood block.
*   **Mobs**: frogs in three kinds, tadpoles, froglights, and the allay.
*   **Items**: the recovery compass, Music Disc 5, Swift Sneak, goat horns, and boats with chests.
*   **The rest of 1.19**: 1.19's smaller changes, menu music, splashes and title screen.
*   **Works with** Caves & Cliffs Backport's 1.18 worlds, OptiFine and shaders, and Quark.
