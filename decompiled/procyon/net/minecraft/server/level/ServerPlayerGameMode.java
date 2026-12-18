// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.BlockItem;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.phys.BlockHitResult;
import io.papermc.paper.util.MCUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.block.Block;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.ArrayList;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.world.level.block.GameMasterBlock;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import java.util.Objects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.event.Event;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.DebugStickItem;
import net.minecraft.world.item.Items;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.event.block.Action;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.List;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import org.bukkit.entity.Player;
import org.bukkit.GameMode;
import io.papermc.paper.annotation.DoNotUse;
import net.kyori.adventure.text.Component;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import org.slf4j.Logger;

public class ServerPlayerGameMode
{
    private static final double FLIGHT_DISABLE_RANGE = 1.0;
    private static final Logger LOGGER;
    public ServerLevel level;
    protected final ServerPlayer player;
    private GameType gameModeForPlayer;
    private GameType previousGameModeForPlayer;
    private boolean isDestroyingBlock;
    private int destroyProgressStart;
    private BlockPos destroyPos;
    private int gameTicks;
    private boolean hasDelayedDestroy;
    private BlockPos delayedDestroyPos;
    private int delayedTickStart;
    private int lastSentState;
    public boolean captureSentBlockEntities;
    public boolean capturedBlockEntity;
    public boolean interactResult;
    public boolean firedInteract;
    public BlockPos interactPosition;
    public InteractionHand interactHand;
    public ItemStack interactItemStack;
    
    public ServerPlayerGameMode(final ServerPlayer player) {
        this.gameModeForPlayer = GameType.DEFAULT_MODE;
        this.destroyPos = BlockPos.ZERO;
        this.delayedDestroyPos = BlockPos.ZERO;
        this.lastSentState = -1;
        this.captureSentBlockEntities = false;
        this.capturedBlockEntity = false;
        this.interactResult = false;
        this.firedInteract = false;
        this.player = player;
        this.level = player.level();
    }
    
    @Deprecated
    @DoNotUse
    public boolean changeGameModeForPlayer(final GameType gameModeForPlayer) {
        final PlayerGameModeChangeEvent event = this.changeGameModeForPlayer(gameModeForPlayer, PlayerGameModeChangeEvent.Cause.UNKNOWN, null);
        return event != null && !event.isCancelled();
    }
    
