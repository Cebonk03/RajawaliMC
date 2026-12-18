// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.util.ByIdMap;
import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class CopperGolemStatueBlock extends BaseEntityBlock implements SimpleWaterloggedBlock
{
    public static final MapCodec<CopperGolemStatueBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final EnumProperty<Pose> POSE;
    public static final BooleanProperty WATERLOGGED;
    private static final VoxelShape SHAPE;
    private final WeatheringCopper.WeatherState weatheringState;
    
    public MapCodec<? extends CopperGolemStatueBlock> codec() {
        return CopperGolemStatueBlock.CODEC;
    }
    
    public CopperGolemStatueBlock(final WeatheringCopper.WeatherState weatheringState, final Properties properties) {
        super(properties);
        this.weatheringState = weatheringState;
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(CopperGolemStatueBlock.FACING, Direction.NORTH)).setValue(CopperGolemStatueBlock.POSE, Pose.STANDING)).setValue((Property<Comparable>)CopperGolemStatueBlock.WATERLOGGED, false));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CopperGolemStatueBlock.FACING, CopperGolemStatueBlock.POSE, CopperGolemStatueBlock.WATERLOGGED);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(CopperGolemStatueBlock.FACING, context.getHorizontalDirection().getOpposite())).setValue((Property<Comparable>)CopperGolemStatueBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(CopperGolemStatueBlock.FACING, rotation.rotate(state.getValue(CopperGolemStatueBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(CopperGolemStatueBlock.FACING)));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return CopperGolemStatueBlock.SHAPE;
    }
    
    public WeatheringCopper.WeatherState getWeatheringState() {
        return this.weatheringState;
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (stack.is(ItemTags.AXES)) {
            return InteractionResult.PASS;
        }
        return this.updatePose(level, state, pos, player);
    }
    
    InteractionResult updatePose(final Level level, final BlockState state, final BlockPos pos, final Player player) {
        final BlockState newState = ((StateHolder<O, BlockState>)state).setValue(CopperGolemStatueBlock.POSE, state.getValue(CopperGolemStatueBlock.POSE).getNextPose());
        if (!CraftEventFactory.callEntityChangeBlockEvent(player, pos, newState)) {
            return InteractionResult.PASS;
        }
        level.playSound(null, pos, SoundEvents.COPPER_GOLEM_BECOME_STATUE, SoundSource.BLOCKS);
        level.setBlock(pos, newState, 3);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return pathComputationType == PathComputationType.WATER && state.getFluidState().is(FluidTags.WATER);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new CopperGolemStatueBlockEntity(pos, state);
    }
    
    public boolean shouldChangedStateKeepBlockEntity(final BlockState state) {
        return state.is(BlockTags.COPPER_GOLEM_STATUES);
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return state.getValue(CopperGolemStatueBlock.POSE).ordinal() + 1;
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        ItemStack itemStack;
        if (blockEntity instanceof final CopperGolemStatueBlockEntity copperGolemStatueBlockEntity) {
            itemStack = copperGolemStatueBlockEntity.getItem(this.asItem().getDefaultInstance(), state.getValue(CopperGolemStatueBlock.POSE));
        }
        else {
            itemStack = super.getCloneItemStack(level, pos, state, includeData);
        }
        return itemStack;
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        level.updateNeighbourForOutputSignal(pos, state.getBlock());
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)CopperGolemStatueBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)CopperGolemStatueBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WeatheringCopper.WeatherState.CODEC.fieldOf("weathering_state").forGetter(CopperGolemStatueBlock::getWeatheringState), BlockBehaviour.propertiesCodec()).apply(instance, CopperGolemStatueBlock::new));
        FACING = BlockStateProperties.HORIZONTAL_FACING;
        POSE = BlockStateProperties.COPPER_GOLEM_POSE;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE = Block.column(10.0, 0.0, 14.0);
    }
    
    public enum Pose implements StringRepresentable
    {
        STANDING("standing"), 
        SITTING("sitting"), 
        RUNNING("running"), 
        STAR("star");
        
        public static final IntFunction<Pose> BY_ID;
        public static final Codec<Pose> CODEC;
        private final String name;
        
        private Pose(final String name) {
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        public Pose getNextPose() {
            return Pose.BY_ID.apply(this.ordinal() + 1);
        }
        
        static {
            BY_ID = ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            CODEC = StringRepresentable.fromEnum(Pose::values);
        }
    }
}
