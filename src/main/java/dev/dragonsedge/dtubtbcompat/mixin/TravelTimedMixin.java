package dev.dragonsedge.dtubtbcompat.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.beyondthebond.RideControl;
import dev.dragonsedge.dtubtbcompat.ConflictCheck;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.magister.liberanimalium.chassis.FaunaBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Beyond the Bond's flight check, as a {@code @ModifyExpressionValue} in place of its
 * {@code @Redirect}. It gets the value after Draggle-Tail Utils' redirect, so both apply: the QTE
 * is off while the dragon is caught in a net with a rider (Draggle-Tail Utils) and while Beyond
 * the Bond's own flight QTE runs. Only applied when ConflictCheck finds the conflict.
 */
@Mixin(value = FaunaBase.class, remap = false)
public abstract class TravelTimedMixin {
    @ModifyExpressionValue(method = "travelTimed", at = @At(value = "INVOKE", target = ConflictCheck.QTE_CALL))
    private boolean dtuBtbCompat$keepFlying(boolean qteActive) {
        return qteActive && !((Object) this instanceof DragonBase dragon && ((RideControl) dragon).btb$flightQte());
    }
}
