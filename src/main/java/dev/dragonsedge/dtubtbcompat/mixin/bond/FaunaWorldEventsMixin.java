package dev.dragonsedge.dtubtbcompat.mixin.bond;

import dev.dragonsedge.dtubtbcompat.bond.BondReports;
import java.util.UUID;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.magister.liberanimalium.chassis.FaunaBase;
import net.magister.liberanimalium.event.FaunaWorldEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** An animal a player brought on a lead, or tied up nearby, that the dragon caught and ate. */
@Mixin(value = FaunaWorldEvents.class, remap = false)
public abstract class FaunaWorldEventsMixin {
    @Inject(method = "provided", at = @At("HEAD"))
    private static void dtuBtbCompat$report(ServerLevel level, FaunaBase killer, UUID provider, CallbackInfo ci) {
        if (killer instanceof DragonBase dragon && level.getPlayerByUUID(provider) instanceof ServerPlayer player) {
            BondReports.activity(player, dragon, "live_prey");
        }
    }
}
