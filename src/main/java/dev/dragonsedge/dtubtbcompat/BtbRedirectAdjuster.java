package dev.dragonsedge.dtubtbcompat;

import com.bawnorton.mixinsquared.adjuster.tools.AdjustableAnnotationNode;
import com.bawnorton.mixinsquared.api.MixinAnnotationAdjuster;
import java.util.List;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Takes the {@code @Redirect} off Beyond the Bond's handler, so Mixin no longer tries to redirect
 * the call Draggle-Tail Utils already redirects. The handler stays in the class as a plain, unused
 * method; the rest of Beyond the Bond's mixin is untouched. TravelTimedMixin does its check instead.
 */
public final class BtbRedirectAdjuster implements MixinAnnotationAdjuster {
    @Override
    public AdjustableAnnotationNode adjust(List<String> targetClassNames, String mixinClassName, MethodNode handlerNode,
                                           AdjustableAnnotationNode annotationNode) {
        if (annotationNode.is(Redirect.class) && ConflictCheck.isBtbHandler(mixinClassName, handlerNode)) {
            ConflictCheck.LOGGER.info("Took the @Redirect off {}.{}; TravelTimedMixin does its check instead",
                    mixinClassName, handlerNode.name);
            return null;
        }
        return annotationNode;
    }
}
