// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import java.util.Map;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.component.TypedEntityData;
import org.bukkit.event.Event;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.block.BlockCanBuildEvent;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;
import org.bukkit.event.block.BlockPlaceEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.advancements.CriteriaTriggers;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.apache.logging.log4j.LogManager;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.craftbukkit.block.CraftBlockState;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

public class BlockItem extends Item
{
    @Deprecated
    private final Block block;
    
    public BlockItem(final Block block, final Properties properties) {
        super(properties);
        this.block = block;
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final InteractionResult interactionResult = this.place(new BlockPlaceContext(context));
        return (!interactionResult.consumesAction() && context.getItemInHand().has(DataComponents.CONSUMABLE)) ? super.use(context.getLevel(), context.getPlayer(), context.getHand()) : interactionResult;
    }
    
    public InteractionResult place(final BlockPlaceContext context) {
        if (!this.getBlock().isEnabled(context.getLevel().enabledFeatures())) {
            return InteractionResult.FAIL;
        }
        if (!context.canPlace()) {
            return InteractionResult.FAIL;
        }
        final BlockPlaceContext blockPlaceContext = this.updatePlacementContext(context);
        if (blockPlaceContext == null) {
            return InteractionResult.FAIL;
        }
        final BlockState placementState = this.getPlacementState(blockPlaceContext);
        org.bukkit.block.BlockState bukkitState = null;
        if (this instanceof PlaceOnWaterBlockItem || this instanceof SolidBucketItem) {
            bukkitState = CraftBlockStates.getBlockState(blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos());
        }
        final org.bukkit.block.BlockState oldBukkitState = (bukkitState != null) ? bukkitState : CraftBlockStates.getBlockState(blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos());
        if (placementState == null) {
            return InteractionResult.FAIL;
        }
        if (!this.placeBlock(blockPlaceContext, placementState)) {
            return InteractionResult.FAIL;
        }
        final BlockPos clickedPos = blockPlaceContext.getClickedPos();
        final Level level = blockPlaceContext.getLevel();
        final Player player = blockPlaceContext.getPlayer();
        final ItemStack itemInHand = blockPlaceContext.getItemInHand();
        BlockState blockState = level.getBlockState(clickedPos);
        if (blockState.is(placementState.getBlock())) {
            blockState = this.updateBlockStateFromTag(clickedPos, level, itemInHand, blockState);
            try {
                this.updateCustomBlockEntityTag(clickedPos, level, player, itemInHand, blockState);
                updateBlockEntityComponents(level, clickedPos, itemInHand);
            }
            catch (final Exception ex) {
                ((CraftBlockState)oldBukkitState).revertPlace();
                if (player instanceof final ServerPlayer serverPlayer) {
                    LogManager.getLogger().error("Player {} tried placing invalid block", player.getScoreboardName(), ex);
                    serverPlayer.getBukkitEntity().kickPlayer("Packet processing error");
                    return InteractionResult.FAIL;
                }
                throw ex;
            }
            blockState.getBlock().setPlacedBy(level, clickedPos, blockState, player, itemInHand);
            if (bukkitState != null) {
                final BlockPlaceEvent placeEvent = CraftEventFactory.callBlockPlaceEvent((ServerLevel)level, player, blockPlaceContext.getHand(), bukkitState, clickedPos);
                if (placeEvent != null && (placeEvent.isCancelled() || !placeEvent.canBuild())) {
                    ((CraftBlockState)bukkitState).revertPlace();
                    player.containerMenu.forceHeldSlot(blockPlaceContext.getHand());
                    return InteractionResult.FAIL;
                }
            }
            if (player instanceof final ServerPlayer serverPlayer2) {
                CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer2, clickedPos, itemInHand);
            }
        }
        final SoundType soundType = blockState.getSoundType();
        if (player == null) {
            level.playSound(player, clickedPos, this.getPlaceSound(blockState), SoundSource.BLOCKS, (soundType.getVolume() + 1.0f) / 2.0f, soundType.getPitch() * 0.8f);
        }
        level.gameEvent(GameEvent.BLOCK_PLACE, clickedPos, GameEvent.Context.of(player, blockState));
        itemInHand.consume(1, player);
        return InteractionResult.SUCCESS.configurePaper(e -> e.placedBlockAt(clickedPos.immutable()));
    }
    
    protected SoundEvent getPlaceSound(final BlockState state) {
        return state.getSoundType().getPlaceSound();
    }
    
    public BlockPlaceContext updatePlacementContext(final BlockPlaceContext context) {
        return context;
    }
    
    private static void updateBlockEntityComponents(final Level level, final BlockPos pos, final ItemStack stack) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity != null) {
            blockEntity.applyComponentsFromItemStack(stack);
            blockEntity.setChanged();
        }
    }
    
    protected boolean updateCustomBlockEntityTag(final BlockPos pos, final Level level, final Player player, final ItemStack stack, final BlockState state) {
        return updateCustomBlockEntityTag(level, player, pos, stack);
    }
    
    protected BlockState getPlacementState(final BlockPlaceContext context) {
        final BlockState stateForPlacement = this.getBlock().getStateForPlacement(context);
        return (stateForPlacement != null && this.canPlace(context, stateForPlacement)) ? stateForPlacement : null;
    }
    
    private BlockState updateBlockStateFromTag(final BlockPos pos, final Level level, final ItemStack stack, final BlockState state) {
        final BlockItemStateProperties blockItemStateProperties = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        if (blockItemStateProperties.isEmpty()) {
            return state;
        }
        final BlockState blockState = blockItemStateProperties.apply(state);
        if (blockState != state) {
            level.setBlock(pos, blockState, 2);
        }
        return blockState;
    }
    
    protected boolean canPlace(final BlockPlaceContext context, final BlockState state) {
        final Player player = context.getPlayer();
        final Level world = context.getLevel();
        final boolean canBuild = (!this.mustSurvive() || state.canSurvive(world, context.getClickedPos())) && world.checkEntityCollision(state, player, CollisionContext.placementContext(player), context.getClickedPos(), true);
        final org.bukkit.entity.Player bukkitPlayer = (context.getPlayer() instanceof ServerPlayer) ? ((org.bukkit.entity.Player)context.getPlayer().getBukkitEntity()) : null;
        final BlockCanBuildEvent event = new BlockCanBuildEvent(CraftBlock.at(world, context.getClickedPos()), bukkitPlayer, CraftBlockData.fromData(state), canBuild, CraftEquipmentSlot.getHand(context.getHand()));
        world.getCraftServer().getPluginManager().callEvent(event);
        return event.isBuildable();
    }
    
    protected boolean mustSurvive() {
        return true;
    }
    
    protected boolean placeBlock(final BlockPlaceContext context, final BlockState state) {
        return context.getLevel().setBlock(context.getClickedPos(), state, 11);
    }
    
    public static boolean updateCustomBlockEntityTag(final Level level, final Player player, final BlockPos pos, final ItemStack stack) {
        if (level.isClientSide()) {
            return false;
        }
        final TypedEntityData<BlockEntityType<?>> typedEntityData = stack.get((DataComponentType<? extends TypedEntityData<BlockEntityType<?>>>)DataComponents.BLOCK_ENTITY_DATA);
        if (typedEntityData != null) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity != null) {
                final BlockEntityType<?> type = blockEntity.getType();
                return type == typedEntityData.type() && (!type.onlyOpCanSetNbt() || (player != null && (player.canUseGameMasterBlocks() || (player.getAbilities().instabuild && player.getBukkitEntity().hasPermission("minecraft.nbt.place"))))) && typedEntityData.loadInto(blockEntity, level.registryAccess());
            }
        }
        return false;
    }
    
    @Override
    public boolean shouldPrintOpWarning(final ItemStack stack, final Player player) {
        if (player != null && player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            final TypedEntityData<BlockEntityType<?>> typedEntityData = stack.get((DataComponentType<? extends TypedEntityData<BlockEntityType<?>>>)DataComponents.BLOCK_ENTITY_DATA);
            if (typedEntityData != null) {
                return typedEntityData.type().onlyOpCanSetNbt();
            }
        }
        return false;
    }
    
    public Block getBlock() {
        return this.block;
    }
    
    public void registerBlocks(final Map<Block, Item> blockToItemMap, final Item item) {
        blockToItemMap.put(this.getBlock(), item);
    }
    
    @Override
    public boolean canFitInsideContainerItems() {
        return !(this.getBlock() instanceof ShulkerBoxBlock);
    }
    
    @Override
    public void onDestroyed(final ItemEntity itemEntity) {
        final ItemContainerContents itemContainerContents = itemEntity.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        if (itemContainerContents != null) {
            ItemUtils.onContainerDestroyed(itemEntity, itemContainerContents.nonEmptyItemsCopy());
        }
    }
    
    public static void setBlockEntityData(final ItemStack stack, final BlockEntityType<?> blockEntityType, final TagValueOutput output) {
        output.discard("id");
        if (output.isEmpty()) {
            stack.remove((DataComponentType<?>)DataComponents.BLOCK_ENTITY_DATA);
        }
        else {
            BlockEntity.addEntityType(output, blockEntityType);
            stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(blockEntityType, output.buildResult()));
        }
    }
    
    @Override
    public FeatureFlagSet requiredFeatures() {
        return this.getBlock().requiredFeatures();
    }
}
