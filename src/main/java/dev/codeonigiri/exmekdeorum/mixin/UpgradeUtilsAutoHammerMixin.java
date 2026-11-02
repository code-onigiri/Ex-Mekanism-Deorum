package dev.codeonigiri.exmekdeorum.mixin;

import dev.codeonigiri.exmekdeorum.registry.ModItems;
import mekanism.api.Upgrade;
import mekanism.common.util.UpgradeUtils;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Maps the custom {@code AUTO_HAMMER} upgrade to its upgrade item.
 *
 * <p>Mekanism's {@link UpgradeUtils#getItem(Upgrade)} is a compile-time exhaustive {@code switch}
 * over the {@link Upgrade} constants, so any upgrade appended by the enum mixin reaches the
 * {@code default} branch and throws {@code MatchException} the moment a machine GUI tries to draw
 * the supported-upgrades panel. Every addon that extends the enum (Mek Energistics, Evolved
 * Mekanism, ...) resolves this the same way: intercept {@code getItem} at {@code HEAD} and return
 * the matching item for its own upgrades only, leaving the vanilla constants to the original
 * switch. Identity comparison (not {@code ==} on name) keeps this order-independent with the
 * other addons' mixins at the same join point.</p>
 */
@Mixin(UpgradeUtils.class)
public abstract class UpgradeUtilsAutoHammerMixin {

    @Inject(method = "getItem(Lmekanism/api/Upgrade;)Lnet/minecraft/core/Holder;", at = @At("HEAD"), cancellable = true)
    private static void exmekdeorum$getAutoHammerItem(Upgrade upgrade, CallbackInfoReturnable<Holder<Item>> cir) {
        if (upgrade == ModItems.autoHammerUpgrade()) {
            cir.setReturnValue(ModItems.AUTO_HAMMER_UNIT);
        }
    }
}
