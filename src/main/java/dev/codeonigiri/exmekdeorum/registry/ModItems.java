package dev.codeonigiri.exmekdeorum.registry;

import dev.codeonigiri.exmekdeorum.ExMekanismDeorum;
import mekanism.api.Upgrade;
import mekanism.common.item.ItemUpgrade;
import mekanism.common.registration.impl.ItemDeferredRegister;
import mekanism.common.registration.impl.ItemRegistryObject;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;

/**
 * Regular items of the mod. Currently only the auto-hammering upgrade card, which installs
 * the {@code AUTO_HAMMER} upgrade (injected into Mekanism's {@link Upgrade} enum by
 * {@code UpgradeAutoHammerMixin}) from the machine's upgrade tab.
 */
public final class ModItems {

    public static final ItemDeferredRegister ITEMS = new ItemDeferredRegister(ExMekanismDeorum.MOD_ID);

    /**
     * Upgrade card for the auto-hammering unit: while installed on a hammer machine and the
     * hammer slot is empty, the machine processes at the speed of a basic hammer without taking
     * tool damage, at four times the energy cost (see {@code TileEntityDeorumHammer}).
     */
    public static final ItemRegistryObject<ItemUpgrade> AUTO_HAMMER_UNIT =
            ITEMS.register("auto_hammer_unit",
                    () -> new ItemUpgrade(autoHammerUpgrade(), new Item.Properties().stacksTo(16)));

    /**
     * Resolves the enum constant added by {@code UpgradeAutoHammerMixin}. Safe to call from the
     * deferred register: Mekanism (a required dependency) is fully constructed by then, so the
     * mixin has been applied to {@code mekanism.api.Upgrade}.
     */
    public static Upgrade autoHammerUpgrade() {
        return Upgrade.valueOf("AUTO_HAMMER");
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    private ModItems() {
    }
}
