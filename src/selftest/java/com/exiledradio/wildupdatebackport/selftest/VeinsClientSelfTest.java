package com.exiledradio.wildupdatebackport.selftest;

import com.exiledradio.wildupdatebackport.WildUpdateBackport;
import com.exiledradio.wildupdatebackport.sculk.BlockSculkVein;
import com.exiledradio.wildupdatebackport.sculk.SculkContent;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sculk veins a catalyst grows from kills, as a client sees them: one patch in the player's view (veins reach the client
 * as block changes plus tile entity packets) and one out of it (they reach the client in chunk data when the player
 * goes there). Every vein must have the server's faces on the client, and draw two quads per face (1.19's plane, both
 * sides), never the faceless six-face model. Screenshots: {@code screenshots/wu_veins_<near|far>.png}.
 *
 * <pre>    ./gradlew runClient -Pclienttest=veins</pre>
 */
public final class VeinsClientSelfTest {

    private static final String WORLD = "wu_veins_selftest";
    private static final int R = 7;

    private final List<String> failures = new ArrayList<String>();
    private int passed;
    private int state;
    private int wait;
    private int idle;
    private String shot;
    private BlockPos near;
    private BlockPos far;
    private final Map<BlockPos, Integer> serverFaces = new HashMap<BlockPos, Integer>();
    private volatile boolean gathered;

    public static void start() {
        MinecraftForge.EVENT_BUS.register(new VeinsClientSelfTest());
        WildUpdateBackport.LOGGER.info("CLIENT SELFTEST veins requested");
    }

