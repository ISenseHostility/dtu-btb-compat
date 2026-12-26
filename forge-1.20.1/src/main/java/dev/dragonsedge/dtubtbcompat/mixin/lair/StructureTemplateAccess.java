package dev.dragonsedge.dtubtbcompat.mixin.lair;

import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(StructureTemplate.class)
public interface StructureTemplateAccess {
    @Accessor("size")
    void dtuBtbCompat$setSize(Vec3i size);
}
