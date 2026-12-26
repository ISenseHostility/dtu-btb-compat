package dev.dragonsedge.dtubtbcompat.bond;

import dev.beyondthebond.StatTraining;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;

/**
 * Which dragons are in the middle of a Prowess lesson. That lesson counts bites made while ridden, but in Book of
 * Dragons the attack key always breathes fire, and a ridden dragon only bites by itself at an enemy it is angry with,
 * which the lesson does not allow. So during this lesson the attack key bites instead.
 */
public final class ProwessLessons {
    private static final Set<DragonBase> LEARNING = Collections.newSetFromMap(new WeakHashMap<>());

    private ProwessLessons() {}

    /** Called when any lesson starts, with the message it starts with. */
    public static void started(DragonBase dragon, String key) {
        if (key.equals("start.prw")) LEARNING.add(dragon);
        else LEARNING.remove(dragon);
    }

    public static boolean running(DragonBase dragon) {
        return LEARNING.contains(dragon) && StatTraining.active(dragon);
    }
}
