package dev.dragonsedge.dtubtbcompat.mixin.lair;

import com.mojang.datafixers.util.Either;
import dev.dragonsedge.dtubtbcompat.lair.TemplateSizes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Answers how large a lair is and which jigsaw blocks it has without loading it. Placing it still loads it.
 * These are plain injections rather than redirects, so that other mods can change the same methods.
 */
@Mixin(SinglePoolElement.class)
public abstract class SinglePoolElementMixin {
    @Shadow @Final protected Either<ResourceLocation, StructureTemplate> template;

    @Unique
    private StructureTemplate dtuBtbCompat$sizeOnly(StructureTemplateManager manager) {
        return this.template.left().map(((TemplateSizes) manager)::dtuBtbCompat$sizeOnly).orElse(null);
    }

    @Inject(method = "getSize", at = @At("HEAD"), cancellable = true)
    private void dtuBtbCompat$size(StructureTemplateManager manager, Rotation rotation, CallbackInfoReturnable<Vec3i> cir) {
        StructureTemplate sizeOnly = this.dtuBtbCompat$sizeOnly(manager);
        if (sizeOnly != null) cir.setReturnValue(sizeOnly.getSize(rotation));
    }

    @Inject(method = "getBoundingBox", at = @At("HEAD"), cancellable = true)
    private void dtuBtbCompat$box(StructureTemplateManager manager, BlockPos pos, Rotation rotation, CallbackInfoReturnable<BoundingBox> cir) {
        StructureTemplate sizeOnly = this.dtuBtbCompat$sizeOnly(manager);
        if (sizeOnly != null) cir.setReturnValue(sizeOnly.getBoundingBox(new StructurePlaceSettings().setRotation(rotation), pos));
    }

    /** Only templates without jigsaw blocks have a size-only stand-in, so the list is empty. */
    @Inject(method = "getShuffledJigsawBlocks", at = @At("HEAD"), cancellable = true)
    private void dtuBtbCompat$noJigsaws(StructureTemplateManager manager, BlockPos pos, Rotation rotation, RandomSource random,
                                        CallbackInfoReturnable<List<StructureTemplate.StructureBlockInfo>> cir) {
        if (this.dtuBtbCompat$sizeOnly(manager) != null) cir.setReturnValue(new ArrayList<>());
    }
}
