// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import com.google.common.collect.Maps;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.level.block.state.StateDefinition;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import net.minecraft.world.level.Explosion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class FenceGateBlock extends HorizontalDirectionalBlock
{
    public static final MapCodec<FenceGateBlock> CODEC;
    public static final BooleanProperty OPEN;
    public static final BooleanProperty POWERED;
    public static final BooleanProperty IN_WALL;
    private static final Map<Direction.Axis, VoxelShape> SHAPES;
    private static final Map<Direction.Axis, VoxelShape> SHAPES_WALL;
    private static final Map<Direction.Axis, VoxelShape> SHAPE_COLLISION;
    private static final Map<Direction.Axis, VoxelShape> SHAPE_SUPPORT;
    private static final Map<Direction.Axis, VoxelShape> SHAPE_OCCLUSION;
    private static final Map<Direction.Axis, VoxelShape> SHAPE_OCCLUSION_WALL;
    private final WoodType type;
    
    public MapCodec<FenceGateBlock> codec() {
        return FenceGateBlock.CODEC;
    }
    
    public FenceGateBlock(final WoodType type, final Properties properties) {
        super(properties.sound(type.soundType()));
        this.type = type;
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)FenceGateBlock.OPEN, false)).setValue((Property<Comparable>)FenceGateBlock.POWERED, false)).setValue((Property<Comparable>)FenceGateBlock.IN_WALL, false));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        final Direction.Axis axis = state.getValue(HorizontalDirectionalBlock.FACING).getAxis();
        return (state.getValue((Property<Boolean>)FenceGateBlock.IN_WALL) ? FenceGateBlock.SHAPES_WALL : FenceGateBlock.SHAPES).get(axis);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        final Direction.Axis axis = direction.getAxis();
        if (state.getValue(HorizontalDirectionalBlock.FACING).getClockWise().getAxis() != axis) {
            return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        }
        final boolean flag = this.isWall(neighborState) || this.isWall(level.getBlockState(pos.relative(direction.getOpposite())));
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)FenceGateBlock.IN_WALL, flag);
    }
    
    @Override
    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        final Direction.Axis axis = state.getValue(HorizontalDirectionalBlock.FACING).getAxis();
        return state.getValue((Property<Boolean>)FenceGateBlock.OPEN) ? Shapes.empty() : FenceGateBlock.SHAPE_SUPPORT.get(axis);
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        final Direction.Axis axis = state.getValue(HorizontalDirectionalBlock.FACING).getAxis();
        return state.getValue((Property<Boolean>)FenceGateBlock.OPEN) ? Shapes.empty() : FenceGateBlock.SHAPE_COLLISION.get(axis);
    }
    
    @Override
    protected VoxelShape getOcclusionShape(final BlockState state) {
        final Direction.Axis axis = state.getValue(HorizontalDirectionalBlock.FACING).getAxis();
        return (state.getValue((Property<Boolean>)FenceGateBlock.IN_WALL) ? FenceGateBlock.SHAPE_OCCLUSION_WALL : FenceGateBlock.SHAPE_OCCLUSION).get(axis);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        switch (pathComputationType) {
            case LAND: {
                return state.getValue((Property<Boolean>)FenceGateBlock.OPEN);
            }
            case WATER: {
                return false;
            }
            case AIR: {
                return state.getValue((Property<Boolean>)FenceGateBlock.OPEN);
            }
            default: {
                return false;
            }
        }
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final boolean hasNeighborSignal = level.hasNeighborSignal(clickedPos);
        final Direction horizontalDirection = context.getHorizontalDirection();
        final Direction.Axis axis = horizontalDirection.getAxis();
        final boolean flag = (axis == Direction.Axis.Z && (this.isWall(level.getBlockState(clickedPos.west())) || this.isWall(level.getBlockState(clickedPos.east())))) || (axis == Direction.Axis.X && (this.isWall(level.getBlockState(clickedPos.north())) || this.isWall(level.getBlockState(clickedPos.south()))));
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(HorizontalDirectionalBlock.FACING, horizontalDirection)).setValue((Property<Comparable>)FenceGateBlock.OPEN, hasNeighborSignal)).setValue((Property<Comparable>)FenceGateBlock.POWERED, hasNeighborSignal)).setValue((Property<Comparable>)FenceGateBlock.IN_WALL, flag);
    }
    
    private boolean isWall(final BlockState state) {
        return state.is(BlockTags.WALLS);
    }
    
    @Override
    protected InteractionResult useWithoutItem(BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (state.getValue((Property<Boolean>)FenceGateBlock.OPEN)) {
            state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)FenceGateBlock.OPEN, false);
            level.setBlock(pos, state, 10);
        }
        else {
            final Direction direction = player.getDirection();
            if (state.getValue(HorizontalDirectionalBlock.FACING) == direction.getOpposite()) {
                state = ((StateHolder<O, BlockState>)state).setValue(HorizontalDirectionalBlock.FACING, direction);
            }
            state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)FenceGateBlock.OPEN, true);
            level.setBlock(pos, state, 10);
        }
        final boolean openValue = state.getValue((Property<Boolean>)FenceGateBlock.OPEN);
        level.playSound(player, pos, openValue ? this.type.fenceGateOpen() : this.type.fenceGateClose(), SoundSource.BLOCKS, 1.0f, level.getRandom().nextFloat() * 0.1f + 0.9f);
        level.gameEvent(player, openValue ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> dropConsumer) {
        if (explosion.canTriggerBlocks() && !state.getValue((Property<Boolean>)FenceGateBlock.POWERED)) {
            final boolean openValue = state.getValue((Property<Boolean>)FenceGateBlock.OPEN);
            level.setBlockAndUpdate(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)FenceGateBlock.OPEN, !openValue));
            level.playSound(null, pos, openValue ? this.type.fenceGateClose() : this.type.fenceGateOpen(), SoundSource.BLOCKS, 1.0f, level.getRandom().nextFloat() * 0.1f + 0.9f);
            level.gameEvent(openValue ? GameEvent.BLOCK_CLOSE : GameEvent.BLOCK_OPEN, pos, GameEvent.Context.of(state));
        }
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (!level.isClientSide()) {
            boolean hasNeighborSignal = level.hasNeighborSignal(pos);
            final boolean oldPowered = state.getValue((Property<Boolean>)FenceGateBlock.POWERED);
            if (oldPowered != hasNeighborSignal) {
                final int newPower = hasNeighborSignal ? 15 : 0;
                final int oldPower = oldPowered ? 15 : 0;
                final org.bukkit.block.Block bukkitBlock = CraftBlock.at(level, pos);
                final BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(bukkitBlock, oldPower, newPower);
                level.getCraftServer().getPluginManager().callEvent(eventRedstone);
                hasNeighborSignal = (eventRedstone.getNewCurrent() > 0);
            }
            if (state.getValue((Property<Boolean>)FenceGateBlock.POWERED) != hasNeighborSignal) {
                level.setBlock(pos, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)FenceGateBlock.POWERED, hasNeighborSignal)).setValue((Property<Comparable>)FenceGateBlock.OPEN, hasNeighborSignal), 2);
                if (state.getValue((Property<Boolean>)FenceGateBlock.OPEN) != hasNeighborSignal) {
                    level.playSound(null, pos, hasNeighborSignal ? this.type.fenceGateOpen() : this.type.fenceGateClose(), SoundSource.BLOCKS, 1.0f, level.getRandom().nextFloat() * 0.1f + 0.9f);
                    level.gameEvent(null, hasNeighborSignal ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
                }
            }
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, FenceGateBlock.OPEN, FenceGateBlock.POWERED, FenceGateBlock.IN_WALL);
    }
    
    public static boolean connectsToDirection(final BlockState state, final Direction direction) {
        return state.getValue(HorizontalDirectionalBlock.FACING).getAxis() == direction.getClockWise().getAxis();
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WoodType.CODEC.fieldOf("wood_type").forGetter(fenceGateBlock -> fenceGateBlock.type), BlockBehaviour.propertiesCodec()).apply(instance, FenceGateBlock::new));
        OPEN = BlockStateProperties.OPEN;
        POWERED = BlockStateProperties.POWERED;
        IN_WALL = BlockStateProperties.IN_WALL;
        SHAPES = Shapes.rotateHorizontalAxis(Block.cube(16.0, 16.0, 4.0));
        SHAPES_WALL = Maps.newEnumMap((Map<Enum, ?>)Util.mapValues((Map<K, VoxelShape>)FenceGateBlock.SHAPES, voxelShape -> Shapes.join(voxelShape, Block.column(16.0, 13.0, 16.0), BooleanOp.ONLY_FIRST)));
        SHAPE_COLLISION = Shapes.rotateHorizontalAxis(Block.column(16.0, 4.0, 0.0, 24.0));
        SHAPE_SUPPORT = Shapes.rotateHorizontalAxis(Block.column(16.0, 4.0, 5.0, 24.0));
        SHAPE_OCCLUSION = Shapes.rotateHorizontalAxis(Shapes.or(Block.box(0.0, 5.0, 7.0, 2.0, 16.0, 9.0), Block.box(14.0, 5.0, 7.0, 16.0, 16.0, 9.0)));
        SHAPE_OCCLUSION_WALL = Maps.newEnumMap((Map<Enum, ?>)Util.mapValues((Map<K, VoxelShape>)FenceGateBlock.SHAPE_OCCLUSION, voxelShape -> voxelShape.move(0.0, -0.1875, 0.0).optimize()));
    }
}
