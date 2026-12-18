// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.LightLayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class SnowLayerBlock extends Block
{
    public static final MapCodec<SnowLayerBlock> CODEC;
    public static final int MAX_HEIGHT = 8;
    public static final IntegerProperty LAYERS;
    private static final VoxelShape[] SHAPES;
    public static final int HEIGHT_IMPASSABLE = 5;
    
    public MapCodec<SnowLayerBlock> codec() {
        return SnowLayerBlock.CODEC;
    }
    
    protected SnowLayerBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)SnowLayerBlock.LAYERS, 1));
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return pathComputationType == PathComputationType.LAND && state.getValue((Property<Integer>)SnowLayerBlock.LAYERS) < 5;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SnowLayerBlock.SHAPES[state.getValue((Property<Integer>)SnowLayerBlock.LAYERS)];
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SnowLayerBlock.SHAPES[state.getValue((Property<Integer>)SnowLayerBlock.LAYERS) - 1];
    }
    
    @Override
    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return SnowLayerBlock.SHAPES[state.getValue((Property<Integer>)SnowLayerBlock.LAYERS)];
    }
    
    @Override
    protected VoxelShape getVisualShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SnowLayerBlock.SHAPES[state.getValue((Property<Integer>)SnowLayerBlock.LAYERS)];
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }
    
    @Override
    protected float getShadeBrightness(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return (state.getValue((Property<Integer>)SnowLayerBlock.LAYERS) == 8) ? 0.2f : 1.0f;
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos.below());
        return !blockState.is(BlockTags.SNOW_LAYER_CANNOT_SURVIVE_ON) && (blockState.is(BlockTags.SNOW_LAYER_CAN_SURVIVE_ON) || Block.isFaceFull(blockState.getCollisionShape(level, pos.below()), Direction.UP) || (blockState.is(this) && blockState.getValue((Property<Integer>)SnowLayerBlock.LAYERS) == 8));
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return state.canSurvive(level, pos) ? super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random) : Blocks.AIR.defaultBlockState();
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.getBrightness(LightLayer.BLOCK, pos) > 11) {
            if (CraftEventFactory.callBlockFadeEvent(level, pos, Blocks.AIR.defaultBlockState()).isCancelled()) {
                return;
            }
            Block.dropResources(state, level, pos);
            level.removeBlock(pos, false);
        }
    }
    
    @Override
    protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        final int layersValue = state.getValue((Property<Integer>)SnowLayerBlock.LAYERS);
        return (!useContext.getItemInHand().is(this.asItem()) || layersValue >= 8) ? (layersValue == 1) : (!useContext.replacingClickedOnBlock() || useContext.getClickedFace() == Direction.UP);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
        if (blockState.is(this)) {
            final int layersValue = blockState.getValue((Property<Integer>)SnowLayerBlock.LAYERS);
            return ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)SnowLayerBlock.LAYERS, Math.min(8, layersValue + 1));
        }
        return super.getStateForPlacement(context);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SnowLayerBlock.LAYERS);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SnowLayerBlock::new);
        LAYERS = BlockStateProperties.LAYERS;
        SHAPES = Block.boxes(8, i -> Block.column(16.0, 0.0, i * 2));
    }
}
