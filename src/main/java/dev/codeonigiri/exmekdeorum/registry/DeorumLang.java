package dev.codeonigiri.exmekdeorum.registry;

import mekanism.api.text.ILangEntry;

/**
 * Translation keys used from Java code (upgrades injected into Mekanism's {@code Upgrade}
 * enum need {@link ILangEntry} instances while the enum class is still being linked).
 */
public final class DeorumLang {

    public static final ILangEntry UPGRADE_AUTO_HAMMER =
            new DeorumLangEntry("upgrade.exmekdeorum.auto_hammer");
    public static final ILangEntry UPGRADE_AUTO_HAMMER_DESCRIPTION =
            new DeorumLangEntry("upgrade.exmekdeorum.auto_hammer.description");

    private DeorumLang() {
    }
}
