package dev.codeonigiri.exmekdeorum.compat;

import dev.codeonigiri.exmekdeorum.util.Mods;
import java.lang.reflect.Field;
import mekanism.api.Upgrade;

/**
 * Resolves the {@code STACK} upgrade constant of the optional Mekanism Extras add-on.
 *
 * <p>Mekanism Extras appends its own constants to Mekanism's {@link Upgrade} enum, so the
 * constant can only be reached reflectively. When the mod is absent (or its API class cannot
 * be resolved) every accessor returns {@code null} and the callers fall back to their default
 * behaviour. The class is only loaded on first use, so a game without the add-on never touches
 * the reflection path.</p>
 */
public final class StackUpgrade {

    private static final Field STACK_FIELD = resolve();

    private StackUpgrade() {}

    /**
     * @return the STACK upgrade of Mekanism Extras, or {@code null} when the mod is absent.
     */
    public static Upgrade get() {
        if (STACK_FIELD == null) {
            return null;
        }
        try {
            return (Upgrade) STACK_FIELD.get(null);
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    private static Field resolve() {
        if (!Mods.isLoaded("mekanism_extras")) {
            return null;
        }
        try {
            return Class.forName("com.jerry.mekextras.api.ExtraUpgrade").getField("STACK");
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
