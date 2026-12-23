package dev.dragonsedge.dtubtbcompat.mixin.lair;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.util.Either;
import dev.dragonsedge.dtubtbcompat.lair.TemplateSizes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Answers how large a lair is and which jigsaw blocks it has without loading it. Placing it still loads it. */
@Mixin(SinglePoolElement.class)
public abstract class SinglePoolElementMixin {
    @Shadow @Final protected Either<ResourceLocation, StructureTemplate> template;

    @WrapOperation(method = {"getSize", "getBoundingBox", "getShuffledJigsawBlocks"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/pools/SinglePoolElement;getTemplate(Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;)Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;"))
    private StructureTemplate dtuBtbCompat$sizeOnly(SinglePoolElement self, StructureTemplateManager manager, Operation<StructureTemplate> original) {
        StructureTemplate sizeOnly = this.template.left().map(((TemplateSizes) manager)::dtuBtbCompat$sizeOnly).orElse(null);
        return sizeOnly != null ? sizeOnly : original.call(self, manager);
    }
}
