package dev.codeonigiri.exmekdeorum.compat;

import dev.codeonigiri.exmekdeorum.machine.MachineTier;
import dev.codeonigiri.exmekdeorum.util.Mods;
import java.lang.reflect.Constructor;
import java.util.Map;
import java.util.function.Supplier;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.registration.impl.BlockRegistryObject;

/**
 * Adds optional addon tier attributes without compiling against the addons.
 *
 * <p>Evolved Mekanism extends Mekanism's {@code FactoryTier} enum through a mixin, so its tiers
 * are reached through the normal {@code AttributeTier<FactoryTier>} path in
 * {@code ModMachines}. Mekanism Extras has its own tier enum and its own
 * {@code ExtraAttributeTier}/{@code ExtraAttributeUpgradeable} classes, so those are constructed
 * reflectively here. Everything is a no-op when the corresponding mod is absent.</p>
 */
public final class TierAttributes {

    private static final String EXTRAS_MOD_ID = "mekanism_extras";
    private static final String EM_EXTRAS_MOD_ID = "emextras";

    private static final String EXTRAS_TIER = "com.jerry.mekextras.api.tier.AdvancedTier";
    private static final String EXTRAS_I_TIER = "com.jerry.mekextras.api.tier.IAdvancedTier";
    private static final String EXTRAS_TIER_ATTRIBUTE = "com.jerry.mekextras.common.block.attribute.ExtraAttributeTier";
    private static final String EXTRAS_UPGRADEABLE =
            "com.jerry.mekextras.common.block.attribute.ExtraAttributeUpgradeable";

    private static final String EM_TIER = "io.github.masyumero.emextras.common.tier.EMExtraFactoryTier";
    private static final String EM_I_TIER = "io.github.masyumero.emextras.api.tier.IEMExtraTier";
    private static final String EM_TIER_ATTRIBUTE =
            "io.github.masyumero.emextras.common.block.attribute.EMExtraAttributeTier";
    private static final String EM_UPGRADEABLE =
            "io.github.masyumero.emextras.common.block.attribute.EMExtraAttributeUpgradeable";

    private TierAttributes() {}

    /**
     * @return {@code true} when this tier's upgrade path was registered through Mekanism Extras,
     *         so the caller must not also add the Mekanism {@code AttributeUpgradeable}.
     */
    public static boolean applyExtrasUpgrade(
            BlockType type, MachineTier tier, String nextName, Map<String, BlockRegistryObject<?, ?>> byName) {
        if (!present(EXTRAS_MOD_ID, EXTRAS_TIER)) {
            return false;
        }
        try {
            Class<?> tierClass = Class.forName(EXTRAS_TIER);
            Object advanced;
            try {
                advanced = Enum.valueOf((Class) tierClass, tier.name());
            } catch (IllegalArgumentException e) {
                return false;
            }
            Class<?> tierInterface = Class.forName(EXTRAS_I_TIER);
            Class<?> attributeClass = Class.forName(EXTRAS_TIER_ATTRIBUTE);
            Constructor<?> ctor = attributeClass.getConstructor(tierInterface);
            add(type, ctor.newInstance(advanced));
            if (nextName != null) {
                Class<?> upgradeableClass = Class.forName(EXTRAS_UPGRADEABLE);
                Supplier<BlockRegistryObject<?, ?>> supplier = () -> byName.get(nextName);
                Object attribute =
                        upgradeableClass.getConstructor(Supplier.class).newInstance(supplier);
                add(type, attribute);
            }
            return true;
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }

    /**
     * Evolved Mekanism Extras adds hybrid tiers (Absolute-Overclocked etc.) with its own tier
     * attribute and installer. These are constructed reflectively for the same reason as the
     * Mekanism Extras ones; the mod is a no-op when absent.
     *
     * @return {@code true} when the EM Extras upgrade chain was registered for this tier.
     */
    public static boolean applyEmExtrasUpgrade(
            BlockType type, MachineTier tier, String nextName, Map<String, BlockRegistryObject<?, ?>> byName) {
        if (!present(EM_EXTRAS_MOD_ID, EM_TIER)) {
            return false;
        }
        try {
            Class<?> tierClass = Class.forName(EM_TIER);
            Object extraTier;
            try {
                extraTier = Enum.valueOf((Class) tierClass, tier.name());
            } catch (IllegalArgumentException e) {
                return false;
            }
            Class<?> tierInterface = Class.forName(EM_I_TIER);
            Constructor<?> ctor = Class.forName(EM_TIER_ATTRIBUTE).getConstructor(tierInterface);
            add(type, ctor.newInstance(extraTier));
            if (nextName != null) {
                Supplier<BlockRegistryObject<?, ?>> supplier = () -> byName.get(nextName);
                Object attribute = Class.forName(EM_UPGRADEABLE)
                        .getConstructor(Supplier.class)
                        .newInstance(supplier);
                add(type, attribute);
            }
            return true;
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }

    private static void add(BlockType type, Object attribute) {
        type.add((Attribute) attribute);
    }

    /**
     * An addon is present either when the mod list says so or, as a fallback for environments
     * where the mod list is not built yet, when its tier class can be loaded. Only called while
     * the block types are registered, so there is no need to cache the result.
     */
    private static boolean present(String modId, String probeClass) {
        return Mods.isLoaded(modId) || Mods.isClassPresent(probeClass);
    }
}
