package dev.dragonsedge.dtubtbcompat.mixin.bond;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beyondthebond.DragonActivities;
import dev.dragonsedge.dtubtbcompat.bond.BondReports;
import java.util.UUID;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DragonActivities.class, remap = false)
public abstract class DragonActivitiesMixin {
    /** Every finished game, bath, flight and rest together goes through this one method. */
    @Inject(method = "reward", at = @At("HEAD"))
    private static void dtuBtbCompat$report(DragonBase dragon, ServerPlayer player, String activity, float base, CallbackInfo ci) {
        BondReports.activity(player, dragon, activity);
    }

    /** Barrel rolls are counted on their own, and noted once a minute at most. */
    @WrapOperation(method = "acrobatics", at = @At(value = "INVOKE",
            target = "Ldev/beyondthebond/Behavior;discover(Lnet/magister/bookofdragons/entity/base/dragon/DragonBase;Ljava/util/UUID;Ljava/lang/String;Ljava/lang/String;)V"))
    private static void dtuBtbCompat$reportRoll(DragonBase dragon, UUID who, String group, String key, Operation<Void> original, DragonBase self, ServerPlayer player) {
        original.call(dragon, who, group, key);
        BondReports.activity(player, dragon, key);
    }
}
