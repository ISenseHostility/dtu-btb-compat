package dev.dragonsedge.dtubtbcompat.mixin.lair;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.DataFixer;
import dev.dragonsedge.dtubtbcompat.ConflictCheck;
import dev.dragonsedge.dtubtbcompat.lair.TemplateSizes;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.datafix.DataFixTypes;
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

    @Unique private static final FileToIdConverter dtuBtbCompat$FILES = new FileToIdConverter("structure", ".nbt");
    @Unique private final Map<ResourceLocation, Optional<StructureTemplate>> dtuBtbCompat$sizes = new ConcurrentHashMap<>();
    @Unique private final Map<ResourceLocation, Object> dtuBtbCompat$locks = new ConcurrentHashMap<>();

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
            ConflictCheck.LOGGER.warn("Could not read the size of structure {}, so it is loaded as usual", id, e);
            return Optional.empty();
        }
    }

    @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
    private void dtuBtbCompat$forgetSizes(ResourceManager manager, CallbackInfo ci) {
        this.dtuBtbCompat$sizes.clear();
    }

    /** Several chunks of one lair generate at the same time. Only the first loads it, and the others wait for that. */
    @WrapMethod(method = "get")
    private Optional<StructureTemplate> dtuBtbCompat$loadOnce(ResourceLocation id, Operation<Optional<StructureTemplate>> original) {
        if (!id.getNamespace().equals(NAMESPACE)) return original.call(id);
        synchronized (this.dtuBtbCompat$locks.computeIfAbsent(id, i -> new Object())) {
            return original.call(id);
        }
    }

    /**
     * A template from an older Minecraft is converted when it is loaded. Only its block types, block
     * entities and entities can change, but the converter walks through every block, which takes
     * longer than everything else for a lair. So blocks that are just a position and a number are
     * kept aside while the rest is converted. Their order does not matter: the game sorts them.
     */
    @WrapOperation(method = "readStructure(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/datafix/DataFixTypes;updateToCurrentVersion(Lcom/mojang/datafixers/DataFixer;Lnet/minecraft/nbt/CompoundTag;I)Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag dtuBtbCompat$convertLess(DataFixTypes type, DataFixer fixer, CompoundTag template, int version, Operation<CompoundTag> original) {
        ListTag blocks = template.getList("blocks", Tag.TAG_COMPOUND);
        if (blocks.size() < LARGE) return original.call(type, fixer, template, version);
        ListTag withData = new ListTag();
        ListTag plain = new ListTag();
        for (Tag block : blocks) {
            (((CompoundTag) block).contains("nbt") ? withData : plain).add(block);
        }
        template.put("blocks", withData);
        CompoundTag converted = original.call(type, fixer, template, version);
        ListTag all = converted.getList("blocks", Tag.TAG_COMPOUND);
        all.addAll(plain);
        converted.put("blocks", all);
        return converted;
    }
}
