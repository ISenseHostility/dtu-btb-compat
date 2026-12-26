package dev.dragonsedge.dtubtbcompat.mixin.lair;

import dev.dragonsedge.dtubtbcompat.DtuBtbCompat;
import dev.dragonsedge.dtubtbcompat.lair.TemplateSizes;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StructureTemplateManager.class)
public abstract class StructureTemplateManagerMixin implements TemplateSizes {
    @Shadow private ResourceManager resourceManager;

    @Unique private static final FileToIdConverter dtuBtbCompat$FILES = new FileToIdConverter("structures", ".nbt");
    @Unique private final Map<ResourceLocation, Optional<StructureTemplate>> dtuBtbCompat$sizes = new ConcurrentHashMap<>();

    @Override
    public StructureTemplate dtuBtbCompat$sizeOnly(ResourceLocation id) {
        if (!id.getNamespace().equals(NAMESPACE)) return null;
        return this.dtuBtbCompat$sizes.computeIfAbsent(id, this::dtuBtbCompat$readSize).orElse(null);
    }

    @Override
    public void dtuBtbCompat$readAhead() {
        dtuBtbCompat$FILES.listMatchingResources(this.resourceManager).keySet().stream()
                .map(dtuBtbCompat$FILES::fileToId).forEach(this::dtuBtbCompat$sizeOnly);
    }

    @Unique
    private Optional<StructureTemplate> dtuBtbCompat$readSize(ResourceLocation id) {
        Optional<Resource> file = this.resourceManager.getResource(dtuBtbCompat$FILES.idToFile(id));
        if (file.isEmpty()) return Optional.empty();
        try (InputStream in = file.get().open()) {
            Vec3i size = TemplateSizes.sizeIfLargeAndPlain(in);
            if (size == null) return Optional.empty();
            StructureTemplate sizeOnly = new StructureTemplate();
            ((StructureTemplateAccess) sizeOnly).dtuBtbCompat$setSize(size);
            return Optional.of(sizeOnly);
        } catch (IOException | RuntimeException e) {
            DtuBtbCompat.LOGGER.warn("Could not read the size of structure {}, so it is loaded as usual", id, e);
            return Optional.empty();
        }
    }

    @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
    private void dtuBtbCompat$forgetSizes(ResourceManager manager, CallbackInfo ci) {
        this.dtuBtbCompat$sizes.clear();
    }
}
