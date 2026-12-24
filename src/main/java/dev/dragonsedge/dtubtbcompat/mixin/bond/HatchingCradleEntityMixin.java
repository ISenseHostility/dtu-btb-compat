package dev.dragonsedge.dtubtbcompat.mixin.bond;

import dev.beyondthebond.HatchingCradleEntity;
import dev.dragonsedge.dtubtbcompat.bond.BondReports;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The hatchling is the only entity the egg adds to the world. */
@Mixin(value = HatchingCradleEntity.class, remap = false)
public abstract class HatchingCradleEntityMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean dtuBtbCompat$report(ServerLevel server, Entity child, Operation<Boolean> original,
                                               Level level, BlockPos pos, BlockState state, HatchingCradleEntity nest) {
        boolean added = original.call(server, child);
        if (added && child instanceof DragonBase dragon) BondReports.hatch(dragon, nest.egg());
        return added;
    }
}
