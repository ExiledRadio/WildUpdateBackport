package com.exiledradio.wildupdatebackport.selftest;

import com.exiledradio.wildupdatebackport.common.Content;
import com.exiledradio.wildupdatebackport.music.BiomeMusic;

import net.minecraft.init.Biomes;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** 1.19's biome music (22w16a): the swamps' and the deep dark's tracks and the rule that picks them. */
public final class MusicSelfTest implements SelfTest {

    @Override
    public String name() {
        return "music";
    }

    @Override
    public void run(Check c) throws Exception {
        c.ok(ForgeRegistries.SOUND_EVENTS.getValue(Content.id("music.overworld.swamp")) == BiomeMusic.SWAMP, "music.overworld.swamp is registered");
        c.ok(ForgeRegistries.SOUND_EVENTS.getValue(Content.id("music.overworld.deep_dark")) == BiomeMusic.DEEP_DARK, "music.overworld.deep_dark is registered");

        // sounds.json: 1.19.4's lists, and every file in the jar.
        com.google.gson.JsonObject sounds;
        try (InputStream in = MusicSelfTest.class.getResourceAsStream("/assets/wildupdatebackport/sounds.json")) {
            sounds = new com.google.gson.JsonParser().parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        String[][] want = {
                {"music.overworld.swamp", "music/game/swamp/aerie", "0.4"},
                {"music.overworld.swamp", "music/game/swamp/firebugs", "0.4"},
                {"music.overworld.swamp", "music/game/swamp/labyrinthine", "0.4"},
                {"music.overworld.deep_dark", "music/game/ancestry", "1.0"}};
        for (String[] w : want) {
            boolean found = false;
            for (com.google.gson.JsonElement e : sounds.getAsJsonObject(w[0]).getAsJsonArray("sounds")) {
                com.google.gson.JsonObject o = e.getAsJsonObject();
                if (o.get("name").getAsString().equals("wildupdatebackport:" + w[1])) {
                    found = o.get("stream").getAsBoolean()
                            && Math.abs((o.has("volume") ? o.get("volume").getAsFloat() : 1.0F) - Float.parseFloat(w[2])) < 1e-6
                            && !o.has("weight");
                }
            }
            c.ok(found, w[0] + " streams " + w[1] + " at volume " + w[2]);
            c.ok(soundListed("wildupdatebackport/" + w[1] + ".ogg"), w[1] + ".ogg is one Core downloads");
        }
        c.eq(3, sounds.getAsJsonObject("music.overworld.swamp").getAsJsonArray("sounds").size(), "the swamp has 1.19's three tracks");
        c.eq(1, sounds.getAsJsonObject("music.overworld.deep_dark").getAsJsonArray("sounds").size(), "the deep dark has Ancestry alone");

        // Where.
        c.eq(BiomeMusic.Region.SWAMP, BiomeMusic.of(Biomes.SWAMPLAND), "swamps play the swamp music");
        c.eq(BiomeMusic.Region.SWAMP, BiomeMusic.of(Biomes.MUTATED_SWAMPLAND), "and swamp hills (1.18 made them swamps)");
        Biome mangrove = ForgeRegistries.BIOMES.getValue(Content.id("mangrove_swamp"));
        if (mangrove != null) {
            c.eq(BiomeMusic.Region.SWAMP, BiomeMusic.of(mangrove), "and mangrove swamps");
        }
        Biome deepDark = ForgeRegistries.BIOMES.getValue(Content.id("deep_dark"));
        if (deepDark != null) {
            c.eq(BiomeMusic.Region.DEEP_DARK, BiomeMusic.of(deepDark), "the deep dark plays Ancestry");
        }
        c.eq(BiomeMusic.Region.NONE, BiomeMusic.of(Biomes.PLAINS), "plains play the game music");
        if (BiomeMusic.modernIds()) {
            c.eq(BiomeMusic.Region.DEEP_DARK, BiomeMusic.ofModern(62), "Caves & Cliffs' 1.18 deep dark id plays Ancestry");
            c.eq(BiomeMusic.Region.SWAMP, BiomeMusic.ofModern(61), "and its mangrove swamp id the swamp music");
            c.eq(BiomeMusic.Region.SWAMP, BiomeMusic.ofModern(6), "and its swamp id");
        }

        // The rule: 1.19's createGameMusic, only where the game music would play.
        SoundEvent game = SoundEvents.MUSIC_GAME;
        SoundEvent under = new SoundEvent(new net.minecraft.util.ResourceLocation("selftest", "under_water"));
        BiomeMusic.Choice swamp = BiomeMusic.choose(true, game, true, under, BiomeMusic.Region.SWAMP, false);
        c.ok(swamp != null && swamp.event == BiomeMusic.SWAMP, "in a swamp the swamp music is chosen");
        c.ok(swamp != null && swamp.minDelay == 12000 && swamp.maxDelay == 24000 && !swamp.replaceCurrent,
                "10 to 20 minutes apart, never cutting another track off: " + swamp);
        BiomeMusic.Choice dark = BiomeMusic.choose(true, game, true, under, BiomeMusic.Region.DEEP_DARK, false);
        c.ok(dark != null && dark.event == BiomeMusic.DEEP_DARK, "in the deep dark, Ancestry");
        c.ok(BiomeMusic.choose(false, SoundEvents.MUSIC_CREATIVE, true, under, BiomeMusic.Region.SWAMP, false) == null,
                "creative flying keeps the creative music (it comes first in 1.19)");
        c.ok(BiomeMusic.choose(false, SoundEvents.MUSIC_NETHER, true, under, BiomeMusic.Region.SWAMP, false) == null, "the nether keeps its own");
        c.ok(BiomeMusic.choose(true, under, true, under, BiomeMusic.Region.SWAMP, false) == null, "the underwater music stays");
        c.ok(BiomeMusic.choose(true, game, true, under, BiomeMusic.Region.NONE, false) == null, "elsewhere nothing changes");
        BiomeMusic.Choice leaving = BiomeMusic.choose(true, game, true, under, BiomeMusic.Region.NONE, true);
        c.ok(leaving != null && leaving.event == game && !leaving.replaceCurrent, "walking out lets the swamp's track finish");
    }

    /** @return whether Backport Core downloads this file from Mojang ({@code namespace/path under sounds/}); it is in no jar since Core 1.9.1 */
    private static boolean soundListed(String file) {
        try (java.io.InputStream in = net.minecraftforge.fml.common.Loader.class.getClassLoader().getResourceAsStream("backportcore/mojang_sounds.txt")) {
            for (String line : org.apache.commons.io.IOUtils.readLines(in, java.nio.charset.StandardCharsets.UTF_8)) {
                if (line.endsWith(" " + file)) {
                    return true;
                }
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        return false;
    }
}
