// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.stats.Stats;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ChestMenu;
import purpur.PurpurConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;

public class EnderChestBlock extends AbstractChestBlock<EnderChestBlockEntity> implements SimpleWaterloggedBlock
{
    public static final MapCodec<EnderChestBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final BooleanProperty WATERLOGGED;
    private static final VoxelShape SHAPE;
    private static final Component CONTAINER_TITLE;
    
    public MapCodec<EnderChestBlock> codec() {
        return EnderChestBlock.CODEC;
    }
    
    protected EnderChestBlock(final Properties properties) {
        super(properties, () -> BlockEntityType.ENDER_CHEST);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(EnderChestBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)EnderChestBlock.WATERLOGGED, false));
    }
    
    @Override
    public DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combine(final BlockState state, final Level level, final BlockPos pos, final boolean override) {
        return DoubleBlockCombiner.Combiner::acceptNone;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return EnderChestBlock.SHAPE;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(EnderChestBlock.FACING, context.getHorizontalDirection().getOpposite())).setValue((Property<Comparable>)EnderChestBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        final PlayerEnderChestContainer enderChestInventory = player.getEnderChestInventory();
        if (enderChestInventory != null) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final EnderChestBlockEntity enderChestBlockEntity) {
                final BlockPos blockPos = pos.above();
                if (level.getBlockState(blockPos).isRedstoneConductor(level, blockPos)) {
                    return InteractionResult.SUCCESS;
                }
                enderChestInventory.setActiveChest(enderChestBlockEntity);
                if (level instanceof final ServerLevel serverLevel) {
                    if (player.openMenu(new SimpleMenuProvider((syncId, inventory, playerx) -> {
                        if (PurpurConfig.enderChestSixRows) {
                            if (PurpurConfig.enderChestPermissionRows) {
                                final CraftHumanEntity bukkitPlayer = player.getBukkitEntity();
                                if (bukkitPlayer.hasPermission("purpur.enderchest.rows.six")) {
                                    player.sixRowEnderchestSlotCount = 54;
                                    return ChestMenu.sixRows(syncId, inventory, enderChestInventory);
                                }
                                else if (bukkitPlayer.hasPermission("purpur.enderchest.rows.five")) {
                                    player.sixRowEnderchestSlotCount = 45;
                                    return ChestMenu.fiveRows(syncId, inventory, enderChestInventory);
                                }
                                else if (bukkitPlayer.hasPermission("purpur.enderchest.rows.four")) {
                                    player.sixRowEnderchestSlotCount = 36;
                                    return ChestMenu.fourRows(syncId, inventory, enderChestInventory);
                                }
                                else if (bukkitPlayer.hasPermission("purpur.enderchest.rows.three")) {
                                    player.sixRowEnderchestSlotCount = 27;
                                    return ChestMenu.threeRows(syncId, inventory, enderChestInventory);
                                }
                                else if (bukkitPlayer.hasPermission("purpur.enderchest.rows.two")) {
                                    player.sixRowEnderchestSlotCount = 18;
                                    return ChestMenu.twoRows(syncId, inventory, enderChestInventory);
                                }
                                else if (bukkitPlayer.hasPermission("purpur.enderchest.rows.one")) {
                                    player.sixRowEnderchestSlotCount = 9;
                                    return ChestMenu.oneRow(syncId, inventory, enderChestInventory);
                                }
                            }
                            player.sixRowEnderchestSlotCount = -1;
                            return ChestMenu.sixRows(syncId, inventory, enderChestInventory);
                        }
                        else {
                            return ChestMenu.threeRows(syncId, inventory, enderChestInventory);
                        }
                    }, EnderChestBlock.CONTAINER_TITLE)).isPresent()) {
                        player.awardStat(Stats.OPEN_ENDERCHEST);
                        PiglinAi.angerNearbyPiglins(serverLevel, player, true);
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new EnderChestBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return level.isClientSide() ? BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.ENDER_CHEST, EnderChestBlockEntity::lidAnimateTick) : null;
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        for (int i = 0; i < 3; ++i) {
            final int i2 = random.nextInt(2) * 2 - 1;
            final int i3 = random.nextInt(2) * 2 - 1;
            final double d = pos.getX() + 0.5 + 0.25 * i2;
            final double d2 = pos.getY() + random.nextFloat();
            final double d3 = pos.getZ() + 0.5 + 0.25 * i3;
            final double d4 = random.nextFloat() * i2;
            final double d5 = (random.nextFloat() - 0.5) * 0.125;
            final double d6 = random.nextFloat() * i3;
            level.addParticle(ParticleTypes.PORTAL, d, d2, d3, d4, d5, d6);
        }
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(EnderChestBlock.FACING, rotation.rotate(state.getValue(EnderChestBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(EnderChestBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EnderChestBlock.FACING, EnderChestBlock.WATERLOGGED);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)EnderChestBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)EnderChestBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final EnderChestBlockEntity enderChestBlockEntity) {
            enderChestBlockEntity.recheckOpen();
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(EnderChestBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE = Block.column(14.0, 0.0, 14.0);
        CONTAINER_TITLE = Component.translatable("container.enderchest");
    }
}
