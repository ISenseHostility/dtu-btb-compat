package dev.dragonsedge.dtubtbcompat;

import com.bawnorton.mixinsquared.MixinSquaredBootstrap;
import com.bawnorton.mixinsquared.adjuster.MixinAnnotationAdjusterRegistrar;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Applies TravelTimedMixin and registers the adjuster only when {@link ConflictCheck} finds the
 * conflict. MixinSquared's own config does the same setup; doing it here as well means it does not
 * matter which of the two configs Mixin loads first. Both calls are safe to repeat.
 */
public final class CompatMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
        if (ConflictCheck.active()) {
            MixinSquaredBootstrap.init();
            MixinAnnotationAdjusterRegistrar.register(new BtbRedirectAdjuster());
        }
    }

    @Override
    public List<String> getMixins() {
        if (ConflictCheck.active()) {
            MixinSquaredBootstrap.reOrderExtensions();
        }
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return ConflictCheck.active();
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
