package dev.dragonsedge.dtubtbcompat.mixin.bond;

import dev.beyondthebond.TrainingSession;
import dev.dragonsedge.dtubtbcompat.bond.BondReports;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.UUID;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The obedience lesson notes the "training" activity only once its last step is done. */
@Mixin(value = TrainingSession.class, remap = false)
public abstract class TrainingSessionMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Ldev/beyondthebond/Behavior;discover(Lnet/magister/bookofdragons/entity/base/dragon/DragonBase;Ljava/util/UUID;Ljava/lang/String;Ljava/lang/String;)V"))
    private static void dtuBtbCompat$report(DragonBase dragon, UUID who, String group, String key, Operation<Void> original, ServerPlayer player) {
        original.call(dragon, who, group, key);
        BondReports.lesson(player, dragon);
    }
}
