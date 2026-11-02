package dev.codeonigiri.exmekdeorum.compat;

import com.beipuo.mekenergistics.upgrade.MeMekanismUpgrades;
import dev.codeonigiri.exmekdeorum.block.BlockDeorumMachine;
import dev.codeonigiri.exmekdeorum.tile.TileEntityDeorumMachine;
import mekanism.api.security.IBlockSecurityUtils;
import mekanism.common.tile.component.TileComponentUpgrade;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Lets the Mek Energistics ME Factory Installer activate ME pattern automation on this mod's
 * machines.
 *
 * <p>Mek Energistics keeps its installer conversion catalog closed (Mekanism-family machines
 * only, no third-party registration API), so shift-right-clicking one of our machines with the
 * installer silently passes. Instead of shipping fake ME block variants - something the
 * Mek Energistics SPI documentation explicitly forbids - we intercept the click and install the
 * ME pattern-provider upgrade in place. Mek Energistics' runtime reads the installed upgrades
 * straight from the tile's {@link TileComponentUpgrade} each tick, so adding the upgrade is all
 * that is needed for the machine to start acting as a pattern automation host.</p>
 *
 * <p>This class is only loaded reflectively from {@code ExMekanismDeorum} when the
 * {@code mekenergistics} mod is present.</p>
 */
public final class MekEnergisticsInstallerHandler {

    private static final ResourceLocation INSTALLER_ID =
            ResourceLocation.fromNamespaceAndPath("mekenergistics", "me_factory_installer");

    private MekEnergisticsInstallerHandler() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MekEnergisticsInstallerHandler::onRightClickBlock);
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Item installer = BuiltInRegistries.ITEM.getOptional(INSTALLER_ID).orElse(null);
        if (installer == null || !event.getItemStack().is(installer)) {
            return;
        }
        Player player = event.getEntity();
        if (!player.isShiftKeyDown()) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!(level.getBlockState(pos).getBlock() instanceof BlockDeorumMachine)) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TileEntityDeorumMachine tile)) {
            return;
        }
        var card = MeMekanismUpgrades.patternProvider();
        TileComponentUpgrade component = tile.supportsUpgrades() ? tile.getComponent() : null;
        if (component == null || !component.supports(card)) {
            return;
        }
        if (component.getUpgrades(card) > 0) {
            // Already activated; nothing for the installer to do.
            return;
        }
        if (!IBlockSecurityUtils.INSTANCE.canAccessOrDisplayError(player, level, pos, blockEntity)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }
        if (!level.isClientSide && component.addUpgrades(card, 1) == 1) {
            tile.setChanged();
            if (!player.getAbilities().instabuild) {
                event.getItemStack().shrink(1);
            }
            level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4F, 1.4F);
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.exmekdeorum.me_pattern_provider_installed"), true);
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
    }
}
