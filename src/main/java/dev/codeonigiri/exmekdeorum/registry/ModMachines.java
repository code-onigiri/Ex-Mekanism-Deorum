package dev.codeonigiri.exmekdeorum.registry;

import dev.codeonigiri.exmekdeorum.ExMekanismDeorum;
import dev.codeonigiri.exmekdeorum.block.BlockDeorumMachine;
import dev.codeonigiri.exmekdeorum.compat.TierAttributes;
import dev.codeonigiri.exmekdeorum.machine.AttributeMachineFactory;
import dev.codeonigiri.exmekdeorum.machine.AttributeMachineFamily;
import dev.codeonigiri.exmekdeorum.machine.AttributeMachineTier;
import dev.codeonigiri.exmekdeorum.machine.DeorumMachineFamily;
import dev.codeonigiri.exmekdeorum.machine.MachineTier;
import dev.codeonigiri.exmekdeorum.tile.TileEntityDeorumBarrel;
import dev.codeonigiri.exmekdeorum.tile.TileEntityDeorumCrucible;
import dev.codeonigiri.exmekdeorum.tile.TileEntityDeorumHammer;
import dev.codeonigiri.exmekdeorum.tile.TileEntityDeorumSieve;
import dev.codeonigiri.exmekdeorum.tile.TileEntityDeorumWaterCrucible;
import dev.codeonigiri.exmekdeorum.util.Mods;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import mekanism.api.Upgrade;
import mekanism.common.attachments.component.AttachedEjector;
import mekanism.common.attachments.component.AttachedSideConfig;
import mekanism.common.block.attribute.AttributeEnergy;
import mekanism.common.block.attribute.AttributeGui;
import mekanism.common.block.attribute.AttributeSideConfig;
import mekanism.common.block.attribute.AttributeTier;
import mekanism.common.block.attribute.AttributeUpgradeSupport;
import mekanism.common.block.attribute.AttributeUpgradeable;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.item.block.ItemBlockTooltip;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registration.impl.CreativeTabDeferredRegister;
import mekanism.common.registration.impl.TileEntityTypeDeferredRegister;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.tier.FactoryTier;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;

/**
 * Registers the machine blocks.
 *
 * <p>This follows Mekanism's naming convention: the untiered machines are
 * {@code hammer_machine}, {@code sieve_machine}, {@code barrel_machine},
 * {@code crucible_machine} and {@code water_crucible_machine}, while factories are
 * {@code basic_hammer_factory}, {@code advanced_hammer_factory}, and so on. Five families ×
 * (1 machine + 17 factory tiers) make 90 blocks at most; addon tiers are only registered when
 * their addon is installed, so an addon-less game sees 25 blocks.</p>
 *
 * <p>Each block gets its own block entity type because Mekanism's
 * {@code TileEntityTypeDeferredRegister.mekBuilder} builds a type that contains exactly one block.
 * The tile class is shared per family; the family / factory / tier data is carried by block
 * attributes and read by the tile in {@code presetVariables()}.</p>
 */
public final class ModMachines {

    public static final BlockDeferredRegister BLOCKS = new BlockDeferredRegister(ExMekanismDeorum.MOD_ID);
    public static final TileEntityTypeDeferredRegister TILE_TYPES =
            new TileEntityTypeDeferredRegister(ExMekanismDeorum.MOD_ID);
    public static final CreativeTabDeferredRegister TABS = new CreativeTabDeferredRegister(ExMekanismDeorum.MOD_ID);

    private static final List<BlockRegistryObject<?, ?>> ALL = new ArrayList<>();
    private static final Map<String, BlockRegistryObject<?, ?>> BY_NAME = new HashMap<>();
    public static final MekanismDeferredHolder<CreativeModeTab, CreativeModeTab> TAB;

    /**
     * Item side configuration used by the fluid families (barrel and both crucibles).
     *
     * <p>Item and energy behave exactly like a normal Mekanism machine; the fluid tank can be both
     * filled and drained from every side, so Mekanism mechanical pipes connect to the barrel and
     * the crucible out of the box. Mekanism's own machines carry this information on the item
     * ({@code SIDE_CONFIG} data component) and apply it to the tile when placed. Without it every
     * side would default to {@code DataType.NONE}, the energy/fluid/item capabilities would be
     * disabled and cables/pipes would not connect at all.</p>
     */
    private static final AttachedSideConfig FLUID_MACHINE;

    static {
        Map<TransmissionType, AttachedSideConfig.LightConfigInfo> configInfo = new EnumMap<>(TransmissionType.class);
        configInfo.put(TransmissionType.ITEM, AttachedSideConfig.LightConfigInfo.MACHINE);
        configInfo.put(TransmissionType.ENERGY, AttachedSideConfig.LightConfigInfo.INPUT_ONLY);
        configInfo.put(TransmissionType.FLUID, AttachedSideConfig.LightConfigInfo.INPUT_OUT_ALL);
        FLUID_MACHINE = new AttachedSideConfig(configInfo);
    }

