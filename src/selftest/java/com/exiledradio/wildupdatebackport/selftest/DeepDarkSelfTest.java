package com.exiledradio.wildupdatebackport.selftest;

import com.exiledradio.backportcore.locate.StructureLocate;
import com.exiledradio.backportcore.structure.JigsawElement;
import com.exiledradio.backportcore.structure.ScatteredStructure;
import com.exiledradio.backportcore.structure.StructureRandoms;
import com.exiledradio.backportcore.structure.Structures;
import com.exiledradio.wildupdatebackport.common.Owners;
import com.exiledradio.wildupdatebackport.deepdark.AncientCityLoot;
import com.exiledradio.wildupdatebackport.deepdark.DeepDark;
import com.exiledradio.wildupdatebackport.deepdark.DeepDarkContent;
import com.exiledradio.wildupdatebackport.deepdark.DeepDarkPending;
import com.exiledradio.wildupdatebackport.deepdark.DeepslateCopies;
import com.exiledradio.wildupdatebackport.deepdark.city.AncientCityStructure;
import com.exiledradio.wildupdatebackport.deepdark.city.CityBeard;
import com.exiledradio.wildupdatebackport.deepdark.city.CityLayout;
import com.exiledradio.wildupdatebackport.deepdark.city.CityPiece;
import com.exiledradio.wildupdatebackport.items.ItemsContent;
import com.exiledradio.wildupdatebackport.sculk.BlockSculkShrieker;
import com.exiledradio.wildupdatebackport.sculk.SculkContent;
import net.minecraft.block.Block;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.eventhandler.Event;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Stream DD: reinforced deepslate, the deepslate copies, the ancient city against vanilla 1.19.2 (tools/deepdark/
 * oracle119.txt: grid chunks, generation stubs and whole layouts for four seeds), its loot, a city built in this world,
 * and the deep dark's features and spawns.
 */
public final class DeepDarkSelfTest implements SelfTest {

    @Override
    public String name() {
        return "deepdark";
    }

    @Override
    public void run(Check c) throws Exception {
        blocks(c);
        if (Boolean.TRUE.equals(net.minecraft.launchwrapper.Launch.blackboard.get("fml.deobfuscatedEnvironment"))) {
            patches(c); // reads the game's classes by their development names
        }
        packPatch(c);
        oracle(c);
        loot(c);
        world(c);
        weights(c);
    }

    /** A data pack's ancient city: its pools' sculk_patch_ancient_city goes through Core's JigsawPools to ours. */
    private static void packPatch(Check c) {
        String id = "minecraft:sculk_patch_ancient_city";
        com.exiledradio.backportcore.structure.JigsawPools.FeaturePlacer placer = com.exiledradio.backportcore.structure.JigsawPools.placer(id);
        if (!c.ok(placer != null, id + " has a placer") || SculkContent.sculkBlock() == null) {
            return;
        }
        WorldServer world = c.world;
        BlockPos origin = new BlockPos(5000, 41, 5000);
        for (int x = (origin.getX() >> 4) - 3; x <= (origin.getX() >> 4) + 3; x++) {
            for (int z = (origin.getZ() >> 4) - 3; z <= (origin.getZ() >> 4) + 3; z++) {
                world.getChunk(x, z);
            }
        }
        BlockPos lo = origin.add(-12, -2, -12), hi = origin.add(12, 6, 12);
        for (BlockPos p : BlockPos.getAllInBoxMutable(lo, hi)) {
            world.setBlockState(p, p.getY() < origin.getY() ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState(), 2);
        }
        placer.place(world, origin, new Random(5L), new com.google.gson.JsonPrimitive(id));
        DeepDarkPending pending = DeepDarkPending.of(world);
        int cx = (origin.getX() - 8) >> 4, cz = (origin.getZ() - 8) >> 4;
        c.ok(pending.isWaiting(cx, cz), id + " waits for the chunks it can reach");
        long time = world.getTotalWorldTime();
        world.getWorldInfo().setWorldTotalTime(time - time % 20L);
        new com.exiledradio.wildupdatebackport.deepdark.DeepDarkFeatures.Waiting().worldTick(
                new net.minecraftforge.fml.common.gameevent.TickEvent.WorldTickEvent(net.minecraftforge.fml.relauncher.Side.SERVER,
                        net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END, world));
        world.getWorldInfo().setWorldTotalTime(time);
        int sculk = 0;
        for (BlockPos p : BlockPos.getAllInBoxMutable(lo, hi)) {
            sculk += world.getBlockState(p).getBlock() == SculkContent.sculkBlock() ? 1 : 0;
        }
        c.ok(!pending.isWaiting(cx, cz) && sculk > 20, id + " spreads sculk once they are loaded (" + sculk + ")");
    }

    // ---- Backport Core's biomes.weights line wildupdatebackport:deep_dark on a 1.12 map

