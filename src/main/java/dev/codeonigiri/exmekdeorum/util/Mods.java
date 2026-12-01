package dev.codeonigiri.exmekdeorum.util;

import net.neoforged.fml.ModList;

/**
 * Optional-mod probes shared across the mod.
 *
 * <p>{@link #isLoaded} is guarded because it is also called from contexts where the mod list is
 * not built yet (unit tests); every caller treats "absent" as "feature disabled". The mixin
 * plugin keeps its own class-presence probe because {@code ModList} does not exist yet while
 * mixin configs are prepared.</p>
 */
public final class Mods {

    private Mods() {}

    /**
     * @return whether the mod with the given id is loaded; {@code false} when the mod list is
     *         not available.
     */
    public static boolean isLoaded(String modId) {
        try {
            return ModList.get().isLoaded(modId);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * @return whether the named class can be loaded without initializing it; used to probe
     *         optional compile-time APIs.
     */
    public static boolean isClassPresent(String className) {
        try {
            Class.forName(className, false, Mods.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }
}
