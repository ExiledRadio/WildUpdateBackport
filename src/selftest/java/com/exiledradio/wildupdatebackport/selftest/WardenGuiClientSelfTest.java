package com.exiledradio.wildupdatebackport.selftest;

import com.exiledradio.wildupdatebackport.WildUpdateBackport;
import com.exiledradio.wildupdatebackport.warden.EntityWarden;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import java.io.File;
import java.io.PrintWriter;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mobs drawn by other mods in the HUD (Damage Indicators' portrait, The One Probe, Hwyla/Jade) and by vanilla's
 * {@code GuiInventory.drawEntityOnScreen}: a creative player in a superflat world with a grass block, stone and a log in
 * the hotbar looks at a no-AI warden (then a pig, as a control), and each scene is photographed. Before the hotbar is
 * drawn the test compares every {@code GlStateManager} boolean cache with the real GL state and logs any that differ
 * (a desync is what makes a later item draw flat), plus the real lighting state the hotbar starts from.
 *
 * <p>Scenes: {@code look-warden}, {@code look-pig} (whatever HUD mods are installed draw their own view), then
 * {@code inv-<mob>}: the mob drawn with {@code drawEntityOnScreen} before the hotbar each frame, for the warden and the
 * family's other glowing or translucent mobs. Screenshots: {@code screenshots/wu_gui_<label>_<scene>.png}; the label is
 * the first line of {@code config/wardengui.txt} (default "run").
 *
 * <pre>    a test instance with a file {@code selftest-wardengui} in its game directory</pre>
 */
public final class WardenGuiClientSelfTest {

    private static final String WORLD = "wu_wardengui_selftest";
    private static final String[] INV = {"wildupdatebackport:warden", "minecraft:pig", "wildupdatebackport:allay",
            "trickytrialsbackport:creaking", "trickytrialsbackport:breeze", "trickytrialsbackport:copper_golem",
            "cavesandcliffsbackport:glow_squid"};

    private final List<String> lines = new ArrayList<String>();
    private String label = "run";
    private int state;
    private int wait;
    private int inv;
    private String shot;
    /** The mob {@code drawEntityOnScreen} draws before the hotbar, or null. */
    private EntityLivingBase guiMob;
    private String scene = "start";
    private boolean probed;

    public static void start() {
        MinecraftForge.EVENT_BUS.register(new WardenGuiClientSelfTest());
        WildUpdateBackport.LOGGER.info("CLIENT SELFTEST wardengui requested");
    }

    // --- per frame ---------------------------------------------------------------------------------------------------

    @SubscribeEvent
    public void preHud(RenderGameOverlayEvent.Pre event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL && this.guiMob != null) {
            int w = event.getResolution().getScaledWidth();
            int h = event.getResolution().getScaledHeight();
            EntityLivingBase e = this.guiMob;
            float size = Math.max(e.width, e.height);
            int scale = (int) (60.0F / Math.max(1.0F, size));
            GlStateManager.enableDepth();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            // As a mob preview does: the mob at the left, looking a bit to the right and up.
            GuiInventory.drawEntityOnScreen(w / 4, h / 2 + 50, scale, -40.0F, -10.0F, e);
            GlStateManager.disableDepth();
        }
        if (event.getType() == RenderGameOverlayEvent.ElementType.HOTBAR && !this.probed && this.shot != null) {
            this.probed = true;
            probe(this.scene + "/" + this.shot);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void render(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END || this.shot == null || !this.probed) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        String name = "wu_gui_" + this.label + "_" + this.shot + ".png";
        this.shot = null;
        this.probed = false;
        ScreenShotHelper.saveScreenshot(mc.gameDir, name, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        log("screenshot " + name);
    }

    /** Every GlStateManager boolean whose cached value is not the real GL state, and the hotbar's starting lighting. */
    private void probe(String where) {
        List<String> diffs = new ArrayList<String>();
        try {
            int active = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
            walk(GlStateManager.class, null, "GlStateManager", diffs, new IdentityHashMap<Object, Boolean>(), 0, -1);
            GL13.glActiveTexture(active);
            FloatBuffer c = BufferUtils.createFloatBuffer(16);
            GL11.glGetFloat(GL11.GL_CURRENT_COLOR, c);
            log(String.format("probe %s: real lighting=%s light0=%s light1=%s colorMaterial=%s blend=%s alpha=%s depthMask=%s color=%.2f,%.2f,%.2f,%.2f",
                    where, GL11.glIsEnabled(GL11.GL_LIGHTING), GL11.glIsEnabled(GL11.GL_LIGHT0), GL11.glIsEnabled(GL11.GL_LIGHT1),
                    GL11.glIsEnabled(GL11.GL_COLOR_MATERIAL), GL11.glIsEnabled(GL11.GL_BLEND), GL11.glIsEnabled(GL11.GL_ALPHA_TEST),
                    GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK), c.get(0), c.get(1), c.get(2), c.get(3)));
        } catch (Throwable t) {
            diffs.add("probe threw " + t);
        }
        log("probe " + where + ": " + (diffs.isEmpty() ? "no GlStateManager desync" : "DESYNC " + diffs));
    }

    /** Finds GlStateManager.BooleanState objects (by shape: an int capability and a boolean state) under a field tree. */
    private void walk(Class<?> owner, Object obj, String path, List<String> diffs, Map<Object, Boolean> seen, int depth, int unit)
            throws IllegalAccessException {
        if (depth > 4) {
            return;
        }
        for (Field f : owner.getDeclaredFields()) {
            boolean isStatic = Modifier.isStatic(f.getModifiers());
            if ((obj == null) != isStatic || f.getType().isPrimitive() || f.getType() == String.class) {
                continue;
            }
            f.setAccessible(true);
            Object v = f.get(obj);
            if (v == null || seen.containsKey(v) || !(v.getClass().getName().startsWith("net.minecraft.client.renderer.GlStateManager")
                    || v.getClass().isArray() && v.getClass().getComponentType().getName().startsWith("net.minecraft.client.renderer.GlStateManager"))) {
                continue;
            }
            seen.put(v, Boolean.TRUE);
            if (v.getClass().isArray()) {
                for (int i = 0; i < Array.getLength(v); i++) {
                    Object e = Array.get(v, i);
                    if (e != null) {
                        boolean textures = e.getClass().getSimpleName().contains("Texture") || path.contains("texture");
                        checkOrWalk(e, path + "." + f.getName() + "[" + i + "]", diffs, seen, depth, textures ? i : unit, i);
                    }
                }
            } else {
                checkOrWalk(v, path + "." + f.getName(), diffs, seen, depth, unit, -1);
            }
        }
    }

    private void checkOrWalk(Object v, String path, List<String> diffs, Map<Object, Boolean> seen, int depth, int unit, int index)
            throws IllegalAccessException {
        Field cap = null;
        Field on = null;
        for (Field f : v.getClass().getDeclaredFields()) {
            if (f.getType() == int.class && !Modifier.isStatic(f.getModifiers())) {
                cap = f;
            } else if (f.getType() == boolean.class && !Modifier.isStatic(f.getModifiers())) {
                on = f;
            }
        }
        if (cap != null && on != null && v.getClass().getDeclaredFields().length == 2) {
            cap.setAccessible(true);
            on.setAccessible(true);
            int capability = cap.getInt(v);
            boolean cached = on.getBoolean(v);
            if (capability == GL11.GL_TEXTURE_2D && unit >= 0) {
                GL13.glActiveTexture(GL13.GL_TEXTURE0 + unit);
            }
            boolean real = GL11.glIsEnabled(capability);
            if (real != cached) {
                diffs.add(path + "(0x" + Integer.toHexString(capability) + ") cached=" + cached + " real=" + real);
            }
            return;
        }
        walk(v.getClass(), v, path, diffs, seen, depth + 1, unit);
    }

    // --- per tick ----------------------------------------------------------------------------------------------------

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
            log("FAIL threw " + t);
            finish(mc);
        }
    }

    private void step(Minecraft mc) throws Exception {
        switch (this.state) {
            case 0: {
                // Any first screen (Core's onboarding included) is left after a while: the world is opened over it.
                if (!(mc.currentScreen instanceof GuiMainMenu) && ++this.inv < 400) {
                    return;
                }
                this.inv = 0;
                mc.gameSettings.pauseOnLostFocus = false;
                File cfg = new File(mc.gameDir, "config/wardengui.txt");
                if (cfg.isFile()) {
                    List<String> l = java.nio.file.Files.readAllLines(cfg.toPath());
                    if (!l.isEmpty() && !l.get(0).trim().isEmpty()) {
                        this.label = l.get(0).trim();
                    }
                }
                this.wait = 40;
                this.state = 1;
                return;
            }
            case 1:
                mc.getSaveLoader().deleteWorldDirectory(WORLD);
                WorldSettings settings = new WorldSettings(1719L, GameType.CREATIVE, false, false, WorldType.FLAT);
                settings.enableCommands();
                mc.launchIntegratedServer(WORLD, WORLD, settings);
                this.state = 2;
                return;
            case 2: {
                if (mc.world == null || mc.player == null || mc.getIntegratedServer() == null) {
                    return;
                }
                IntegratedServer server = mc.getIntegratedServer();
                server.addScheduledTask(() -> {
                    WorldServer w = server.worlds[0];
                    w.getWorldInfo().setDifficulty(EnumDifficulty.PEACEFUL);
                    w.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
                    w.getGameRules().setOrCreateGameRule("doWeatherCycle", "false");
                    w.getGameRules().setOrCreateGameRule("doMobSpawning", "false");
                    w.setWorldTime(6000L);
                    EntityPlayerMP p = server.getPlayerList().getPlayers().get(0);
                    w.getChunk(0, 0);
                    w.getChunk(0, 1);
                    int y = w.getHeight(new BlockPos(0, 0, 0)).getY();
                    log("ground at y " + y);
                    w.setSpawnPoint(new BlockPos(0, y, 0));
                    p.inventory.clear();
                    p.inventory.setInventorySlotContents(0, new ItemStack(Blocks.GRASS));
                    p.inventory.setInventorySlotContents(1, new ItemStack(Blocks.STONE));
                    p.inventory.setInventorySlotContents(2, new ItemStack(Blocks.LOG));
                    p.inventory.setInventorySlotContents(3, new ItemStack(Blocks.CHEST));
                    p.inventory.setInventorySlotContents(4, new ItemStack(Items.DIAMOND_SWORD));
                    p.inventory.currentItem = 8;
                    p.inventoryContainer.detectAndSendChanges();
                    p.connection.setPlayerLocation(0.5D, y, 0.5D, 0.0F, 0.0F);
                });
                this.wait = 100;
                this.state = 3;
                return;
            }
            case 3:
                // No mob yet: the hotbar as it should look.
                this.inv = 0;
                this.scene = "none";
                this.shot = "none";
                this.wait = 10;
                this.state = 4;
                return;
            case 4:
                // Each mob ahead in turn, looked at: the HUD mods draw their own view of it.
                if (this.inv >= INV.length) {
                    this.state = 8;
                    return;
                }
                if (!EntityList.isRegistered(new ResourceLocation(INV[this.inv]))) {
                    log("look " + INV[this.inv] + ": not registered, skipped");
                    this.inv++;
                    return;
                }
                spawnAhead(mc, INV[this.inv]);
                this.wait = 60;
                this.state = 5;
                return;
            case 5:
                log("looking at " + (mc.objectMouseOver == null ? null : mc.objectMouseOver.entityHit));
                this.scene = "look";
                this.shot = "look-" + INV[this.inv].substring(INV[this.inv].indexOf(':') + 1);
                this.inv++;
                this.wait = 10;
                this.state = 4;
                return;
            case 8:
                // Nothing ahead now: the mob previews alone.
                spawnAhead(mc, null);
                this.inv = 0;
                this.wait = 20;
                this.state = 9;
                return;
            case 9: {
                if (this.inv >= INV.length) {
                    this.guiMob = null;
                    this.state = 11;
                    return;
                }
                ResourceLocation id = new ResourceLocation(INV[this.inv]);
                Entity e = EntityList.isRegistered(id) ? EntityList.createEntityByIDFromName(id, mc.world) : null;
                if (!(e instanceof EntityLivingBase)) {
                    log("inv " + id + ": not registered, skipped");
                    this.inv++;
                    return;
                }
                e.setPosition(mc.player.posX, mc.player.posY, mc.player.posZ);
                this.guiMob = (EntityLivingBase) e;
                this.scene = "inv";
                this.wait = 20;
                this.state = 10;
                return;
            }
            case 10:
                // The preview drawn for a while (its layers animate), then photographed.
                this.guiMob.ticksExisted += 20;
                this.shot = "inv-" + INV[this.inv].substring(INV[this.inv].indexOf(':') + 1);
                this.inv++;
                this.wait = 10;
                this.state = 9;
                return;
            case 11:
                finish(mc);
                return;
            default:
        }
    }

    /** Removes the mob ahead and, unless id is null, puts a no-AI one of that type 4 blocks ahead, facing the player. */
    private void spawnAhead(Minecraft mc, String id) {
        IntegratedServer server = mc.getIntegratedServer();
        server.addScheduledTask(() -> {
            WorldServer w = server.worlds[0];
            EntityPlayerMP p = server.getPlayerList().getPlayers().get(0);
            for (Entity e : new ArrayList<Entity>(w.loadedEntityList)) {
                if (e instanceof EntityLiving) {
                    e.setDead();
                }
            }
            if (id == null) {
                return;
            }
            Entity e = EntityList.createEntityByIDFromName(new ResourceLocation(id), w);
            if (e == null) {
                log("spawn " + id + ": no such entity");
                return;
            }
            // Close enough that the targeted mob is under the crosshair: the player looks along +z, level.
            double dist = e instanceof EntityWarden ? 4.5D : 3.0D;
            e.setLocationAndAngles(p.posX, p.posY, p.posZ + dist, 180.0F, 0.0F);
            e.setRotationYawHead(180.0F);
            if (e instanceof EntityLiving) {
                ((EntityLiving) e).setNoAI(true);
                ((EntityLiving) e).enablePersistence();
                ((EntityLiving) e).renderYawOffset = 180.0F;
            }
            w.spawnEntity(e);
            // Aim at the middle of the mob.
            double dy = e.posY + e.height * 0.6D - (p.posY + p.getEyeHeight());
            float pitch = (float) -Math.toDegrees(Math.atan2(dy, dist));
            p.connection.setPlayerLocation(p.posX, p.posY, p.posZ, 0.0F, pitch);
        });
    }

    private void log(String s) {
        this.lines.add(s);
        WildUpdateBackport.LOGGER.info("CLIENT SELFTEST wardengui {}", s);
    }

    private void finish(Minecraft mc) {
        this.state = 99;
        try {
            PrintWriter out = new PrintWriter(new File(mc.gameDir, "wardengui-report-" + this.label + ".txt"), "UTF-8");
            for (String l : this.lines) {
                out.println(l);
            }
            out.close();
        } catch (Exception e) {
            WildUpdateBackport.LOGGER.error("CLIENT SELFTEST report", e);
        }
        WildUpdateBackport.LOGGER.info("CLIENT SELFTEST DONE wardengui");
        mc.shutdown();
    }
}