    private void weights(Check c) {
        c.ok(com.exiledradio.backportcore.worldgen.BiomeWeights.registered("wildupdatebackport", "deep_dark") != null,
                "deep_dark is on Core's Biome Weights page");
        c.eq(1.0D, com.exiledradio.backportcore.worldgen.BiomeWeights.defaultWeight("wildupdatebackport", "deep_dark"), "deep_dark default weight");
        net.minecraft.world.biome.BiomeProvider p = c.world.getBiomeProvider();
        long seed = c.world.getSeed();
        int cells = 0, land = 0, high = 0, same = 0, zero = 0, half = 0, twice = 0, notSubset = 0, notSuperset = 0, wet = 0;
        for (int x = -8192; x < 8192; x += 64) {
            for (int z = -8192; z < 8192; z += 64) {
                net.minecraft.world.biome.Biome b = p.getBiome(new BlockPos(x, 64, z), null);
                cells++;
                boolean h = DeepDark.highGround(b);
                boolean isLand = b != null && !net.minecraftforge.common.BiomeDictionary.hasType(b, net.minecraftforge.common.BiomeDictionary.Type.OCEAN)
                        && !net.minecraftforge.common.BiomeDictionary.hasType(b, net.minecraftforge.common.BiomeDictionary.Type.RIVER)
                        && !net.minecraftforge.common.BiomeDictionary.hasType(b, net.minecraftforge.common.BiomeDictionary.Type.BEACH);
                land += isLand ? 1 : 0;
                high += h ? 1 : 0;
                same += DeepDark.column(seed, x, z, b, 1.0D) == h ? 1 : 0;
                zero += DeepDark.column(seed, x, z, b, 0.0D) ? 1 : 0;
                boolean hh = DeepDark.column(seed, x, z, b, 0.5D);
                boolean tt = DeepDark.column(seed, x, z, b, 2.0D);
                half += hh ? 1 : 0;
                notSubset += hh && !h ? 1 : 0;
                twice += tt ? 1 : 0;
                notSuperset += h && !tt ? 1 : 0;
                wet += !isLand && (hh || tt) ? 1 : 0;
            }
        }
        com.exiledradio.wildupdatebackport.WildUpdateBackport.LOGGER.info(
                "SELFTEST deep_dark weights over {} columns: land {} high ground {} ({}% of land), w0.5 {} w2 {}", cells, land, high,
                String.format("%.1f", 100.0D * high / Math.max(1, land)), half, twice);
        c.eq(cells, same, "deep_dark weight 1: exactly the high ground");
        c.eq(0, zero, "deep_dark weight 0: nowhere");
        c.eq(0, notSubset, "deep_dark weight 0.5: only under high ground");
        c.ok(half > high * 0.3 && half < high * 0.7, "deep_dark weight 0.5: about half (" + half + " of " + high + ")");
        c.eq(0, notSuperset, "deep_dark weight 2: under all the high ground");
        c.ok(twice > high * 1.5 && twice < high * 2.7, "deep_dark weight 2: about twice (" + twice + " of " + high + ")");
        c.eq(0, wet, "deep_dark: never under ocean, river or beach at any weight");
        c.ok(high > land / 6 && high < land / 2, "high ground is about a quarter of the land (DeepDark.CHANCE 4): " + high + " of " + land);
        String[] saved = com.exiledradio.backportcore.CoreConfig.biomes.weights;
        try {
            BlockPos at = null;
            for (int x = -8192; x < 8192 && at == null; x += 64) {
                for (int z = -8192; z < 8192; z += 64) {
                    if (DeepDark.highGround(p.getBiome(new BlockPos(x, 64, z), null))) {
                        at = new BlockPos(x, DeepDark.MIN_Y_119 + DeepDark.shift(c.world) + 5, z);
                        break;
                    }
                }
            }
            c.ok(at != null && DeepDark.at(c.world, at), "deep_dark under high ground at weight 1");
            com.exiledradio.backportcore.CoreConfig.biomes.weights = new String[] {"wildupdatebackport:deep_dark=0"};
            c.ok(at != null && !DeepDark.at(c.world, at), "Core's line wildupdatebackport:deep_dark=0 turns it off");
            com.exiledradio.backportcore.CoreConfig.biomes.weights = new String[] {"othermod:deep_dark=0"};
            c.ok(at != null && DeepDark.at(c.world, at), "another mod's deep_dark line leaves it");
        } finally {
            com.exiledradio.backportcore.CoreConfig.biomes.weights = saved;
        }
    }

    // ---- P19 and P20: no springs or lakes near a city

    private void patches(Check c) throws Exception {
        java.io.File srg = new java.io.File(System.getProperty("user.home"),
                ".gradle/caches/minecraft/net/minecraftforge/forge/1.12.2-14.23.5.2847/stable/39/forge-1.12.2-14.23.5.2847-srgBin.jar");
        String[] targets = com.exiledradio.wildupdatebackport.asm.DeepDarkTransformer.TARGETS;
        for (int n = 0; n < targets.length; n++) {
            String t = targets[n];
            String path = t.replace('.', '/') + ".class";
            byte[] dev = readAll(DeepDarkSelfTest.class.getResourceAsStream("/" + path));
            checkPatch(c, "dev " + t, n == 0 ? com.exiledradio.wildupdatebackport.asm.DeepDarkTransformer.patchSprings(dev)
                    : com.exiledradio.wildupdatebackport.asm.DeepDarkTransformer.patchLakes(dev), n == 0 ? "springBlock" : "lakeHeight");
            if (!c.ok(srg.isFile(), "Forge's SRG jar is in the Gradle cache")) {
                continue;
            }
            java.util.zip.ZipFile zip = new java.util.zip.ZipFile(srg);
            try {
                java.util.zip.ZipEntry e = zip.getEntry(path);
                byte[] bytes = e == null ? null : readAll(zip.getInputStream(e));
                byte[] patched = bytes == null ? null : n == 0 ? com.exiledradio.wildupdatebackport.asm.DeepDarkTransformer.patchSprings(bytes)
                        : com.exiledradio.wildupdatebackport.asm.DeepDarkTransformer.patchLakes(bytes);
                checkPatch(c, "SRG " + t, patched, n == 0 ? "springBlock" : "lakeHeight");
                if (patched != null) {
                    String error = FrameCheck.verify(srg, t, patched);
                    c.ok(error == null, "the JVM verifies the patched SRG " + t + (error == null ? "" : ": " + error));
                }
            } finally {
                zip.close();
            }
        }
        // Loading them patches them (1.18 terrain never uses either).
        Class.forName(com.exiledradio.wildupdatebackport.asm.DeepDarkTransformer.TARGETS[0]);
        Class.forName(com.exiledradio.wildupdatebackport.asm.DeepDarkTransformer.TARGETS[1]);
        c.ok(com.exiledradio.wildupdatebackport.asm.DeepDarkTransformer.appliedP19, "P19 patched WorldGenLiquids in this game");
        c.ok(com.exiledradio.wildupdatebackport.asm.DeepDarkTransformer.appliedP20, "P20 patched WorldGenLakes in this game");
        // Far from any city the hooks change nothing.
        WorldServer world = c.world;
        BlockPos far = new BlockPos(30000000 - 64, 20, 30000000 - 64);
        c.eq(7, com.exiledradio.wildupdatebackport.deepdark.city.CityLiquids.lakeHeight(7, new BlockPos(0, 7, 0).add(-1000000, 0, 0), world),
                "a lake far from any city keeps its height");
        c.eq(3, com.exiledradio.wildupdatebackport.deepdark.city.CityLiquids.lakeHeight(3, far, world), "a lake too low is left to vanilla's own test");
    }

