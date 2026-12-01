package com.exiledradio.wildupdatebackport.asm;

import com.exiledradio.backportcore.asm.AsmUtil;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * This mod's own small coremod: the bytecode patches 1.19's behavior needs where 1.12.2 has no hook. One
 * transformer per patch group, each patch documented in {@code docs/PATCHES.md}. No MixinBooter.
 *
 * <p>Named in the jar's manifest ({@code FMLCorePlugin}, with {@code FMLCorePluginContainsFMLMod}) and, in the dev
 * environment, by {@code -Dfml.coreMods.load} ({@code build.gradle}). Sorting index above 1000, so every class reaches
 * the transformers with SRG member names in a real instance (MCP names in dev); each transformer matches both.
 *
 * <p>Transformers only rewrite bytecode and name hook classes as strings: nothing here loads a Minecraft class or a
 * class of the mod itself. A stream adding patches adds its transformer to {@link #getASMTransformerClass}. The
 * helpers they share are Backport Core's {@link AsmUtil} (Core 1.6.0).
 */
@IFMLLoadingPlugin.Name("Wild Update Backport Core")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.TransformerExclusions("com.exiledradio.wildupdatebackport.asm.")
@IFMLLoadingPlugin.SortingIndex(1001)
public final class WildUpdateCore implements IFMLLoadingPlugin {

    public static final Logger LOG = LogManager.getLogger("Wild Update Backport Core");

    @Override
    public String[] getASMTransformerClass() {
        // AsmUtil.RESOURCE is a constant, so this loads nothing. With an older Core (or none) no transformer is
        // registered, and FML reaches its missing-dependency screen instead of failing on the first patched class.
        if (WildUpdateCore.class.getClassLoader().getResource(AsmUtil.RESOURCE) == null) {
            LOG.error("Backport Core 1.6.0 or later is not on the class path: no patch registered.");
            return new String[0];
        }
        return new String[] {
                ChangesTransformer.class.getName(),
                SwampTransformer.class.getName(),
                ShadersTransformer.class.getName(),
                RulesTransformer.class.getName(),
                DeepDarkTransformer.class.getName(),
        };
    }

    @Nullable
    @Override
    public String getModContainerClass() {
        return null;
    }

    @Nullable
    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Nullable
    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