    @SubscribeEvent
    public void render(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END || this.shot == null) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        String name = "wu_veins_" + this.shot + ".png";
        this.shot = null;
        ScreenShotHelper.saveScreenshot(mc.gameDir, name, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        WildUpdateBackport.LOGGER.info("CLIENT SELFTEST screenshot {}", name);
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || this.state == 99) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (this.wait > 0) {
            this.wait--;
            return;
        }
        try {
            step(mc);
        } catch (Throwable t) {
            WildUpdateBackport.LOGGER.error("CLIENT SELFTEST threw", t);
            fail("threw " + t);
            finish(mc);
        }
    }

    private void step(Minecraft mc) {
        switch (this.state) {
            case 0:
                // Any first screen (Core's onboarding included) is left after a while: the world is opened over it.
                if (!(mc.currentScreen instanceof GuiMainMenu) && ++this.idle < 400) {
                    return;
                }
                mc.gameSettings.pauseOnLostFocus = false;
                // A small view, so the far patch grows in chunks the client does not have.
                mc.gameSettings.renderDistanceChunks = 3;
                this.wait = 40;
                this.state = 1;
                return;
            case 1:
                mc.getSaveLoader().deleteWorldDirectory(WORLD);
                mc.launchIntegratedServer(WORLD, WORLD, new WorldSettings(1719L, GameType.CREATIVE, false, false, WorldType.FLAT));
                this.state = 2;
                return;
            case 2: {
                if (mc.world == null || mc.player == null || mc.getIntegratedServer() == null) {
                    return;
                }
                IntegratedServer server = mc.getIntegratedServer();
                server.addScheduledTask(() -> {
                    WorldServer w = server.worlds[0];
                    w.getWorldInfo().setDifficulty(EnumDifficulty.EASY);
                    w.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
                    w.getGameRules().setOrCreateGameRule("doMobSpawning", "false");
                    w.setWorldTime(6000L);
                    BlockPos sp = w.getSpawnPoint();
                    BlockPos n = w.getTopSolidOrLiquidBlock(sp.add(4, 0, 4));
                    BlockPos f = w.getTopSolidOrLiquidBlock(sp.add(100, 0, 4));
                    for (BlockPos c : new BlockPos[]{n, f}) {
                        w.getChunk(c);
                        for (int dx = -2; dx <= 2; dx++) {
                            for (int dz = -2; dz <= 2; dz++) {
                                w.setBlockState(c.add(dx, -1, dz), SculkContent.sculkBlock().getDefaultState());
                            }
                        }
                        w.setBlockState(c.down(), SculkContent.catalystBlock().getDefaultState());
                    }
                    EntityPlayerMP p = server.getPlayerList().getPlayers().get(0);
                    p.capabilities.isFlying = true;
                    p.sendPlayerAbilities();
                    p.connection.setPlayerLocation(n.getX() - 5.5D, n.getY() + 3.0D, n.getZ() + 0.5D, -90.0F, 35.0F);
                    this.near = n;
                    this.far = f;
                });
                this.wait = 60;
                this.state = 3;
                return;
            }
            case 3: {
                // Kills next to both catalysts (now ticking), by the player: each zombie's 5 experience is a charge.
                IntegratedServer server = mc.getIntegratedServer();
                server.addScheduledTask(() -> {
                    WorldServer w = server.worlds[0];
                    EntityPlayerMP p = server.getPlayerList().getPlayers().get(0);
                    for (BlockPos c : new BlockPos[]{this.near, this.far}) {
                        for (int i = 0; i < 8; i++) {
                            EntityZombie z = new EntityZombie(w);
                            z.setPosition(c.getX() + 0.5D + (i % 3) - 1, c.getY(), c.getZ() + 0.5D + (i / 3) - 1);
                            w.spawnEntity(z);
                            z.attackEntityFrom(DamageSource.causePlayerDamage(p), 1000.0F);
                        }
                    }
                });
                this.wait = 600;
                this.state = 4;
                return;
            }
            case 4:
                gather(mc, this.near);
                this.state = 5;
                return;
            case 5:
                if (!this.gathered) {
                    return;
                }
                compare(mc, this.near, "near");
                this.shot = "near";
                this.wait = 5;
                this.state = 6;
                return;
            case 6: {
                IntegratedServer server = mc.getIntegratedServer();
                BlockPos f = this.far;
                server.addScheduledTask(() -> {
                    EntityPlayerMP p = server.getPlayerList().getPlayers().get(0);
                    p.connection.setPlayerLocation(f.getX() - 5.5D, f.getY() + 3.0D, f.getZ() + 0.5D, -90.0F, 35.0F);
                });
                this.wait = 200;
                this.state = 7;
                return;
            }
            case 7:
                gather(mc, this.far);
                this.state = 8;
                return;
            case 8:
                if (!this.gathered) {
                    return;
                }
                compare(mc, this.far, "far");
                this.shot = "far";
                this.wait = 5;
                this.state = 9;
                return;
            default:
                finish(mc);
        }
    }

    /** The server's veins and faces around a patch, read on the server thread. */
    private void gather(Minecraft mc, BlockPos center) {
        this.gathered = false;
        this.serverFaces.clear();
        IntegratedServer server = mc.getIntegratedServer();
        server.addScheduledTask(() -> {
            WorldServer w = server.worlds[0];
            for (BlockPos p : BlockPos.getAllInBox(center.add(-R, -3, -R), center.add(R, 3, R))) {
                if (BlockSculkVein.isVein(w.getBlockState(p))) {
                    this.serverFaces.put(p.toImmutable(), BlockSculkVein.faces(w, p));
                }
            }
            this.gathered = true;
        });
    }

    private void compare(Minecraft mc, BlockPos center, String where) {
        int veins = this.serverFaces.size();
        WildUpdateBackport.LOGGER.info("CLIENT SELFTEST {} patch: {} veins on the server", where, veins);
        ok(veins > 0, where + ": the catalyst grew veins");
        int wrong = 0;
        int cubes = 0;
        for (Map.Entry<BlockPos, Integer> e : this.serverFaces.entrySet()) {
            BlockPos p = e.getKey();
            int server = e.getValue();
            IBlockState s = mc.world.getBlockState(p);
            int client = BlockSculkVein.faces(mc.world, p);
            if (!BlockSculkVein.isVein(s) || client != server) {
                if (wrong++ < 5) {
                    fail(where + ": vein at " + p + " has faces " + server + " on the server, " + client + " on the client (" + s + ")");
                }
                continue;
            }
            IBlockState actual = s.getActualState(mc.world, p);
            IBakedModel model = mc.getBlockRendererDispatcher().getModelForState(actual);
            int quads = model.getQuads(actual, null, 0L).size();
            if (server == 0 || quads != 2 * Integer.bitCount(server)) {
                if (cubes++ < 5) {
                    fail(where + ": vein at " + p + " (faces " + server + ") draws " + quads + " quads");
                }
            }
        }
        ok(wrong == 0, where + ": every vein has the server's faces on the client (" + wrong + " wrong)");
        ok(cubes == 0, where + ": every vein draws its faces only (" + cubes + " wrong)");
        ok(!this.serverFaces.containsValue(0), where + ": no vein on the server is faceless");
    }

    private void ok(boolean condition, String what) {
        if (condition) {
            this.passed++;
        } else {
            fail(what);
        }
    }

    private void fail(String what) {
        this.failures.add(what);
        WildUpdateBackport.LOGGER.error("CLIENT SELFTEST FAIL {}", what);
    }

    private void finish(Minecraft mc) {
        this.state = 99;
        WildUpdateBackport.LOGGER.info("CLIENT SELFTEST DONE pass={} fail={}", this.passed, this.failures.size());
        try {
            PrintWriter out = new PrintWriter(new File(mc.gameDir, "selftest-client-report.txt"), "UTF-8");
            out.println("pass=" + this.passed + " fail=" + this.failures.size());
            for (String f : this.failures) {
                out.println(f);
            }
            out.close();
        } catch (Exception ignored) {
        }
        mc.shutdown();
    }
}
