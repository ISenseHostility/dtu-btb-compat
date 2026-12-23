package dev.dragonsedge.dtubtbcompat.bond;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

/**
 * The advancement trigger {@code dtu_btb_compat:dragon_bond}. Beyond the Bond has no advancements
 * or triggers of its own, so a datapack or a quest book cannot tell when a player has played with
 * a dragon, trained it or hatched its egg. The mixins in {@code mixin.bond} report those here.
 */
public final class DragonBondTrigger extends SimpleCriterionTrigger<DragonBondTrigger.Instance> {
    /** What happened. Everything but {@code event} may be empty when it does not apply. */
    public record Report(String event, String kind, String rank, String species, boolean found, int speciesHatched) {}

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void report(ServerPlayer player, Report report) {
        this.trigger(player, instance -> instance.matches(report));
    }

    /**
     * @param event          "activity", "lesson", "stat" or "hatch"
     * @param kind           for an activity which one, for a stat which one; empty allows any
     * @param rank           for a stat, the rank it reached; empty allows any
     * @param species        species ids, as in "deadly_nadder"; empty allows any
     * @param found          for a hatch, whether the egg came from a chest and not from the player's dragons
     * @param speciesHatched for a hatch, how many different species this player has hatched so far
     */
    public record Instance(Optional<ContextAwarePredicate> player, String event, List<String> kind, List<String> rank,
                           List<String> species, Optional<Boolean> found, MinMaxBounds.Ints speciesHatched)
            implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(i -> i.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                Codec.STRING.fieldOf("event").forGetter(Instance::event),
                Codec.STRING.listOf().optionalFieldOf("kind", List.of()).forGetter(Instance::kind),
                Codec.STRING.listOf().optionalFieldOf("rank", List.of()).forGetter(Instance::rank),
                Codec.STRING.listOf().optionalFieldOf("species", List.of()).forGetter(Instance::species),
                Codec.BOOL.optionalFieldOf("found").forGetter(Instance::found),
                MinMaxBounds.Ints.CODEC.optionalFieldOf("species_hatched", MinMaxBounds.Ints.ANY).forGetter(Instance::speciesHatched)
        ).apply(i, Instance::new));

        boolean matches(Report report) {
            return event.equals(report.event())
                    && (kind.isEmpty() || kind.contains(report.kind()))
                    && (rank.isEmpty() || rank.contains(report.rank()))
                    && (species.isEmpty() || species.contains(report.species()))
                    && (found.isEmpty() || found.get() == report.found())
                    && speciesHatched.matches(report.speciesHatched());
        }
    }
}
