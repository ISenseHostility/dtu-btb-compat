package dev.dragonsedge.dtubtbcompat.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.dragonsedge.dtubtbcompat.DtuBtbCompat;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Some of Draggle-Tail Utils' loot tables do not load: they name an item that does not exist, and the
 * game drops a whole table for one mistake. This corrects what was read from the files before the game
 * parses it. A table that is already right, such as one a datapack replaced, stays as it is.
 */
public final class LootRepairs {
    private static final String NAMESPACE = "draggletailutils";

    private LootRepairs() {}

    public static void repair(Map<ResourceLocation, JsonElement> tables) {
        int repaired = 0;
        for (Map.Entry<ResourceLocation, JsonElement> table : tables.entrySet()) {
            if (table.getKey().getNamespace().equals(NAMESPACE) && repair(table.getValue())) repaired++;
        }
        if (repaired > 0) DtuBtbCompat.LOGGER.info("Repaired {} of Draggle-Tail Utils' loot tables that would not have loaded", repaired);
    }

    private static boolean repair(JsonElement json) {
        boolean changed = false;
        if (json instanceof JsonArray array) {
            for (Iterator<JsonElement> elements = array.iterator(); elements.hasNext(); ) {
                JsonElement element = elements.next();
                if (element instanceof JsonObject entry && isType(entry, "item")) {
                    String name = string(entry, "name");
                    String existing = name == null ? null : existingItem(name);
                    if (name != null && existing == null) {
                        elements.remove();
                        changed = true;
                        continue;
                    }
                    if (name != null && !existing.equals(name)) {
                        entry.addProperty("name", existing);
                        changed = true;
                    }
                }
                changed |= repair(element);
            }
        } else if (json instanceof JsonObject object) {
            for (Map.Entry<String, JsonElement> member : object.entrySet()) changed |= repair(member.getValue());
        }
        return changed;
    }

    /** The item itself if it exists, otherwise the one that was meant, or null if there is none. */
    private static @Nullable String existingItem(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        if (id == null || exists(BuiltInRegistries.ITEM, id)) return name;
        // Book of Dragons corrected this spelling.
        String path = id.getPath().replace("hiddeous", "hideous");
        ResourceLocation corrected = ResourceLocation.tryBuild(id.getNamespace(), path);
        if (exists(BuiltInRegistries.ITEM, corrected)) return corrected.toString();
        // Book of Dragons has no eggs to pick up. Beyond the Bond does, under the same names.
        if (id.getNamespace().equals("bookofdragons") && path.endsWith("_egg")) {
            ResourceLocation egg = ResourceLocation.tryBuild("beyondthebond", path);
            if (exists(BuiltInRegistries.ITEM, egg)) return egg.toString();
        }
        return null;
    }

    /** Not containsKey: that does not know the old names a mod still accepts for a renamed item. */
    private static boolean exists(Registry<?> registry, @Nullable ResourceLocation id) {
        return id != null && registry.getOptional(id).isPresent();
    }

    private static boolean isType(JsonObject entry, String type) {
        String actual = string(entry, "type");
        return actual != null && (actual.equals(type) || actual.equals("minecraft:" + type));
    }

    private static @Nullable String string(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString() ? value.getAsString() : null;
    }
}
