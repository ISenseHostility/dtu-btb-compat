package dev.dragonsedge.dtubtbcompat.mixin.bond;

import dev.beyondthebond.AddonConfig;
import dev.beyondthebond.BondItems;
import dev.dragonsedge.dtubtbcompat.bond.BondReports;
import java.util.UUID;
import net.magister.bookofdragons.entity.data.DragonType;
import net.magister.liberanimalium.genetics.GeneticsNBT;
import net.magister.liberanimalium.genetics.GeneticsSpawner;
import net.magister.liberanimalium.genetics.config.SpeciesGeneticsConfig;
import net.magister.liberanimalium.genetics.config.SpeciesGeneticsConfigRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * An egg a dragon laid carries its young's genes. One from a loot table carries nothing, and Beyond
 * the Bond only fills those in for a player in creative mode, so in survival it would never hatch.
 * This gives it a wild dragon's genes when a player sets it down, the way creative mode does.
 */
@Mixin(value = BondItems.class, remap = false)
public abstract class BondItemsMixin {
    @Inject(method = "initialEgg", at = @At("RETURN"), cancellable = true)
    private static void dtuBtbCompat$fillFoundEgg(ServerLevel level, ItemStack stack, LivingEntity placer, CallbackInfoReturnable<CompoundTag> cir) {
        if (!cir.getReturnValue().isEmpty() || !(placer instanceof Player player)) return;
        for (DragonType type : DragonType.present()) {
            String species = type.getSerializedName();
            if (!stack.is(BondItems.egg(species))) continue;
            SpeciesGeneticsConfig config = SpeciesGeneticsConfigRegistry.getConfig(species);
            if (config == null) return;
            GeneticsSpawner.SpawnResult genes = new GeneticsSpawner(level.random).generateWildGenotype(config, species);
            CompoundTag egg = new CompoundTag();
            egg.putString("species", species);
            egg.putString("entity", BuiltInRegistries.ENTITY_TYPE.getKey(type.getEntityType()).toString());
            egg.putUUID("child", UUID.randomUUID());
            egg.putUUID("owner", player.getUUID());
            egg.put("genes", GeneticsNBT.save(genes.genotype, species));
            egg.put("draws", genes.paletteDraws.toNBT());
            egg.putInt("remaining", AddonConfig.get("breeding.incubation_minutes") * 1200);
            egg.putBoolean(BondReports.FOUND, true);
            cir.setReturnValue(egg);
            return;
        }
    }
}
