package dev.dragonsedge.dtubtbcompat.bond;

import java.util.Locale;
import java.util.UUID;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.magister.liberanimalium.body.stats.PrimaryAttribute;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Turns what the mixins see in Beyond the Bond into reports for {@link DragonBondTrigger}. */
public final class BondReports {
    private static final String MOD_ID = "dtu_btb_compat";
    private static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, MOD_ID);
    private static final DeferredHolder<CriterionTrigger<?>, DragonBondTrigger> DRAGON_BOND =
            TRIGGERS.register("dragon_bond", DragonBondTrigger::new);

    /** On an egg's data: it came from a chest, so a player's dragons did not lay it. */
    public static final String FOUND = MOD_ID + ":found";
    /** On a player: the species they have hatched. Kept through death with the rest of the persisted data. */
    private static final String HATCHED = MOD_ID + ":hatched_species";

    private BondReports() {}

    public static void register(IEventBus modBus) {
        TRIGGERS.register(modBus);
    }

    /**
     * Something done together: "tag", "fetch", "plush", "race" or "spar" once the game is finished,
     * "bath", "fly" and "rest_together" after a while of it, "acrobatics" for a barrel roll and
     * "live_prey" for an animal the player brought and the dragon ate.
     */
    public static void activity(ServerPlayer player, DragonBase dragon, String activity) {
        send(player, "activity", activity, "", dragon, false, 0);
    }

    /** The obedience lesson, once all four steps are done. */
    public static void lesson(ServerPlayer player, DragonBase dragon) {
        send(player, "lesson", "", "", dragon, false, 0);
    }

    /** A stat raised by a point; Beyond the Bond names it by its display name and gives its new rank. */
    public static void stat(ServerPlayer player, DragonBase dragon, String displayName, String rank) {
        for (PrimaryAttribute stat : PrimaryAttribute.values()) {
            if (stat.getDisplayName().equals(displayName)) {
                send(player, "stat", stat.name().toLowerCase(Locale.ROOT), rank, dragon, false, 0);
                return;
            }
        }
    }

    /** An egg that hatched into a dragon of the player's. */
    public static void hatch(DragonBase dragon, CompoundTag egg) {
        UUID owner = egg.hasUUID("owner") ? egg.getUUID("owner") : null;
        if (owner == null || dragon.getServer() == null) return;
        ServerPlayer player = dragon.getServer().getPlayerList().getPlayer(owner);
        if (player == null) return;

        CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        ListTag species = kept.getList(HATCHED, Tag.TAG_STRING);
        StringTag id = StringTag.valueOf(species(dragon));
        if (!species.contains(id)) species.add(id);
        kept.put(HATCHED, species);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        send(player, "hatch", "", "", dragon, egg.getBoolean(FOUND), species.size());
    }

    private static void send(ServerPlayer player, String event, String kind, String rank, DragonBase dragon, boolean found, int speciesHatched) {
        DRAGON_BOND.get().report(player, new DragonBondTrigger.Report(event, kind, rank, species(dragon), found, speciesHatched));
    }

    private static String species(DragonBase dragon) {
        String id = dragon.speciesId();
        return id.substring(id.indexOf(':') + 1);
    }
}
