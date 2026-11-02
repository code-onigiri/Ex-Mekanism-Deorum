package dev.codeonigiri.exmekdeorum.item;

import dev.codeonigiri.exmekdeorum.block.BlockDeorumMachine;
import dev.codeonigiri.exmekdeorum.registry.ModItems;
import dev.codeonigiri.exmekdeorum.tile.TileEntityDeorumHammer;
import dev.codeonigiri.exmekdeorum.tile.TileEntityDeorumMachine;
import mekanism.api.security.IBlockSecurityUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Installs the auto-hammering unit into a hammer machine.
 *
 * <p>The unit is a dedicated item, so a plain right-click on the machine installs it: the click is
 * intercepted on the {@link PlayerInteractEvent.RightClickBlock} bus because the block's own use
 * handler would otherwise open the machine GUI first. Once installed the unit is permanent - it is
 * recorded on the tile, not in an inventory slot - and can be checked with
 * {@link TileEntityDeorumHammer#isAutoHammerInstalled()}.</p>
 */
public final class AutoHammerUnitHandler {

    private AutoHammerUnitHandler() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(AutoHammerUnitHandler::onRightClickBlock);
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getItemStack().is(ModItems.AUTO_HAMMER_UNIT.get())) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!(level.getBlockState(pos).getBlock() instanceof BlockDeorumMachine)) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TileEntityDeorumMachine machine)) {
            return;
        }
        if (!(machine instanceof TileEntityDeorumHammer hammer)) {
            // The unit only fits hammer machines; tell the player instead of opening the GUI.
            if (!level.isClientSide && event.getEntity() instanceof ServerPlayer player) {
                player.displayClientMessage(
                        Component.translatable("message.exmekdeorum.auto_hammer_wrong_machine"), true);
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }
        Player player = event.getEntity();
        if (!level.isClientSide) {
            if (hammer.isAutoHammerInstalled()) {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.displayClientMessage(
                            Component.translatable("message.exmekdeorum.auto_hammer_already_installed"), true);
                }
            } else if (IBlockSecurityUtils.INSTANCE.canAccessOrDisplayError(player, level, pos, blockEntity)) {
                hammer.setAutoHammerInstalled(true);
                if (!player.getAbilities().instabuild) {
                    event.getItemStack().shrink(1);
                }
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4F, 1.4F);
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.displayClientMessage(
                            Component.translatable("message.exmekdeorum.auto_hammer_installed"), true);
                }
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
    }
}
