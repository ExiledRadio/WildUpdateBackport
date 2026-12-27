# 1.4.4

*   Fixed: on servers with a large pregenerated world, Wild Update could use up to a full tick every second, which lowered TPS even with nobody online.

# 1.4.3

*   Fixed: other mods' mobs spawned in the deep dark and ancient cities on Caves & Cliffs terrain. As in Minecraft, nothing spawns there but the warden.
*   Needs Backport Core 1.9.1 or later. The sounds are Mojang's files, so they are no longer in this jar: a chat message offers to download them from Mojang's servers.

# 1.4.2

*   Data packs can add and change frog variants, give goat horns in loot, and have their own ancient cities with sculk patches.
*   Data pack advancements can test for sculk catalysts, allays and bucketed tadpoles.
*   New superflat worlds with the Overworld preset: allays in the cages of pillager outposts. Needs Village & Pillage Backport.
*   Fixed: with So Many Enchantments, ancient city chests were empty.
*   Needs Backport Core 1.9.0 or later.

# 1.4.1

*   Fixed: with Biomes O' Plenty or OTG installed, mobs farther than 15 blocks showed through the Darkness effect's fog.
*   Fixed: an infinite Darkness effect (`/effect give ... infinite`) never darkened the screen.
*   Darkness uses current Java's `minecraft:darkness` id. The effect in existing worlds carries over.
*   Fixed: on Cleanroom 0.7, mangrove swamp shores generated as 1.12.2's.
*   The mod list shows the mod's icon.
*   Needs Backport Core 1.8.0 or later.

# 1.4.0

*   Enchantments use current Java's `minecraft:` ids. Items in existing worlds keep their enchantments.
*   Music now uses Mojang's current vanilla audio files, about half the size, same tracks.
*   Sound effects and title panoramas shared with other backports now come from Backport Core, so the jar is smaller. Nothing sounds or looks different.
*   Needs Backport Core 1.7.0 or later.

# 1.3.0

*   **Goats moved to Backport Core.** Goats load unchanged and now get Caves & Cliffs' goat fixes: walking long jumps, spawning on powder snow, and kids staying centered as they grow. With Caves & Cliffs Backport 1.2.x, update both.
*   **Deep dark weight**: Backport Core's Biome Weights list also sets how much of the underground under hills and mountains is deep dark, in Default and other 1.12 worlds. Ancient cities follow it. Caves & Cliffs worlds place it by 1.19's climate.
*   **Biome weights moved to Backport Core**: the mangrove swamp is set in the Biome Weights section at the bottom of Backport Core's Family page, or `biomes.weights` in `config/backportcore.cfg`. Your old `biomes.weights` values are copied over on first start.
*   Fixed: a frog next to its prey waited up to 20 seconds before eating it.
*   Fixed: a sculk vein with no face to cling to showed as a full cube. It now breaks.
*   Fixed: with Damage Indicators, the warden's portrait was black, and hotbar blocks lost their shading after looking at a warden.
*   The jar is now named `Backport-WildUpdate-1.3.0.jar`. If you install by hand, delete the old `WildUpdateBackport-*.jar` first, or Forge stops with a duplicate mod error.
*   For mod authors: the coremod helpers, biome weights, composter hand-over and warden animations use Backport Core's shared code.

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