    private static void checkPatch(Check c, String what, byte[] patched, String hook) {
        if (!c.ok(patched != null, what + " was patched")) {
            return;
        }
        org.objectweb.asm.tree.ClassNode node = new org.objectweb.asm.tree.ClassNode();
        new org.objectweb.asm.ClassReader(patched).accept(node, 0);
        int hooks = 0;
        for (org.objectweb.asm.tree.MethodNode m : node.methods) {
            for (org.objectweb.asm.tree.AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext()) {
                if (i instanceof org.objectweb.asm.tree.MethodInsnNode && ((org.objectweb.asm.tree.MethodInsnNode) i).owner.endsWith("city/CityLiquids")
                        && hook.equals(((org.objectweb.asm.tree.MethodInsnNode) i).name)) {
                    hooks++;
                }
            }
            try {
                new org.objectweb.asm.tree.analysis.Analyzer<org.objectweb.asm.tree.analysis.BasicValue>(
                        new org.objectweb.asm.tree.analysis.BasicVerifier()).analyze(node.name, m);
            } catch (Exception e) {
                c.fail(what + "." + m.name + " fails ASM's stack check: " + e);
            }
        }
        c.eq(1, hooks, what + ": one call to CityLiquids." + hook);
    }

    private static byte[] readAll(java.io.InputStream in) throws java.io.IOException {
        if (in == null) {
            return null;
        }
        try {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    // ---- blocks

    private void blocks(Check c) {
        Block r = DeepDarkContent.reinforcedDeepslate();
        c.ok(r != null && r.getRegistryName().toString().equals("wildupdatebackport:reinforced_deepslate"), "reinforced deepslate is registered");
        if (r == null) {
            return;
        }
        IBlockState s = r.getDefaultState();
        c.ok(Math.abs(s.getBlockHardness(c.world, BlockPos.ORIGIN) - 55.0F) < 1e-4, "reinforced deepslate: strength 55");
        c.ok(Math.abs(r.getExplosionResistance(null) - 1200.0F) < 0.01F, "reinforced deepslate: blast resistance 1200 (" + r.getExplosionResistance(null) + ")");
        c.eq(EnumPushReaction.BLOCK, s.getPushReaction(), "reinforced deepslate cannot be pushed");
        c.ok(r.getDrops(c.world, BlockPos.ORIGIN, s, 0).isEmpty(), "reinforced deepslate drops nothing");
        c.ok(net.minecraft.item.Item.getItemFromBlock(r) != Items.AIR, "reinforced deepslate has an item (creative)");
        c.ok(DeepDarkContent.biome() != null && "wildupdatebackport:deep_dark".equals(DeepDarkContent.biome().getRegistryName().toString()),
                "a deep_dark biome is registered for 1.18 terrain to report");
        c.ok(DeepDarkContent.biome().getSpawnableList(net.minecraft.entity.EnumCreatureType.MONSTER).isEmpty(), "the deep dark biome spawns nothing");

        boolean cc = Owners.present(Owners.CAVES_AND_CLIFFS);
        c.ok(DeepslateCopies.registered() != cc, "deepslate copies registered exactly when Caves & Cliffs is absent");
        String[] names = {"deepslate", "cobbled_deepslate", "polished_deepslate", "deepslate_bricks", "deepslate_tiles", "chiseled_deepslate",
                "cracked_deepslate_bricks", "cracked_deepslate_tiles", "cobbled_deepslate_stairs", "cobbled_deepslate_slab",
                "cobbled_deepslate_double_slab", "cobbled_deepslate_wall", "polished_deepslate_stairs", "polished_deepslate_slab",
                "polished_deepslate_double_slab", "polished_deepslate_wall", "deepslate_brick_stairs", "deepslate_brick_slab",
                "deepslate_brick_double_slab", "deepslate_brick_wall", "deepslate_tile_stairs", "deepslate_tile_slab",
                "deepslate_tile_double_slab", "deepslate_tile_wall"};
        int found = 0;
        for (String n : names) {
            if (Owners.block(Owners.CAVES_AND_CLIFFS, n) != null) {
                found++;
            }
        }
        c.eq(names.length, found, "the whole deepslate set resolves (owner's or ours)");
        if (!cc) {
            Block deepslate = Owners.ourBlock("deepslate");
            c.ok(Math.abs(deepslate.getDefaultState().getBlockHardness(c.world, BlockPos.ORIGIN) - 3.0F) < 1e-4, "deepslate hardness 3");
            c.ok(Math.abs(Owners.ourBlock("deepslate_tiles").getDefaultState().getBlockHardness(c.world, BlockPos.ORIGIN) - 3.5F) < 1e-4,
                    "deepslate tiles hardness 3.5");
            c.eq(Item(Owners.ourBlock("cobbled_deepslate")), deepslate.getItemDropped(deepslate.getDefaultState(), new Random(1), 0),
                    "deepslate drops cobbled deepslate");
        }
    }

    private static net.minecraft.item.Item Item(Block b) {
        return net.minecraft.item.Item.getItemFromBlock(b);
    }

    // ---- vanilla 1.19.2

    private void oracle(Check c) throws Exception {
        File file = new File("../tools/deepdark/oracle119.txt");
        c.ok(file.exists(), "the 1.19.2 oracle file is there (" + file.getAbsolutePath() + ")");
        if (!file.exists()) {
            return;
        }
        int cands = 0, grid = 0, stubs = 0, valid = 0, worldCands = 0, worldSame = 0;
        boolean modern = DeepDark.modern(c.world);
        Map<String, List<String[]>> pieces = new LinkedHashMap<String, List<String[]>>();
        Map<String, List<String[]>> beards = new LinkedHashMap<String, List<String[]>>();
        for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
            String[] a = line.split(" ");
            if (a[0].equals("cand")) {
                cands++;
                long seed = Long.parseLong(a[1]);
                int cx = Integer.parseInt(a[2]), cz = Integer.parseInt(a[3]);
                ChunkPos ours = AncientCityStructure.PLACEMENT.candidate(seed, cx, cz);
                if (ours.x == cx && ours.z == cz) {
                    grid++;
                } else {
                    c.fail("grid: seed " + seed + " vanilla " + cx + "," + cz + " ours " + ours);
                }
                if (a[4].equals("none")) {
                    continue;
                }
                CityLayout.Stub stub = CityLayout.start(new BlockPos(cx << 4, CityLayout.START_Y_119, cz << 4), StructureRandoms.start(seed, cx, cz));
                BlockPos want = new BlockPos(Integer.parseInt(a[4]), Integer.parseInt(a[5]), Integer.parseInt(a[6]));
                if (stub != null && stub.position.equals(want)) {
                    stubs++;
                } else {
                    c.fail("stub: seed " + seed + " chunk " + cx + "," + cz + " vanilla " + want + " ours " + (stub == null ? null : stub.position));
                }
                if (a[7].equals("deep_dark")) {
                    valid++;
                }
                if (modern && seed == c.world.getSeed()) {
                    worldCands++;
                    boolean starts = ScatteredStructure.of(c.world, Structures.ANCIENT_CITY).startsAt(c.world, cx, cz);
                    if (starts == a[7].equals("deep_dark")) {
                        worldSame++;
                    } else {
                        c.fail("1.18 terrain: chunk " + cx + "," + cz + " vanilla " + a[7] + ", ours " + (starts ? "a city" : "none"));
                    }
                }
            } else if (a[0].equals("piece") || a[0].equals("beard")) {
                String key = a[1] + " " + a[2] + " " + a[3];
                Map<String, List<String[]>> into = a[0].equals("piece") ? pieces : beards;
                List<String[]> list = into.get(key);
                if (list == null) {
                    into.put(key, list = new ArrayList<String[]>());
                }
                list.add(a);
            }
        }
        c.ok(cands > 0, "oracle candidates read: " + cands + " (" + valid + " in the deep dark)");
        c.eq(cands, grid, "every grid chunk is vanilla's (spacing 24, separation 8, salt 20083232)");
        c.eq(cands, stubs, "every generation stub is vanilla's (start piece, rotation, city_anchor)");
        if (modern) {
            c.ok(worldCands > 0, "1.18 terrain world on an oracle seed: " + worldCands + " candidates");
            c.eq(worldCands, worldSame, "1.18 terrain: a city starts exactly where 1.19.2 has one (" + worldSame + "/" + worldCands + ")");
        }

        int cities = 0, same = 0, beardPoints = 0, beardSame = 0, beardNonZero = 0;
        for (Map.Entry<String, List<String[]>> e : pieces.entrySet()) {
            String[] k = e.getKey().split(" ");
            long seed = Long.parseLong(k[0]);
            int cx = Integer.parseInt(k[1]), cz = Integer.parseInt(k[2]);
            List<CityPiece> ours = CityLayout.assemble(new BlockPos(cx << 4, CityLayout.START_Y_119, cz << 4), StructureRandoms.start(seed, cx, cz));
            List<String[]> want = e.getValue();
            cities++;
            boolean match = ours.size() == want.size();
            String first = match ? null : "piece count vanilla " + want.size() + " ours " + ours.size();
            for (int i = 0; i < Math.min(ours.size(), want.size()); i++) {
                String[] w = want.get(i);
                CityPiece p = ours.get(i);
                StructureBoundingBox b = p.getBoundingBox();
                String got = describe(p.element()) + " " + p.rotation().name() + " " + b.minX + " " + b.minY + " " + b.minZ + " " + b.maxX + " "
                        + b.maxY + " " + b.maxZ;
                String exp = w[5] + " " + w[6] + " " + w[7] + " " + w[8] + " " + w[9] + " " + w[10] + " " + w[11] + " " + w[12];
                if (!got.equals(exp)) {
                    match = false;
                    if (first == null) {
                        first = "piece " + i + " vanilla [" + exp + "] ours [" + got + "]";
                    }
                    break;
                }
            }
            if (match) {
                same++;
            } else {
                c.fail("layout seed " + seed + " chunk " + cx + "," + cz + ": " + first);
            }
            // The terrain's beard_box around it (rigid boxes, ground level deltas, junctions), value for value.
            List<String[]> beard = beards.get(e.getKey());
            if (beard != null) {
                for (String[] b : beard) {
                    int x = Integer.parseInt(b[4]), y = Integer.parseInt(b[5]), z = Integer.parseInt(b[6]);
                    double want2 = Double.longBitsToDouble(Long.parseLong(b[7]));
                    double got = CityBeard.density(ours, x, y, z);
                    beardPoints++;
                    if (want2 != 0.0) {
                        beardNonZero++;
                    }
                    if (Double.doubleToLongBits(got) == Double.doubleToLongBits(want2)) {
                        beardSame++;
                    } else if (beardPoints - beardSame <= 5) {
                        c.fail("beard seed " + seed + " city " + cx + "," + cz + " at " + x + " " + y + " " + z + ": vanilla " + want2
                                + " ours " + got);
                    }
                }
            }
        }
        c.ok(beardNonZero > 0, "oracle beard values read: " + beardPoints + " (" + beardNonZero + " in a beard)");
        c.eq(beardPoints, beardSame, "the city's beard_box is 1.19.2's, value for value (" + beardSame + "/" + beardPoints + ")");
        c.ok(cities > 0, "oracle layouts read: " + cities);
        c.eq(cities, same, "every city lays out piece for piece as 1.19.2's (" + same + "/" + cities + ")");
    }

    static String describe(JigsawElement e) {
        String type = e.json() != null && e.json().has("element_type") ? e.json().get("element_type").getAsString() : "";
        if (type.endsWith("list_pool_element")) {
            return "list:" + describe(e.parts().get(0));
        }
        if (type.endsWith("feature_pool_element")) {
            return "feature";
        }
        return e.template() == null ? "empty" : e.template().toString();
    }

    // ---- loot

    private void loot(Check c) {
        LootTable table = c.world.getLootTableManager().getLootTableFromLocation(AncientCityLoot.CITY);
        c.ok(table.getPool("wildupdatebackport:ancient_city") != null, "the ancient city table has its pool");
        // So Many Enchantments' mixin clears and refills the list of every enchant_randomly as it is made.
        boolean open = true;
        {
            List<net.minecraft.world.storage.loot.LootEntry> entries = net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
                    net.minecraft.world.storage.loot.LootPool.class, table.getPool("wildupdatebackport:ancient_city"), "lootEntries", "field_186453_a");
            for (net.minecraft.world.storage.loot.LootEntry e : entries) {
                if (!(e instanceof net.minecraft.world.storage.loot.LootEntryItem)) {
                    continue;
                }
                net.minecraft.world.storage.loot.functions.LootFunction[] functions = net.minecraftforge.fml.relauncher.ReflectionHelper
                        .getPrivateValue(net.minecraft.world.storage.loot.LootEntryItem.class, (net.minecraft.world.storage.loot.LootEntryItem) e,
                                "functions", "field_186369_b");
                for (net.minecraft.world.storage.loot.functions.LootFunction f : functions) {
                    if (f.getClass() == net.minecraft.world.storage.loot.functions.EnchantRandomly.class) {
                        List<net.minecraft.enchantment.Enchantment> list = net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(
                                net.minecraft.world.storage.loot.functions.EnchantRandomly.class,
                                (net.minecraft.world.storage.loot.functions.EnchantRandomly) f, "enchantments", "field_186558_b");
                        List<net.minecraft.enchantment.Enchantment> was = new java.util.ArrayList<net.minecraft.enchantment.Enchantment>(list);
                        try {
                            list.clear();
                            list.addAll(was);
                        } catch (UnsupportedOperationException ex) {
                            open = false;
                        }
                    }
                }
            }
        }
        c.ok(open, "ancient city's enchanted books load with So Many Enchantments");
        Random random = new Random(5);
        int chests = 4000, shards = 0, fragments = 0, books = 0, apples = 0, stacks = 0, tags = 0;
        for (int i = 0; i < chests; i++) {
            for (ItemStack s : table.generateLootForPools(random, new LootContext.Builder(c.world).build())) {
                stacks++;
                if (s.getItem() == ItemsContent.echoShard()) {
                    shards += s.getCount();
                } else if (s.getItem() == ItemsContent.discFragment()) {
                    fragments += s.getCount();
                } else if (s.getItem() == Items.ENCHANTED_BOOK
                        && net.minecraft.enchantment.EnchantmentHelper.getEnchantments(s).containsKey(ItemsContent.swiftSneak())) {
                    books++;
                } else if (s.getItem() == Items.GOLDEN_APPLE && s.getMetadata() == 1) {
                    apples++;
                } else if (s.getItem() == Items.NAME_TAG) {
                    tags++;
                }
            }
        }
        double rolls = 7.5D, total = 88.0D;
        double wantShards = rolls * 4 / total * 2, wantBooks = rolls * 3 / total, wantApples = rolls / total;
        c.ok(Math.abs(shards / (double) chests - wantShards) < 0.06, "echo shards per chest " + shards / (double) chests + " (1.19: " + wantShards + ")");
        c.ok(Math.abs(fragments / (double) chests - wantShards) < 0.06, "disc fragments per chest " + fragments / (double) chests);
        c.ok(Math.abs(books / (double) chests - wantBooks) < 0.03, "Swift Sneak books per chest " + books / (double) chests + " (1.19: " + wantBooks + ")");
        c.ok(Math.abs(apples / (double) chests - wantApples) < 0.025, "enchanted golden apples per chest " + apples / (double) chests);
        c.ok(stacks / (double) chests <= 10.0D, "at most 10 rolls");
        boolean gameDrops = net.minecraftforge.fml.common.Loader.isModLoaded("gamedropsbackport");
        c.ok(gameDrops ? tags == 0 : tags > 0, "name tags in ancient city chests only without Game Drops (26.1): " + tags);
        LootTable ice = c.world.getLootTableManager().getLootTableFromLocation(AncientCityLoot.ICE_BOX);
        int snow = 0;
        for (int i = 0; i < 200; i++) {
            for (ItemStack s : ice.generateLootForPools(random, new LootContext.Builder(c.world).build())) {
                if (s.getItem() == Items.SNOWBALL) {
                    snow++;
                }
            }
        }
        c.ok(snow > 0, "the ice box has snowballs");
    }

