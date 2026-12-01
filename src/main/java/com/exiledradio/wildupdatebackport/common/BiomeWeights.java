package com.exiledradio.wildupdatebackport.common;

import com.exiledradio.wildupdatebackport.ModConfig;
import com.exiledradio.wildupdatebackport.WildUpdateBackport;

/**
 * {@code biomes.weights}: how often each of this mod's biomes generates, as {@code biome=number}. 1 is the default
 * share, 2 doubles it, 0 turns the biome off. The same setting, same shape, is in every backport that adds a biome
 * (Nether Update's nether biomes started it). Read when chunks are generated, so it changes only chunks generated
 * afterwards.
 */
public final class BiomeWeights {

    public static final String MANGROVE_SWAMP = "mangrove_swamp";

    /** The array the cached weights were read from: Forge's config sync puts a new array in the field. */
    private static String[] read;
    private static java.util.Map<String, Double> cache = new java.util.HashMap<String, Double>();

    private BiomeWeights() {
    }

    /** @return the weight for {@code name} (no namespace); 1 when it is missing or unreadable */
    public static double get(String name) {
        String[] lines = ModConfig.biomes.weights;
        synchronized (BiomeWeights.class) {
            if (lines != read) {
                read = lines;
                cache = new java.util.HashMap<String, Double>();
            }
            Double w = cache.get(name);
            if (w == null) {
                w = parse(lines, name);
                cache.put(name, w);
            }
            return w;
        }
    }

    private static double parse(String[] lines, String name) {
        double out = 1.0D;
        for (String line : lines) {
            int eq = line.indexOf('=');
            if (eq < 0) {
                continue;
            }
            String key = line.substring(0, eq).trim();
            int colon = key.indexOf(':');
            if (colon >= 0) {
                key = key.substring(colon + 1);
            }
            if (!key.equals(name)) {
                continue;
            }
            try {
                double w = Double.parseDouble(line.substring(eq + 1).trim());
                if (w >= 0.0D && !Double.isNaN(w) && !Double.isInfinite(w)) {
                    out = w;
                } else {
                    WildUpdateBackport.LOGGER.warn("biomes.weights: '{}' is not a number 0 or more", line);
                }
            } catch (NumberFormatException e) {
                WildUpdateBackport.LOGGER.warn("biomes.weights: '{}' is not 'biome=number'", line);
            }
        }
        return out;
    }

    /**
     * A "one in {@code chance}" rule under weight {@code w}: the default roll alone at 1; at less than 1 a subset of the
     * default hits ({@code u < w}); at more than 1 every default hit and more, a share of {@code w / chance} (capped at
     * all). {@code u} is an extra uniform draw in [0, 1), not read when {@code w == 1}.
     */
    public static boolean hit(boolean rolled, int chance, double w, double u) {
        if (w == 1.0D) {
            return rolled;
        }
        if (w < 1.0D) {
            return rolled && u < w;
        }
        return rolled || u < (w - 1.0D) / (chance - 1);
    }

    /** A uniform number in [0, 1) from a hash's top 53 bits. */
    public static double unit(long hash) {
        return (hash >>> 11) * 0x1.0p-53;
    }
}
