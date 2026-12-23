package dev.dragonsedge.dtubtbcompat;

import dev.dragonsedge.dtubtbcompat.bond.BondReports;
import dev.dragonsedge.dtubtbcompat.lair.TemplateSizes;
import net.minecraft.Util;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * The mod's entry point. The startup crash is dealt with before this runs, by the mixin plugin; this
 * registers the advancement trigger and reads the dragon lairs' sizes in the background.
 */
@Mod(DtuBtbCompat.MOD_ID)
public final class DtuBtbCompat {
    public static final String MOD_ID = "dtu_btb_compat";

    public DtuBtbCompat(IEventBus modBus) {
        BondReports.register(modBus);
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event -> {
            if (event.getServer().getStructureManager() instanceof TemplateSizes sizes) {
                Util.ioPool().execute(sizes::dtuBtbCompat$readAhead);
            }
        });
    }
}
