package dev.dragonsedge.dtubtbcompat.mixin.bond;

import dev.dragonsedge.dtubtbcompat.bond.ProwessLessons;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.magister.liberanimalium.chassis.component.melee.IMeleeAttackHandler;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** During a Prowess lesson, the rider's attack key bites instead of breathing. */
@Mixin(value = DragonBase.class, remap = false)
public abstract class DragonBaseMixin {
    @Inject(method = "holdTrigger", at = @At("HEAD"), cancellable = true)
    private void dtuBtbCompat$biteInProwessLesson(boolean pressed, CallbackInfo ci) {
        DragonBase dragon = (DragonBase) (Object) this;
        // Letting go always passes through, so a breath begun before the lesson still ends.
        if (!pressed || dragon.level().isClientSide() || dragon.isParalysed()) return;
        if (!(dragon.getControllingPassenger() instanceof Player) || !ProwessLessons.running(dragon)) return;
        IMeleeAttackHandler jaws = dragon.componentRegistry.get(IMeleeAttackHandler.class);
        if (jaws == null) return;
        jaws.handlePlayerAttack(true);
        ci.cancel();
    }
}