    public PlayerGameModeChangeEvent changeGameModeForPlayer(final GameType gameModeForPlayer, final PlayerGameModeChangeEvent.Cause playerGameModeChangeCause, final Component cancelMessage) {
        if (gameModeForPlayer == this.gameModeForPlayer) {
            return null;
        }
        final PlayerGameModeChangeEvent event = new PlayerGameModeChangeEvent(this.player.getBukkitEntity(), GameMode.getByValue(gameModeForPlayer.getId()), playerGameModeChangeCause, cancelMessage);
        if (!event.callEvent()) {
            return event;
        }
        final Abilities abilities = this.player.getAbilities();
        this.setGameModeForPlayer(gameModeForPlayer, this.gameModeForPlayer);
        if (abilities.flying && gameModeForPlayer != GameType.SPECTATOR && this.isInRangeOfGround()) {
            abilities.flying = false;
        }
        this.player.onUpdateAbilities();
        this.level.getServer().getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE, this.player), this.player);
        this.level.updateSleepingPlayerList();
        if (gameModeForPlayer == GameType.CREATIVE) {
            this.player.resetCurrentImpulseContext();
        }
        return event;
    }
    
    protected void setGameModeForPlayer(final GameType gameModeForPlayer, final GameType previousGameModeForPlayer) {
        this.previousGameModeForPlayer = previousGameModeForPlayer;
        this.gameModeForPlayer = gameModeForPlayer;
        final Abilities abilities = this.player.getAbilities();
        gameModeForPlayer.updatePlayerAbilities(abilities);
    }
    
    private boolean isInRangeOfGround() {
        final List<VoxelShape> list = Entity.collectAllColliders(this.player, this.level, this.player.getBoundingBox());
        return list.isEmpty() && this.player.getAvailableSpaceBelow(1.0) < 1.0;
    }
    
    public GameType getGameModeForPlayer() {
        return this.gameModeForPlayer;
    }
    
    public GameType getPreviousGameModeForPlayer() {
        return this.previousGameModeForPlayer;
    }
    
    public boolean isSurvival() {
        return this.gameModeForPlayer.isSurvival();
    }
    
    public boolean isCreative() {
        return this.gameModeForPlayer.isCreative();
    }
    
    public void tick() {
        this.gameTicks = (int)this.level.getLagCompensationTick();
        if (this.hasDelayedDestroy) {
            final BlockState blockState = this.level.getBlockStateIfLoaded(this.delayedDestroyPos);
            if (blockState == null || blockState.isAir()) {
                this.hasDelayedDestroy = false;
            }
            else {
                final float f = this.incrementDestroyProgress(blockState, this.delayedDestroyPos, this.delayedTickStart);
                if (f >= 1.0f) {
                    this.hasDelayedDestroy = false;
                    this.destroyBlock(this.delayedDestroyPos);
                }
            }
        }
        else if (this.isDestroyingBlock) {
            final BlockState blockState = this.level.getBlockStateIfLoaded(this.destroyPos);
            if (blockState == null) {
                this.isDestroyingBlock = false;
                return;
            }
            if (blockState.isAir()) {
                this.level.destroyBlockProgress(this.player.getId(), this.destroyPos, -1);
                this.lastSentState = -1;
                this.isDestroyingBlock = false;
            }
            else {
                this.incrementDestroyProgress(blockState, this.destroyPos, this.destroyProgressStart);
            }
        }
    }
    
    private float incrementDestroyProgress(final BlockState state, final BlockPos pos, final int startTick) {
        final int i = this.gameTicks - startTick;
        final float f = state.getDestroyProgress(this.player, this.player.level(), pos) * (i + 1);
        final int i2 = (int)(f * 10.0f);
        if (i2 != this.lastSentState) {
            this.level.destroyBlockProgress(this.player.getId(), pos, i2);
            this.lastSentState = i2;
        }
        return f;
    }
    
    private void debugLogging(final BlockPos pos, final boolean terminate, final int sequence, final String message) {
        if (SharedConstants.DEBUG_BLOCK_BREAK) {
            ServerPlayerGameMode.LOGGER.debug("Server ACK {} {} {} {}", sequence, pos, terminate, message);
        }
    }
    
    public void handleBlockBreakAction(final BlockPos pos, final ServerboundPlayerActionPacket.Action action, final Direction face, final int maxBuildHeight, final int sequence) {
        if (!this.player.isWithinBlockInteractionRange(pos, 1.0)) {
            return;
        }
        if (pos.getY() > maxBuildHeight) {
            this.player.connection.send(new ClientboundBlockUpdatePacket(pos, this.level.getBlockState(pos)));
            this.debugLogging(pos, false, sequence, "too high");
        }
        else if (action == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK) {
            if (!this.level.mayInteract(this.player, pos)) {
                CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK, pos, face, this.player.getInventory().getSelectedItem(), InteractionHand.MAIN_HAND, InteractSource.BREAK_BLOCK);
                this.player.connection.send(new ClientboundBlockUpdatePacket(pos, this.level.getBlockState(pos)));
                this.debugLogging(pos, false, sequence, "may not interact");
                this.capturedBlockEntity = true;
                return;
            }
            final PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK, pos, face, this.player.getInventory().getSelectedItem(), InteractionHand.MAIN_HAND, InteractSource.BREAK_BLOCK);
            if (event.isCancelled()) {
                this.capturedBlockEntity = true;
                return;
            }
            if (this.player.getAbilities().instabuild) {
                this.destroyAndAck(pos, sequence, "creative destroy");
                return;
            }
            if (this.player.getMainHandItem().is(Items.DEBUG_STICK) && ((DebugStickItem)Items.DEBUG_STICK).handleInteraction(this.player, this.level.getBlockState(pos), this.level, pos, false, this.player.getMainHandItem())) {
                return;
            }
            if (this.player.blockActionRestricted(this.level, pos, this.gameModeForPlayer)) {
                this.player.connection.send(new ClientboundBlockUpdatePacket(pos, this.level.getBlockState(pos)));
                this.debugLogging(pos, false, sequence, "block action restricted");
                return;
            }
            this.destroyProgressStart = this.gameTicks;
            float f = 1.0f;
            final BlockState blockState = this.level.getBlockState(pos);
            if (event.useInteractedBlock() != Event.Result.DENY && !blockState.isAir()) {
                EnchantmentHelper.onHitBlock(this.level, this.player.getMainHandItem(), this.player, this.player, EquipmentSlot.MAINHAND, Vec3.atCenterOf(pos), blockState, item -> this.player.onEquippedItemBroken(item, EquipmentSlot.MAINHAND));
                blockState.attack(this.level, pos, this.player);
                f = blockState.getDestroyProgress(this.player, this.player.level(), pos);
            }
            if (event.useItemInHand() == Event.Result.DENY) {
                return;
            }
            final BlockDamageEvent blockEvent = CraftEventFactory.callBlockDamageEvent(this.player, pos, face, this.player.getInventory().getSelectedItem(), f >= 1.0f);
            if (blockEvent.isCancelled()) {
                return;
            }
            if (blockEvent.getInstaBreak()) {
                f = 2.0f;
            }
            if (!blockState.isAir() && f >= 1.0f) {
                this.destroyAndAck(pos, sequence, "insta mine");
            }
            else {
                if (this.isDestroyingBlock) {
                    this.player.connection.send(new ClientboundBlockUpdatePacket(this.destroyPos, this.level.getBlockState(this.destroyPos)));
                    this.debugLogging(pos, false, sequence, "abort destroying since another started (client insta mine, server disagreed)");
                }
                this.isDestroyingBlock = true;
                this.destroyPos = pos.immutable();
                final int i = (int)(f * 10.0f);
                this.level.destroyBlockProgress(this.player.getId(), pos, i);
                this.debugLogging(pos, true, sequence, "actual start of destroying");
                this.lastSentState = i;
            }
        }
        else if (action == ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK) {
            if (pos.equals(this.destroyPos)) {
                final int i2 = this.gameTicks - this.destroyProgressStart;
                final BlockState blockStatex = this.level.getBlockState(pos);
                if (!blockStatex.isAir()) {
                    final float f2 = blockStatex.getDestroyProgress(this.player, this.player.level(), pos) * (i2 + 1);
                    if (f2 >= 0.7f) {
                        this.isDestroyingBlock = false;
                        this.level.destroyBlockProgress(this.player.getId(), pos, -1);
                        this.destroyAndAck(pos, sequence, "destroyed");
                        return;
                    }
                    if (!this.hasDelayedDestroy) {
                        this.isDestroyingBlock = false;
                        this.hasDelayedDestroy = true;
                        this.delayedDestroyPos = pos;
                        this.delayedTickStart = this.destroyProgressStart;
                    }
                }
            }
            this.debugLogging(pos, true, sequence, "stopped destroying");
        }
        else if (action == ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK) {
            this.isDestroyingBlock = false;
            if (!Objects.equals(this.destroyPos, pos) && !BlockPos.ZERO.equals(this.destroyPos)) {
                ServerPlayerGameMode.LOGGER.debug("Mismatch in destroy block pos: {} {}", this.destroyPos, pos);
                final BlockState type = this.level.getBlockStateIfLoaded(this.destroyPos);
                if (type != null) {
                    this.level.destroyBlockProgress(this.player.getId(), this.destroyPos, -1);
                    this.debugLogging(pos, true, sequence, "aborted mismatched destroying");
                }
                this.destroyPos = BlockPos.ZERO;
            }
            this.level.destroyBlockProgress(this.player.getId(), pos, -1);
            this.debugLogging(pos, true, sequence, "aborted destroying");
            CraftEventFactory.callBlockDamageAbortEvent(this.player, pos, this.player.getInventory().getSelectedItem());
        }
        this.level.chunkPacketBlockController.onPlayerLeftClickBlock(this, pos, action, face, maxBuildHeight, sequence);
    }
    
    public void destroyAndAck(final BlockPos pos, final int sequence, final String message) {
        if (this.destroyBlock(pos)) {
            this.debugLogging(pos, true, sequence, message);
        }
        else {
            this.player.connection.send(new ClientboundBlockUpdatePacket(pos, this.level.getBlockState(pos)));
            this.debugLogging(pos, false, sequence, message);
        }
    }
    
    public boolean destroyBlock(final BlockPos pos) {
        BlockState blockState = this.level.getBlockState(pos);
        final Block bblock = CraftBlock.at(this.level, pos);
        BlockBreakEvent event = null;
        if (this.player instanceof ServerPlayer) {
            final boolean canAttackBlock = !this.player.getMainHandItem().canDestroyBlock(blockState, this.level, pos, this.player);
            event = new BlockBreakEvent(bblock, this.player.getBukkitEntity());
            event.setCancelled(canAttackBlock);
            final BlockState updatedBlockState = this.level.getBlockState(pos);
            final net.minecraft.world.level.block.Block block = updatedBlockState.getBlock();
            if (!event.isCancelled() && !this.isCreative() && this.player.hasCorrectToolForDrops(block.defaultBlockState())) {
                final ItemStack itemInHand = this.player.getItemBySlot(EquipmentSlot.MAINHAND);
                event.setExpToDrop(block.getExpDrop(updatedBlockState, this.level, pos, itemInHand, true));
            }
            this.level.getCraftServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                if (canAttackBlock) {
                    return false;
                }
                if (!this.captureSentBlockEntities) {
                    final BlockEntity blockEntity = this.level.getBlockEntity(pos);
                    if (blockEntity != null) {
                        this.player.connection.send(blockEntity.getUpdatePacket());
                    }
                }
                else {
                    this.capturedBlockEntity = true;
                }
                return false;
            }
        }
        blockState = this.level.getBlockState(pos);
        if (blockState.isAir()) {
            return false;
        }
        final BlockEntity blockEntity2 = this.level.getBlockEntity(pos);
        final net.minecraft.world.level.block.Block block2 = blockState.getBlock();
        if (block2 instanceof GameMasterBlock && !this.player.canUseGameMasterBlocks() && (!(block2 instanceof CommandBlock) || !this.player.isCreative() || !this.player.getBukkitEntity().hasPermission("minecraft.commandblock"))) {
            this.level.sendBlockUpdated(pos, blockState, blockState, 3);
            return false;
        }
        if (this.player.blockActionRestricted(this.level, pos, this.gameModeForPlayer)) {
            return false;
        }
        final org.bukkit.block.BlockState state = bblock.getState();
        this.level.captureDrops = new ArrayList<ItemEntity>();
        final BlockState blockState2 = block2.playerWillDestroy(this.level, pos, blockState, this.player);
        final boolean flag = this.level.removeBlock(pos, false);
        if (SharedConstants.DEBUG_BLOCK_BREAK) {
            ServerPlayerGameMode.LOGGER.info("server broke {} {} -> {}", pos, blockState2, this.level.getBlockState(pos));
        }
        if (flag) {
            block2.destroy(this.level, pos, blockState2);
        }
        ItemStack mainHandStack = null;
        boolean isCorrectTool = false;
        if (!this.player.preventsBlockDrops()) {
            final ItemStack mainHandItem = this.player.getMainHandItem();
            final ItemStack itemStack = mainHandItem.copy();
            final boolean hasCorrectToolForDrops = this.player.hasCorrectToolForDrops(blockState2);
            mainHandStack = itemStack;
            isCorrectTool = hasCorrectToolForDrops;
            mainHandItem.mineBlock(this.level, blockState2, pos, this.player);
            if (flag && hasCorrectToolForDrops) {
                block2.playerDestroy(this.level, this.player, pos, blockState2, blockEntity2, itemStack, event.isDropItems(), false);
            }
        }
        final List<ItemEntity> itemsToDrop = this.level.captureDrops;
        this.level.captureDrops = null;
        if (event.isDropItems()) {
            CraftEventFactory.handleBlockDropItemEvent(bblock, state, this.player, itemsToDrop);
        }
        if (flag) {
            blockState.getBlock().popExperience(this.level, pos, event.getExpToDrop(), this.player);
        }
        if (mainHandStack != null && flag && isCorrectTool && event.isDropItems() && block2 instanceof BeehiveBlock && blockEntity2 instanceof BeehiveBlockEntity) {
            final BeehiveBlockEntity beehiveBlockEntity = (BeehiveBlockEntity)blockEntity2;
            CriteriaTriggers.BEE_NEST_DESTROYED.trigger(this.player, blockState, mainHandStack, beehiveBlockEntity.getOccupantCount());
        }
        return true;
    }
    
    public InteractionResult useItem(final ServerPlayer player, final Level level, final ItemStack stack, final InteractionHand hand) {
        if (this.gameModeForPlayer == GameType.SPECTATOR) {
            return InteractionResult.PASS;
        }
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.PASS;
        }
        final int count = stack.getCount();
        final int damageValue = stack.getDamageValue();
        final ItemStack stackBeforeUse = stack.copy();
        final InteractionResult interactionResult = stack.use(level, player, hand);
        ItemStack itemStack;
        if (interactionResult instanceof final InteractionResult.Success success) {
            itemStack = Objects.requireNonNullElse(success.heldItemTransformedTo(), player.getItemInHand(hand));
        }
        else {
            itemStack = player.getItemInHand(hand);
        }
        if (itemStack == stack && itemStack.getCount() == count && itemStack.getUseDuration(player) <= 0 && itemStack.getDamageValue() == damageValue) {
            return interactionResult;
        }
        if (interactionResult instanceof InteractionResult.Fail && itemStack.getUseDuration(player) > 0 && !player.isUsingItem()) {
            return interactionResult;
        }
        if (stack != itemStack) {
            player.setItemInHand(hand, itemStack);
        }
        if (itemStack.isEmpty()) {
            player.setItemInHand(hand, ItemStack.EMPTY);
        }
        if (!player.isUsingItem()) {
            if (MCUtil.clientPredictsInteraction(player, Blocks.AIR.defaultBlockState(), stackBeforeUse)) {
                player.inventoryMenu.forceHeldSlot(hand);
            }
            player.inventoryMenu.broadcastChanges();
        }
        return interactionResult;
    }
    
    public InteractionResult useItemOn(final ServerPlayer player, final Level level, final ItemStack stack, final InteractionHand hand, final BlockHitResult hitResult) {
        final BlockPos blockPos = hitResult.getBlockPos();
        final BlockState blockState = level.getBlockState(blockPos);
        boolean cancelledBlock = false;
        boolean cancelledItem = false;
        if (!blockState.getBlock().isEnabled(level.enabledFeatures())) {
            return InteractionResult.FAIL;
        }
        if (this.gameModeForPlayer == GameType.SPECTATOR) {
            final MenuProvider menuProvider = blockState.getMenuProvider(level, blockPos);
            cancelledBlock = !(menuProvider instanceof MenuProvider);
        }
        if (player.getCooldowns().isOnCooldown(stack)) {
            cancelledItem = true;
        }
        final PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, blockPos, hitResult.getDirection(), stack, cancelledBlock, cancelledItem, hand, hitResult.getLocation(), InteractSource.INTERACT_BLOCK);
        this.firedInteract = true;
        this.interactResult = (event.useItemInHand() == Event.Result.DENY);
        this.interactPosition = blockPos.immutable();
        this.interactHand = hand;
        this.interactItemStack = stack.copy();
        if (event.useInteractedBlock() == Event.Result.DENY) {
            if (blockState.getBlock() instanceof CakeBlock) {
                player.getBukkitEntity().sendHealthUpdate();
            }
            else if (blockState.is(Blocks.JIGSAW) || blockState.is(Blocks.STRUCTURE_BLOCK) || blockState.getBlock() instanceof CommandBlock) {
                player.connection.send(new ClientboundContainerClosePacket(this.player.containerMenu.containerId));
            }
            if (MCUtil.clientPredictsInteraction(this.player, blockState, stack)) {
                this.player.containerMenu.sendAllDataToRemote();
            }
            else {
                this.player.containerMenu.forceHeldSlot(hand);
            }
            this.player.resyncUsingItem(this.player);
            return (event.useItemInHand() != Event.Result.ALLOW) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (this.gameModeForPlayer == GameType.SPECTATOR) {
            final MenuProvider menuProvider2 = blockState.getMenuProvider(level, blockPos);
            if (menuProvider2 != null && player.openMenu(menuProvider2).isPresent()) {
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }
        else {
            final boolean flag = !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty();
            final boolean flag2 = player.isSecondaryUseActive() && flag;
            final ItemStack itemStack = stack.copy();
            if (!flag2) {
                final InteractionResult interactionResult = blockState.useItemOn(player.getItemInHand(hand), level, player, hand, hitResult);
                if (interactionResult.consumesAction()) {
                    CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(player, blockPos, itemStack);
                    return interactionResult;
                }
                if (interactionResult instanceof InteractionResult.TryEmptyHandInteraction && hand == InteractionHand.MAIN_HAND) {
                    final InteractionResult interactionResult2 = blockState.useWithoutItem(level, player, hitResult);
                    if (interactionResult2.consumesAction()) {
                        CriteriaTriggers.DEFAULT_BLOCK_USE.trigger(player, blockPos);
                        return interactionResult2;
                    }
                }
            }
            if (UniverseConfig.fixOffHandGhostBlocks && hand == InteractionHand.MAIN_HAND && !(player.getMainHandItem().getItem() instanceof BlockItem) && player.getOffhandItem().getItem() instanceof BlockItem) {
                return InteractionResult.PASS;
            }
            if (!stack.isEmpty() && !this.interactResult) {
                final UseOnContext useOnContext = new UseOnContext(player, hand, hitResult);
                InteractionResult interactionResult2;
                if (player.hasInfiniteMaterials()) {
                    final int count = stack.getCount();
                    interactionResult2 = stack.useOn(useOnContext);
                    stack.setCount(count);
                }
                else {
                    interactionResult2 = stack.useOn(useOnContext);
                }
                if (interactionResult2.consumesAction()) {
                    CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(player, blockPos, itemStack);
                }
                return interactionResult2;
            }
            if (this.interactResult && this.interactResult != cancelledItem) {
                this.player.resyncUsingItem(this.player);
            }
            return InteractionResult.PASS;
        }
    }
    
    public void setLevel(final ServerLevel level) {
        this.level = level;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
