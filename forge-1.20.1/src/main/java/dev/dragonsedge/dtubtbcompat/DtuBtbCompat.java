package dev.dragonsedge.dtubtbcompat;

import com.mojang.logging.LogUtils;
import dev.dragonsedge.dtubtbcompat.lair.TemplateSizes;
import net.minecraft.Util;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * The mod's entry point on Forge 1.20.1. The two mods run together there, so unlike the NeoForge
 * 1.21.1 version this has no crash to deal with; it only reads the dragon lairs' sizes in the background.
 */
@Mod(DtuBtbCompat.MOD_ID)
public final class DtuBtbCompat {
    public static final String MOD_ID = "dtu_btb_compat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DtuBtbCompat() {
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
            if (event.getServer().getStructureManager() instanceof TemplateSizes sizes) {
                Util.ioPool().execute(sizes::dtuBtbCompat$readAhead);
            }
        });
    }
}
