package dev.dragonsedge.dtubtbcompat.mixin.bond;

import dev.beyondthebond.StatTraining;
import dev.dragonsedge.dtubtbcompat.bond.ProwessLessons;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every lesson starts with a message of its own, "start.prw" for Prowess. */
@Mixin(value = StatTraining.class, remap = false)
public abstract class StatTrainingMixin {
    @Inject(method = "say", at = @At("HEAD"))
    private static void dtuBtbCompat$noteLesson(ServerPlayer player, DragonBase dragon, String key, Object[] args, CallbackInfo ci) {
        if (key.startsWith("start.")) ProwessLessons.started(dragon, key);
    }
}
