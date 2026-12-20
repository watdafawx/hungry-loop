package dev.watdafawx.hungryloop.integration.relics;

import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import it.hurts.sskirillss.relics.api.relics.data.ResearchData;

import java.lang.reflect.Method;

/**
 * Which Relics API generation is installed. We compile against the old one (abilities with levels
 * and upgrade points); Relics 0.12.14 removed all of that (an ability is unlocked by
 * {@code mayUnlock()} + {@code ResearchData#setLockOpen}). The old calls only execute when
 * {@link #UPGRADES} is true; the new ones are reflective because they do not exist in the jar we
 * compile against.
 *
 * <p><b>Optional dependency.</b> Reachable only from behind {@code ModList.get().isLoaded("relics")}.
 */
public final class RelicsCompat {
    /** True on Relics builds where abilities still have levels and can be upgraded. */
    public static final boolean UPGRADES = has(AbilityData.class, "mayUpgrade");

    private static final Method MAY_UNLOCK = find(AbilityData.class, "mayUnlock");
    private static final Method IS_LOCK_OPEN = find(ResearchData.class, "isLockOpen");
    private static final Method SET_LOCK_OPEN = find(ResearchData.class, "setLockOpen", boolean.class);

    private RelicsCompat() {}

    /** New API: level and rank are enough but the ability's lock is still shut (the player can unlock it). */
    public static boolean mayUnlock(AbilityData ability) {
        return callBool(MAY_UNLOCK, ability);
    }

    /** New API: has the ability been unlocked. */
    public static boolean isLockOpen(ResearchData research) {
        return callBool(IS_LOCK_OPEN, research);
    }

    /** New API: unlock the ability. */
    public static void openLock(ResearchData research) {
        if (SET_LOCK_OPEN == null) return;
        try {
            SET_LOCK_OPEN.invoke(research, true);
        } catch (ReflectiveOperationException ignored) {
            // Nothing sensible to do; the relic just stays locked.
        }
    }

    private static boolean callBool(Method method, Object target) {
        if (method == null) return false;
        try {
            return (Boolean) method.invoke(target);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private static boolean has(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name)) return true;
        }
        return false;
    }

    private static Method find(Class<?> type, String name, Class<?>... args) {
        try {
            return type.getMethod(name, args);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }
}