    // ---- this world

    private void world(Check c) throws Exception {
        WorldServer world = c.world;
        ScatteredStructure cities = ScatteredStructure.of(world, Structures.ANCIENT_CITY);
        c.ok(cities instanceof AncientCityStructure, "ancient cities are in the overworld");
        boolean modern = DeepDark.modern(world);
        c.eq(modern ? -27 : 32, AncientCityStructure.startY(world), "the start height (1.19's -27; moved up 59 in a 0-255 world)");
        BlockPos found;
        try {
            String near = System.getProperty("wildupdatebackport.selftest.near", "0,0");
            BlockPos from = new BlockPos(Integer.parseInt(near.split(",")[0].trim()), 0, Integer.parseInt(near.split(",")[1].trim()));
            found = StructureLocate.nearest(world, from, "minecraft:ancient_city").pos;
        } catch (Exception e) {
            c.fail("/locate structure minecraft:ancient_city: " + e);
            return;
        }
        c.ok(found != null, "/locate finds an ancient city: " + found);
        if (found == null) {
            return;
        }
        int cx = found.getX() >> 4, cz = found.getZ() >> 4;
        c.ok(cities.startsAt(world, cx, cz), "a city starts in the located chunk");
        CityLayout.Stub stub = AncientCityStructure.stub(world, cx, cz);
        c.ok(stub != null && DeepDark.at(world, stub.position), "its stub is in the deep dark");
        List<CityPiece> layout = AncientCityStructure.layout(world, cx, cz);
        StructureBoundingBox all = new StructureBoundingBox(layout.get(0).getBoundingBox());
        for (CityPiece p : layout) {
            all.expandTo(p.getBoundingBox());
        }
        c.ok(layout.size() > 20, "the city has " + layout.size() + " pieces");
        BlockPos inCity = new BlockPos(layout.get(0).getBoundingBox().minX, layout.get(0).getBoundingBox().minY + 3, layout.get(0).getBoundingBox().minZ);
        if (!modern) {
            // 1.12.2's lakes need y 5 and up; 1.18 terrain has its own.
            c.eq(0, com.exiledradio.wildupdatebackport.deepdark.city.CityLiquids.lakeHeight(inCity.getY(), inCity, world),
                    "a lake that would reach the city is not placed (P20)");
        }
        c.eq(Blocks.AIR, com.exiledradio.wildupdatebackport.deepdark.city.CityLiquids.springBlock(world, inCity.up()).getBlock(),
                "a spring that would run into the city finds no stone over it (P19)");
        int lo = modern ? -63 : 1, hi = modern ? 4 : 64;
        c.ok(all.minY >= lo && all.maxY < hi, "the city sits in y " + all.minY + "-" + all.maxY);
        // Generate every chunk of it, and the rings around, so each is populated and its deep dark decoration (which
        // waits for the chunks it can reach) runs.
        // A client watching as it generates: each chunk is sent once populated, then only the changes the server
        // tells clients about. Whatever differs at the end is a block a player sees wrong until it is resent.
        int mx0 = (all.minX >> 4) - 2, mz0 = (all.minZ >> 4) - 2, mx1 = (all.maxX >> 4) + 3, mz1 = (all.maxZ >> 4) + 3;
        ClientMirror mirror = new ClientMirror(world, all.minY - 8, all.maxY + 8);
        try {
            mirror.sendPopulated(mx0, mz0, mx1, mz1);
            for (int x = mx0; x <= mx1; x++) {
                for (int z = mz0; z <= mz1; z++) {
                    world.getChunk(x, z);
                    mirror.sendPopulated(mx0, mz0, mx1, mz1);
                }
            }
        } finally {
            mirror.close();
        }
        Map<String, String> unseen = mirror.mismatches();
        c.ok(mirror.sentChunks() > 0, "a client got " + mirror.sentChunks() + " chunks of the city");
        c.ok(unseen.isEmpty(), "a client sees every block of the city as the server has it" + (unseen.isEmpty() ? "" : ": " + unseen));
        Map<String, Integer> lost = new java.util.TreeMap<String, Integer>();
        for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(all.minX, all.minY, all.minZ), new BlockPos(all.maxX, all.maxY, all.maxZ))) {
            // The chunk packet carries id and metadata; the client works out the rest from its neighbors.
            IBlockState s = world.getBlockState(p);
            IBlockState client = Block.getStateById(Block.getStateId(s));
            if (client.getActualState(world, p) != s.getActualState(world, p)) {
                String k = String.valueOf(s);
                lost.put(k, lost.containsKey(k) ? lost.get(k) + 1 : 1);
            }
        }
        c.ok(lost.isEmpty(), "every block in the city looks the same from its id and metadata" + (lost.isEmpty() ? "" : ": " + lost));
        DeepDarkPending pending = DeepDarkPending.of(world);
        int waiting = 0;
        for (int x = (all.minX - 8) >> 4; x <= (all.maxX - 8) >> 4; x++) {
            for (int z = (all.minZ - 8) >> 4; z <= (all.maxZ - 8) >> 4; z++) {
                waiting += pending.isWaiting(x, z) ? 1 : 0;
            }
        }
        c.eq(0, waiting, "every chunk of the city got its deep dark decoration (" + pending.waiting() + " waiting at the edge)");
        Block reinforced = DeepDarkContent.reinforcedDeepslate();
        List<String> otherChests = new ArrayList<String>();
        int portal = 0, chests = 0, cityChests = 0, tiles = 0, shriekers = 0, summoners = 0, sculk = 0;
        Block tileBlock = Owners.block(Owners.CAVES_AND_CLIFFS, "deepslate_tiles");
        for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(all.minX, all.minY, all.minZ), new BlockPos(all.maxX, all.maxY, all.maxZ))) {
            IBlockState s = world.getBlockState(p);
            Block b = s.getBlock();
            if (b == reinforced) {
                portal++;
            } else if (b == Blocks.CHEST) {
                chests++;
                TileEntity te = world.getTileEntity(p);
                if (te instanceof TileEntityChest) {
                    NBTTagCompound tag = te.writeToNBT(new NBTTagCompound());
                    String table = tag.getString("LootTable");
                    if (table.startsWith("wildupdatebackport:chests/ancient_city")) {
                        cityChests++;
                    } else {
                        otherChests.add(table.isEmpty() ? "none at " + p.toImmutable() : table);
                    }
                }
            } else if (b == tileBlock) {
                tiles++;
            } else if (b == SculkContent.shriekerBlock()) {
                shriekers++;
                if (s.getValue(BlockSculkShrieker.CAN_SUMMON)) {
                    summoners++;
                }
            } else if (b == SculkContent.sculkBlock()) {
                sculk++;
            }
        }
        c.ok(portal >= 50, "the city's portal frame is reinforced deepslate (" + portal + ")");
        // One of 1.19.2's 15 template chests has no loot table (vanilla's too); another structure's chest inside the
        // city's box (a dungeon, a mineshaft) has its own. None may name a city table we failed to map.
        boolean noneEmpty = true;
        for (String o : otherChests) {
            noneEmpty &= !o.contains("ancient_city");
        }
        c.ok(cityChests >= 10 && noneEmpty, "its chests hold ancient city loot (" + cityChests + "/" + chests + ", others " + otherChests + ")");
        c.ok(tiles > 1000, "deepslate tiles: " + tiles);
        c.ok(sculk > 50, "sculk patches on the city: " + sculk);
        c.ok(shriekers == 0 || summoners == shriekers, "the city's shriekers can summon (" + summoners + "/" + shriekers + ")");
        List<EntityItem> drops = world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(all.minX, all.minY, all.minZ, all.maxX + 1, all.maxY + 1, all.maxZ + 1));
        Map<String, Integer> dropped = new LinkedHashMap<String, Integer>();
        for (EntityItem item : drops) {
            String n = item.getItem().getItem().getRegistryName() + " at " + new BlockPos(item);
            dropped.merge(item.getItem().getItem().getRegistryName().toString(), 1, Integer::sum);
            if (dropped.size() < 4) {
                BlockPos ip = new BlockPos(item);
                StringBuilder around = new StringBuilder();
                for (net.minecraft.util.EnumFacing f : net.minecraft.util.EnumFacing.VALUES) {
                    around.append(f).append('=').append(world.getBlockState(ip.offset(f))).append(' ');
                }
                String piece = "";
                for (CityPiece p : layout) {
                    if (p.getBoundingBox().isVecInside(ip)) {
                        piece += describe(p.element()) + " " + p.rotation() + " " + p.getBoundingBox() + "; ";
                    }
                }
                com.exiledradio.wildupdatebackport.WildUpdateBackport.LOGGER.info("SELFTEST dropped {} here={} {} in {}", n, world.getBlockState(ip), around, piece);
            }
        }
        // 1.12.2's own populate (water springs' first tick) still updates blocks next to ladders whose wall 1.19's
        // block_rot took, which 1.19's world generation never does; anything more is ours.
        c.ok(drops.size() <= layout.size() / 4, "few item entities dropped while the city was built " + dropped);
        com.exiledradio.wildupdatebackport.WildUpdateBackport.LOGGER.info(
                "SELFTEST city at {}: {} pieces, box {}, portal {}, chests {}/{}, tiles {}, sculk {}, shriekers {}/{}", found, layout.size(), all,
                portal, cityChests, chests, tiles, sculk, summoners, shriekers);

        // The beard: where it carves past the pieces (beard_box: below minus squeeze(1)), no rock is left. 1.12.2's
        // carve leaves none. 1.18 terrain keeps aquifer barriers and the like there, and dripstone grows into it
        // afterwards, as 1.19 does: at the same blocks around the player's city on seed 852203380978249405, vanilla
        // 1.19.2's own world has 327 rock in 28,863 (1.1%), ours 460 (1.6%).
        int carved = 0, rock = 0;
        Map<String, Integer> rocks = new LinkedHashMap<String, Integer>();
        // The carved blocks, for tools/deepdark/census.py to look up in another world (vanilla's).
        java.io.PrintWriter carvedOut = new java.io.PrintWriter(new File("beard-carved.txt"), "UTF-8");
        for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(all.minX - 12, all.minY - 12, all.minZ - 12),
                new BlockPos(all.maxX + 12, all.maxY + 12, all.maxZ + 12))) {
            if ((p.getX() + p.getZ()) % 3 != 0) {
                continue;
            }
            boolean inPiece = false;
            for (CityPiece piece : layout) {
                if (piece.getBoundingBox().isVecInside(p)) {
                    inPiece = true;
                    break;
                }
            }
            if (inPiece || CityBeard.density(layout, p.getX(), p.getY(), p.getZ()) >= -(0.5 - 1.0 / 24.0)) {
                continue;
            }
            carved++;
            if (carvedOut != null) {
                carvedOut.println(p.getX() + " " + p.getY() + " " + p.getZ());
            }
            IBlockState s = world.getBlockState(p);
            String n = String.valueOf(s.getBlock().getRegistryName());
            if (s.isFullCube() && !n.contains("sculk") && !n.contains("ore") && !n.contains("dripstone")
                    && s.getMaterial() != net.minecraft.block.material.Material.WATER) {
                rock++;
                rocks.merge(n, 1, Integer::sum);
            }
        }
        carvedOut.close();
        com.exiledradio.wildupdatebackport.WildUpdateBackport.LOGGER.info("SELFTEST beard carves {} blocks past the pieces, rock {} {}",
                carved, rock, rocks);
        c.ok(carved > 100 && (modern ? rock * 25 <= carved : rock == 0), "the city's beard_box carves its cavern: " + carved
                + " blocks past the pieces, " + rock + " rock " + rocks);

        // Sculk over the floors around it: the first block under open space, in the city's area.
        int floors = 0, sculkFloors = 0;
        for (int x = all.minX; x <= all.maxX; x++) {
            for (int z = all.minZ; z <= all.maxZ; z++) {
                boolean open = false;
                for (int y = all.maxY + 12; y >= all.minY - 4; y--) {
                    IBlockState s = world.getBlockState(new BlockPos(x, y, z));
                    if (s.getMaterial() == net.minecraft.block.material.Material.AIR) {
                        open = true;
                    } else if (open && s.isFullCube()) {
                        floors++;
                        sculkFloors += s.getBlock() == SculkContent.sculkBlock() ? 1 : 0;
                        break;
                    }
                }
            }
        }
        com.exiledradio.wildupdatebackport.WildUpdateBackport.LOGGER.info("SELFTEST floors {}, sculk {} ({}%)", floors, sculkFloors,
                100 * sculkFloors / Math.max(1, floors));
        c.ok(floors > 0 && sculkFloors * 100 >= floors * 15, "sculk covers the floors around the city: " + sculkFloors + "/" + floors);

        // The deep dark: no natural spawns at the stub.
        EntityZombie zombie = new EntityZombie(world);
        BlockPos at = stub.position;
        zombie.setPosition(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D);
        LivingSpawnEvent.CheckSpawn event = new LivingSpawnEvent.CheckSpawn(zombie, world, at.getX() + 0.5F, at.getY(), at.getZ() + 0.5F, null);
        MinecraftForge.EVENT_BUS.post(event);
        if (modern) {
            c.ok(world.getChunkProvider().getPossibleCreatures(net.minecraft.entity.EnumCreatureType.MONSTER, at).isEmpty(),
                    "nothing spawns naturally in the deep dark (1.18 terrain spawns from our biome)");
        }
        c.eq(Event.Result.DENY, event.getResult(), "nothing spawns naturally in the deep dark");
        // Another mod's mob, added to every biome's list.
        List<net.minecraft.world.biome.Biome.SpawnListEntry> added = new ArrayList<net.minecraft.world.biome.Biome.SpawnListEntry>();
        added.add(new net.minecraft.world.biome.Biome.SpawnListEntry(EntityZombie.class, 100, 1, 1));
        c.ok(net.minecraftforge.event.ForgeEventFactory.getPotentialSpawns(world, net.minecraft.entity.EnumCreatureType.MONSTER, at, added) == null,
                "another mod's mob in the biome's spawn list is not offered in the deep dark");
        BlockPos corner = new BlockPos(all.minX, all.minY, all.minZ);
        c.ok(com.exiledradio.wildupdatebackport.deepdark.city.AncientCityStructure.insideCity(world, corner)
                        && net.minecraftforge.event.ForgeEventFactory.getPotentialSpawns(world, net.minecraft.entity.EnumCreatureType.MONSTER, corner, added) == null,
                "nor anywhere in the city's box (its corner; the deep dark there: " + DeepDark.at(world, corner) + ")");
        c.ok(!DeepDark.at(world, new BlockPos(at.getX(), 100, at.getZ())), "y 100 above it is not the deep dark");
        if (modern) {
            c.ok(world.getBiomeProvider() != null, "1.18 terrain reports " + DeepDark.modernBiome(world, at) + " at the stub");
        }

        // Sculk veins and patches in the deep dark around the city's chunks.
        int veins = 0, floating = 0;
        BlockPos firstFloating = null;
        for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(all.minX - 16, lo, all.minZ - 16), new BlockPos(all.maxX + 16, all.maxY, all.maxZ + 16))) {
            if (world.getBlockState(p).getBlock() == SculkContent.veinBlock()) {
                veins++;
                // Floating: no face of it rests on anything (the rock it grew on was carved away afterwards).
                int mask = com.exiledradio.wildupdatebackport.sculk.BlockSculkVein.faces(world, p);
                boolean held = false;
                for (net.minecraft.util.EnumFacing f : net.minecraft.util.EnumFacing.VALUES) {
                    if (com.exiledradio.wildupdatebackport.sculk.BlockSculkVein.has(mask, f)
                            && com.exiledradio.wildupdatebackport.sculk.BlockSculkVein.canAttachTo(world, f, p.offset(f))) {
                        held = true;
                        break;
                    }
                }
                if (!held) {
                    floating++;
                    if (firstFloating == null) {
                        firstFloating = p.toImmutable();
                    }
                }
            }
        }
        c.ok(veins > 0, "sculk veins grow in the deep dark: " + veins);
        c.ok(floating * 200 <= veins, "sculk veins rest on something: " + floating + " of " + veins + " float"
                + (firstFloating == null ? "" : " (first at " + firstFloating + ")"));
        com.exiledradio.wildupdatebackport.WildUpdateBackport.LOGGER.info("SELFTEST veins {}", veins);

        // 26.3: no liquid in the city's space (no deep dark lakes, springs or aquifer fluid, the carvers' lava below the
        // city), and no glow lichen left hanging on nothing. 1.18 terrain is vanilla's own generation (its carvers and
        // aquifers): only its count is logged.
        CityStrays strays = CityStrays.count(world, layout, all, lo, hi, "city");
        if (!modern) {
            c.eq(0, strays.sources + strays.flowing, "no liquid in the city's space (" + strays.byKind + ")");
        }
        c.ok(strays.floatingLichen * 100 <= Math.max(strays.lichen, 1), "glow lichen around the city rests on something: "
                + strays.floatingLichen + " of " + strays.lichen + " float");
    }
}