    static {
        for (DeorumMachineFamily family : DeorumMachineFamily.values()) {
            createBlock(family.getName() + "_machine", family, null, false);
            for (MachineTier tier : MachineTier.values()) {
                if (tier.isAvailable()) {
                    createBlock(blockName(tier, family), family, tier, true);
                }
            }
        }
        TAB = TABS.registerMain(
                new DeorumLangEntry("itemGroup.exmekdeorum"),
                ALL.get(0).getItemHolder(),
                builder -> builder.displayItems((params, output) -> {
                    CreativeTabDeferredRegister.addToDisplay(BLOCKS, output);
                    output.accept(ModItems.AUTO_HAMMER_UNIT.get());
                }));
    }

    private ModMachines() {}

    /** The tile implementation for a family; machine and factory blocks share it. */
    private static TileFactory<TileEntityMekanism> tileFor(DeorumMachineFamily family) {
        return switch (family) {
            case HAMMER -> TileEntityDeorumHammer::new;
            case SIEVE -> TileEntityDeorumSieve::new;
            case BARREL -> TileEntityDeorumBarrel::new;
            case CRUCIBLE -> TileEntityDeorumCrucible::new;
            case WATER_CRUCIBLE -> TileEntityDeorumWaterCrucible::new;
        };
    }

    private static void createBlock(String name, DeorumMachineFamily family, MachineTier tier, boolean factory) {
        TileTypeRef ref = new TileTypeRef();
        TileFactory<TileEntityMekanism> tileFactory = tileFor(family);
        long usage = family.getBaseEnergyUsage();
        // ファクトリーは並列数だけ 1 tick の消費も増えるため、内部バッファも同じ比率で
        // 増やす (バッファで動ける時間を無印と揃える)。ティアが上がるほど貯蓄も増える。
        int processes = factory && tier != null ? tier.getFactoryProcesses() : 1;
        long storage = Math.multiplyExact(DeorumMachineFamily.BASE_ENERGY_STORAGE, processes);

        Machine<TileEntityMekanism> type = new Machine<>(ref::get, new DeorumLangEntry("description." + name));
        type.add(new AttributeGui(() -> ModContainers.DEORUM_MACHINE, null));
        type.add(new AttributeEnergy(() -> usage, () -> storage));
        type.add(
                family.isFluidMachine()
                        ? AttributeSideConfig.create(
                                TransmissionType.ITEM, TransmissionType.ENERGY, TransmissionType.FLUID)
                        : AttributeSideConfig.ELECTRIC_MACHINE);
        type.add(new AttributeMachineFamily(family));
        applyEmpoweredUpgrades(type);
        applyExtrasUpgrades(type);
        applyAutoHammerUpgrade(type, family);
        type.add(new AttributeMachineFactory(factory));
        if (tier != null) {
            type.add(new AttributeMachineTier(tier));
            FactoryTier factoryTier = resolveFactoryTier(tier);
            if (factoryTier != null) {
                type.add(new AttributeTier<>(factoryTier));
            }
            MachineTier next = tier.next();
            String nextName = next == null ? null : blockName(next, family);
            boolean extrasChain = TierAttributes.applyExtrasUpgrade(type, tier, nextName, BY_NAME);
            boolean emExtrasChain = TierAttributes.applyEmExtrasUpgrade(type, tier, nextName, BY_NAME);
            if (nextName != null && !extrasChain && !emExtrasChain) {
                type.add(new AttributeUpgradeable(() -> BY_NAME.get(nextName)));
            }
        }

        BlockRegistryObject<
                        BlockDeorumMachine<TileEntityMekanism>,
                        ItemBlockTooltip<BlockDeorumMachine<TileEntityMekanism>>>
                block = BLOCKS.register(
                        name,
                        () -> new BlockDeorumMachine<>(type),
                        (created, properties) -> new ItemBlockTooltip<>(
                                created,
                                true,
                                properties
                                        .component(
                                                MekanismDataComponents.SIDE_CONFIG,
                                                family.isFluidMachine()
                                                        ? FLUID_MACHINE
                                                        : AttachedSideConfig.ELECTRIC_MACHINE)
                                        .component(MekanismDataComponents.EJECTOR, AttachedEjector.DEFAULT)));
        ref.value = TILE_TYPES
                .mekBuilder(block, (pos, state) -> tileFactory.create(block, pos, state))
                .clientTicker(TileEntityMekanism::tickClient)
                .serverTicker(TileEntityMekanism::tickServer)
                .build();
        ALL.add(block);
        BY_NAME.put(name, block);
    }

