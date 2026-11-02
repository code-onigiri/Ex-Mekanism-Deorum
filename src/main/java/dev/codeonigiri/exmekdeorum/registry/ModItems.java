package dev.codeonigiri.exmekdeorum.registry;

import dev.codeonigiri.exmekdeorum.ExMekanismDeorum;
import mekanism.common.registration.impl.ItemDeferredRegister;
import mekanism.common.registration.impl.ItemRegistryObject;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;

/**
 * Regular items of the mod. Currently only the auto-hammering unit, the machine upgrade that
 * lets a hammer machine run at full speed without a hammer in the auxiliary slot.
 */
public final class ModItems {

    public static final ItemDeferredRegister ITEMS = new ItemDeferredRegister(ExMekanismDeorum.MOD_ID);

    /**
     * Installed by right-clicking a hammer machine. While it is installed and the hammer slot is
     * empty the machine processes at the speed of a basic hammer without taking tool damage, at
     * four times the energy cost (see {@code TileEntityDeorumHammer}).
     */
    public static final ItemRegistryObject<Item> AUTO_HAMMER_UNIT =
            ITEMS.register("auto_hammer_unit", () -> new Item(new Item.Properties().stacksTo(16)));

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    private ModItems() {
    }
}
