package dev.codeonigiri.exmekdeorum.mixin;

import dev.codeonigiri.exmekdeorum.registry.DeorumLang;
import java.util.Arrays;
import mekanism.api.Upgrade;
import mekanism.api.text.EnumColor;
import mekanism.api.text.ILangEntry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Appends the {@code AUTO_HAMMER} constant to Mekanism's {@link Upgrade} enum so the
 * auto-hammering unit behaves like any other Mekanism upgrade: it is installed from the
 * machine's upgrade tab with an {@code ItemUpgrade} card and stored by the standard
 * {@code TileComponentUpgrade} persistence.
 *
 * <p>{@code Upgrade} is a plain final enum with no extension API, so this uses the same
 * enum-expansion pattern Mek Energistics applies for its own upgrades: an {@code @Invoker}
 * of the enum constructor plus a {@code <clinit>} injection that runs right after the
 * compiler-generated {@code $VALUES} assignment but before {@code CODEC} / {@code BY_ID} /
 * {@code STREAM_CODEC} are built, so every registry built from {@code values()} includes the
 * new constant. Several add-ons inject at the same point; each of them re-reads
 * {@code $VALUES} at callback time, so the order of the callbacks does not matter.</p>
 */
@Mixin(Upgrade.class)
public abstract class UpgradeAutoHammerMixin {

    @Shadow
    @Final
    @Mutable
    private static Upgrade[] $VALUES;

    /**
     * Signature of {@code Upgrade(String, String, ILangEntry, ILangEntry, int, EnumColor)}
     * (plus the implicit enum name/ordinal). The body placeholder is replaced by Mixin with a
     * real constructor invocation.
     */
    @Invoker("<init>")
    private static Upgrade exmekdeorum$create(
            String internalName,
            int ordinal,
            String name,
            ILangEntry langKey,
            ILangEntry descLangKey,
            int maxStack,
            EnumColor color) {
        throw new AssertionError("Mixin failed to apply");
    }

    @Inject(
            method = "<clinit>",
            at = @At(value = "INVOKE", target = "Lmekanism/api/Upgrade;values()[Lmekanism/api/Upgrade;", ordinal = 0))
    private static void exmekdeorum$addAutoHammer(CallbackInfo ci) {
        int ordinal = $VALUES.length;
        Upgrade[] expanded = Arrays.copyOf($VALUES, ordinal + 1);
        expanded[ordinal] = exmekdeorum$create(
                "AUTO_HAMMER",
                ordinal,
                "auto_hammer",
                DeorumLang.UPGRADE_AUTO_HAMMER,
                DeorumLang.UPGRADE_AUTO_HAMMER_DESCRIPTION,
                1,
                EnumColor.ORANGE);
        $VALUES = expanded;
    }
}