    /**
     * Mekanism: Empowered の追加アップグレード (empowered_speed など) は、同 MOD が
     * Mekanism 標準のブロックタイプにだけ登録する。ここで自前のブロックタイプにも
     * 同じ登録を行い、Empowered 製アップグレードを受け付けられるようにする。
     * MOD が無いときは何もしない (リフレクションのみで依存しない)。
     */
    private static void applyEmpoweredUpgrades(BlockType type) {
        if (!Mods.isLoaded("mekanism_empowered")) {
            return;
        }
        try {
            Class<?> api = Class.forName("dev.lapis256.mekanism_empowered.api.MekEmpUpgrade");
            Class<?> util = Class.forName("dev.lapis256.mekanism_empowered.core.common.util.AdditionalUpgradeUtil");
            List<Upgrade> upgrades = new ArrayList<>();
            for (String getter : new String[] {
                "getEMPOWERED_SPEED",
                "getEMPOWERED_ENERGY",
                "getIO_CAPACITY",
                "getFAST_ITEM_INSERT",
                "getFAST_ITEM_EJECT",
                "getAUTO_INSERTER"
            }) {
                try {
                    upgrades.add((Upgrade) api.getMethod(getter).invoke(null));
                } catch (NoSuchMethodException ignored) {
                    // Older Empowered builds may not have every upgrade.
                }
            }
            if (upgrades.isEmpty()) {
                return;
            }
            util.getMethod("addSupported", BlockType.class, Upgrade[].class)
                    .invoke(null, type, upgrades.toArray(new Upgrade[0]));
        } catch (ReflectiveOperationException e) {
            ExMekanismDeorum.LOGGER.warn("Failed to add Mekanism: Empowered upgrade support", e);
        }
    }

    /**
     * 自動ハンマーアップグレード ({@code AUTO_HAMMER}) はハンマー系の機械だけが受け付ける。
     * 定数自体は {@code UpgradeAutoHammerMixin} が Mekanism の {@code Upgrade} enum に
     * 追加したもの ({@code Upgrade.valueOf("AUTO_HAMMER")})。
     */
    private static void applyAutoHammerUpgrade(BlockType type, DeorumMachineFamily family) {
        if (family != DeorumMachineFamily.HAMMER) {
            return;
        }
        try {
            Upgrade autoHammer = ModItems.autoHammerUpgrade();
            Set<Upgrade> upgrades = new LinkedHashSet<>();
            AttributeUpgradeSupport current = type.get(AttributeUpgradeSupport.class);
            if (current != null) {
                upgrades.addAll(current.supportedUpgrades());
            }
            upgrades.add(autoHammer);
            type.add(AttributeUpgradeSupport.create(upgrades.toArray(new Upgrade[0])));
        } catch (IllegalArgumentException e) {
            ExMekanismDeorum.LOGGER.warn("Failed to add auto-hammer upgrade support", e);
        }
    }

    /**
     * Mekanism Extras の追加アップグレード (STACK / CREATIVE) を自前のブロックタイプでも
     * 受け付けられるようにする。Empowered 側の登録が先に走っている場合はその集合に追加する。
     */
    private static void applyExtrasUpgrades(BlockType type) {
        if (!Mods.isLoaded("mekanism_extras")) {
            return;
        }
        try {
            Class<?> api = Class.forName("com.jerry.mekextras.api.ExtraUpgrade");
            Set<Upgrade> upgrades = new LinkedHashSet<>();
            AttributeUpgradeSupport current = type.get(AttributeUpgradeSupport.class);
            if (current != null) {
                upgrades.addAll(current.supportedUpgrades());
            }
            for (String fieldName : new String[] {"STACK", "CREATIVE"}) {
                upgrades.add((Upgrade) api.getField(fieldName).get(null));
            }
            type.add(AttributeUpgradeSupport.create(upgrades.toArray(new Upgrade[0])));
        } catch (ReflectiveOperationException e) {
            ExMekanismDeorum.LOGGER.warn("Failed to add Mekanism Extras upgrade support", e);
        }
    }

    private static String blockName(MachineTier tier, DeorumMachineFamily family) {
        return tier.getSerializedName() + "_" + family.getName() + "_factory";
    }

    /**
     * Evolved Mekanism extends Mekanism's {@code FactoryTier} enum, so its extra tiers resolve
     * through the normal name lookup once that mod is installed. Absent addons simply return
     * {@code null}; the block is still registered, it just has no installer tier attribute.
     */
    private static FactoryTier resolveFactoryTier(MachineTier tier) {
        if (tier.isAddonTier() && !Mods.isLoaded("evolvedmekanism")) {
            return null;
        }
        try {
            return FactoryTier.valueOf(tier.name());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Registered block ids, in registration order (hammer machine first). Safe to call before the
     * deferred registers are bound (i.e. during mod construction).
     */
    public static List<ResourceLocation> getBlockIds() {
        return BY_NAME.keySet().stream()
                .map(name -> ResourceLocation.fromNamespaceAndPath(ExMekanismDeorum.MOD_ID, name))
                .toList();
    }

    public static List<BlockRegistryObject<?, ?>> getAll() {
        return List.copyOf(ALL);
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        TILE_TYPES.register(modBus);
        ModContainers.register(modBus);
        TABS.register(modBus);
    }

    @FunctionalInterface
    private interface TileFactory<T extends TileEntityMekanism> {
        T create(Holder<Block> block, BlockPos pos, BlockState state);
    }

    private static final class TileTypeRef implements Supplier<TileEntityTypeRegistryObject<TileEntityMekanism>> {

        private TileEntityTypeRegistryObject<TileEntityMekanism> value;

        @Override
        public TileEntityTypeRegistryObject<TileEntityMekanism> get() {
            return value;
        }
    }
}
