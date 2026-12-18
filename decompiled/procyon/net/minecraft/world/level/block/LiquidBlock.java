// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.mojang.serialization.DataResult;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.sounds.SoundEvent;
import java.util.Optional;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import java.util.Collections;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import com.google.common.collect.Lists;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.Direction;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.material.FluidState;
import java.util.List;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.material.FlowingFluid;
import com.mojang.serialization.Codec;

public class LiquidBlock extends Block implements BucketPickup
{
    private static final Codec<FlowingFluid> FLOWING_FLUID;
    public static final MapCodec<LiquidBlock> CODEC;
    public static final IntegerProperty LEVEL;
    protected final FlowingFluid fluid;
    private final List<FluidState> stateCache;
    public static final VoxelShape SHAPE_STABLE;
    public static final ImmutableList<Direction> POSSIBLE_FLOW_DIRECTIONS;
    public static final Direction[] POSSIBLE_FLOW_DIRECTIONS_ARR;
    
    public MapCodec<LiquidBlock> codec() {
        return LiquidBlock.CODEC;
    }
    
    protected LiquidBlock(final FlowingFluid fluid, final Properties properties) {
        super(properties);
        this.fluid = fluid;
        (this.stateCache = (List<FluidState>)Lists.newArrayList()).add(fluid.getSource(false));
        for (int i = 1; i < 8; ++i) {
            this.stateCache.add(fluid.getFlowing(8 - i, false));
        }
        this.stateCache.add(fluid.getFlowing(8, true));
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)LiquidBlock.LEVEL, 0));
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        if (context.alwaysCollideWithFluid()) {
            return Shapes.block();
        }
        return (context.isAbove(LiquidBlock.SHAPE_STABLE, pos, true) && state.getValue((Property<Integer>)LiquidBlock.LEVEL) == 0 && context.canStandOnFluid(level.getFluidState(pos.above()), state.getFluidState())) ? LiquidBlock.SHAPE_STABLE : Shapes.empty();
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return state.getFluidState().isRandomlyTicking();
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        state.getFluidState().randomTick(level, pos, random);
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return false;
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return !this.fluid.is(FluidTags.LAVA);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        final int levelValue = state.getValue((Property<Integer>)LiquidBlock.LEVEL);
        return this.stateCache.get(Math.min(levelValue, 8));
    }
    
    @Override
    protected boolean skipRendering(final BlockState state, final BlockState adjacentBlockState, final Direction side) {
        return adjacentBlockState.getFluidState().getType().isSame(this.fluid);
    }
    
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.INVISIBLE;
    }
    
    @Override
    protected List<ItemStack> getDrops(final BlockState state, final LootParams.Builder params) {
        return Collections.emptyList();
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return Shapes.empty();
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (this.shouldSpreadLiquid(level, pos, state)) {
            level.scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(level, pos));
        }
    }
    
    public int getFlowSpeed(final Level level, final BlockPos pos) {
        final int fluidTickDelay = this.fluid.getTickDelay(level);
        if (fluidTickDelay != level.paperConfig().environment.waterOverLavaFlowSpeed && BuiltInRegistries.FLUID.wrapAsHolder(this.fluid).is((TagKey<FlowingFluid>)FluidTags.WATER) && (isLava(level, pos.north()) || isLava(level, pos.south()) || isLava(level, pos.west()) || isLava(level, pos.east()))) {
            return level.paperConfig().environment.waterOverLavaFlowSpeed;
        }
        return fluidTickDelay;
    }
    
    private static boolean isLava(final Level level, final BlockPos pos) {
        final FluidState fluidState = level.getFluidIfLoaded(pos);
        return fluidState != null && fluidState.is(FluidTags.LAVA);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getFluidState().isSource() || neighborState.getFluidState().isSource()) {
            scheduledTickAccess.scheduleTick(pos, state.getFluidState().getType(), this.fluid.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (this.shouldSpreadLiquid(level, pos, state)) {
            level.scheduleTick(pos, state.getFluidState().getType(), this.getFlowSpeed(level, pos));
        }
    }
    
    private boolean shouldSpreadLiquid(final Level level, final BlockPos pos, final BlockState state) {
        if (this.fluid.is(FluidTags.LAVA)) {
            final FluidState fluidState = level.getFluidState(pos);
            final boolean isSoulSoil = level.getBlockState(pos.below()).is(Blocks.SOUL_SOIL);
            for (final Direction direction : LiquidBlock.POSSIBLE_FLOW_DIRECTIONS_ARR) {
                final BlockPos blockPos = pos.relative(direction.getOpposite());
                final BlockState blockState = level.getBlockState(blockPos);
                if (blockState.getFluidState().is(FluidTags.WATER)) {
                    final Block block = fluidState.isSource() ? Blocks.OBSIDIAN : Blocks.COBBLESTONE;
                    if (CraftEventFactory.handleBlockFormEvent(level, pos, block.defaultBlockState(), 3)) {
                        this.fizz(level, pos);
                    }
                    return false;
                }
                if (isSoulSoil && blockState.is(Blocks.BLUE_ICE)) {
                    if (CraftEventFactory.handleBlockFormEvent(level, pos, Blocks.BASALT.defaultBlockState(), 3)) {
                        this.fizz(level, pos);
                    }
                    return false;
                }
            }
        }
        return true;
    }
    
    private void fizz(final LevelAccessor level, final BlockPos pos) {
        level.levelEvent(1501, pos, 0);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LiquidBlock.LEVEL);
    }
    
    @Override
    public ItemStack pickupBlock(final LivingEntity owner, final LevelAccessor level, final BlockPos pos, final BlockState state) {
        if (state.getValue((Property<Integer>)LiquidBlock.LEVEL) == 0) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
            return new ItemStack(this.fluid.getBucket());
        }
        return ItemStack.EMPTY;
    }
    
    @Override
    public Optional<SoundEvent> getPickupSound() {
        return this.fluid.getPickupSound();
    }
    
    static {
        FLOWING_FLUID = BuiltInRegistries.FLUID.byNameCodec().comapFlatMap(fluid -> {
            Object o;
            if (fluid instanceof final FlowingFluid flowingFluid) {
                o = DataResult.success(flowingFluid);
            }
            else {
                o = DataResult.error(() -> "Not a flowing fluid: " + String.valueOf(fluid));
            }
            return o;
        }, flowingFluid -> flowingFluid);
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LiquidBlock.FLOWING_FLUID.fieldOf("fluid").forGetter(liquidBlock -> liquidBlock.fluid), BlockBehaviour.propertiesCodec()).apply(instance, LiquidBlock::new));
        LEVEL = BlockStateProperties.LEVEL;
        SHAPE_STABLE = Block.column(16.0, 0.0, 8.0);
        POSSIBLE_FLOW_DIRECTIONS = ImmutableList.of(Direction.DOWN, Direction.SOUTH, Direction.NORTH, Direction.EAST, Direction.WEST);
        POSSIBLE_FLOW_DIRECTIONS_ARR = new Direction[] { Direction.DOWN, Direction.SOUTH, Direction.NORTH, Direction.EAST, Direction.WEST };
    }
}
