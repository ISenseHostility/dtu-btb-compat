package dev.dragonsedge.dtubtbcompat.mixin.loot;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import dev.dragonsedge.dtubtbcompat.loot.LootRepairs;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Repairs Draggle-Tail Utils' loot tables after the game has read the files and before it parses them. */
@Mixin(SimpleJsonResourceReloadListener.class)
public abstract class LootFilesMixin {
    @Inject(method = "scanDirectory", at = @At("TAIL"))
    private static void dtuBtbCompat$repairLoot(ResourceManager manager, String directory, Gson gson, Map<ResourceLocation, JsonElement> files, CallbackInfo callback) {
        if (directory.equals("loot_tables")) LootRepairs.repair(files);
    }
}
