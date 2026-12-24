package dev.dragonsedge.dtubtbcompat.mixin.bond;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beyondthebond.StatTraining;
import dev.beyondthebond.StatTrainingRules;
import dev.dragonsedge.dtubtbcompat.bond.BondReports;
import dev.dragonsedge.dtubtbcompat.bond.ProwessLessons;
import java.util.Locale;
import java.util.Map;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.magister.liberanimalium.body.stats.PrimaryAttribute;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** "%s improved %s by one point! Rank: %s." is said once for each point, with the stat and its new rank. */
@Mixin(value = StatTraining.class, remap = false)
public abstract class StatTrainingMixin {
    @Inject(method = "say", at = @At("HEAD"))
    private static void dtuBtbCompat$report(ServerPlayer player, DragonBase dragon, String key, Object[] args, CallbackInfo ci) {
        if (key.startsWith("start.")) ProwessLessons.started(dragon, key);
        if (key.equals("finished") && args.length >= 2 && args[0] instanceof Component stat) {
            BondReports.stat(player, dragon, stat.getString(), String.valueOf(args[1]));
        }
    }

    @Shadow
    private static Map<PrimaryAttribute, Float> inherited(DragonBase dragon) {
        throw new AssertionError();
    }

    /** A dragon already at the most that training can give is turned away. It has mastered that lesson, so it counts. */
    @WrapOperation(method = "start", at = @At(value = "INVOKE",
            target = "Ldev/beyondthebond/StatTraining;say(Lnet/minecraft/server/level/ServerPlayer;Lnet/magister/bookofdragons/entity/base/dragon/DragonBase;Ljava/lang/String;[Ljava/lang/Object;)V"))
    private static void dtuBtbCompat$reportMastered(ServerPlayer player, DragonBase dragon, String key, Object[] args, Operation<Void> original,
                                                    DragonBase self, ServerPlayer owner, String lesson) {
        original.call(player, dragon, key, args);
        if (!key.equals("capped")) return;
        PrimaryAttribute stat = PrimaryAttribute.valueOf(lesson.toUpperCase(Locale.ROOT));
        Float born = inherited(dragon).get(stat);
        if (born == null) return;
        float now = StatTraining.improved(dragon, born, StatTraining.gains(dragon).getInt(stat.name()));
        BondReports.stat(player, dragon, stat.getDisplayName(), String.valueOf(StatTrainingRules.grade(now)));
    }
}
