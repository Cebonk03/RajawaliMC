// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import javax.annotation.Nullable;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public abstract class GrowingPlantHeadBlock extends GrowingPlantBlock implements BonemealableBlock
{
    public static final IntegerProperty AGE;
    public static final int MAX_AGE = 25;
    private final double growPerTickProbability;
    
    protected GrowingPlantHeadBlock(final Properties properties, final Direction growthDirection, final VoxelShape shape, final boolean scheduleFluidTicks, final double growPerTickProbability) {
        super(properties, growthDirection, shape, scheduleFluidTicks);
        this.growPerTickProbability = growPerTickProbability;
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)GrowingPlantHeadBlock.AGE, 0));
    }
    
    @Override
    protected abstract MapCodec<? extends GrowingPlantHeadBlock> codec();
    
    @Override
    public BlockState getStateForPlacement(final RandomSource random) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)GrowingPlantHeadBlock.AGE, random.nextInt(25));
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return state.getValue((Property<Integer>)GrowingPlantHeadBlock.AGE) < 25;
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        int modifier = 100;
        if (this == Blocks.KELP) {
            modifier = level.spigotConfig.kelpModifier;
        }
        else if (this == Blocks.TWISTING_VINES) {
            modifier = level.spigotConfig.twistingVinesModifier;
        }
        else if (this == Blocks.WEEPING_VINES) {
            modifier = level.spigotConfig.weepingVinesModifier;
        }
        else if (this == Blocks.CAVE_VINES) {
            modifier = level.spigotConfig.caveVinesModifier;
        }
        if (state.getValue((Property<Integer>)GrowingPlantHeadBlock.AGE) < 25 && random.nextDouble() < modifier / 100.0 * this.growPerTickProbability) {
            final BlockPos blockPos = pos.relative(super.growthDirection);
            if (this.canGrowInto(level.getBlockState(blockPos))) {
                CraftEventFactory.handleBlockSpreadEvent(level, pos, blockPos, this.getGrowIntoState(state, level.random, level), 3);
            }
        }
    }
    
    protected BlockState getGrowIntoState(final BlockState state, final RandomSource random, @Nullable final Level level) {
        return this.getGrowIntoState(state, random);
    }
    
    protected BlockState getGrowIntoState(final BlockState state, final RandomSource random) {
        return ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)GrowingPlantHeadBlock.AGE);
    }
    
    public BlockState getMaxAgeState(final BlockState state) {
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)GrowingPlantHeadBlock.AGE, 25);
    }
    
    public boolean isMaxAge(final BlockState state) {
        return state.getValue((Property<Integer>)GrowingPlantHeadBlock.AGE) == 25;
    }
    
    protected BlockState updateBodyAfterConvertedFromHead(final BlockState head, final BlockState body) {
        return body;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (direction == super.growthDirection.getOpposite()) {
            if (!state.canSurvive(level, pos)) {
                scheduledTickAccess.scheduleTick(pos, this, 1);
            }
            else {
                final BlockState blockState = level.getBlockState(pos.relative(super.growthDirection));
                if (blockState.is(this) || blockState.is(this.getBodyBlock())) {
                    return this.updateBodyAfterConvertedFromHead(state, this.getBodyBlock().defaultBlockState());
                }
            }
        }
        if (direction != super.growthDirection || (!neighborState.is(this) && !neighborState.is(this.getBodyBlock()))) {
            if (super.scheduleFluidTicks) {
                scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            }
            return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        }
        return this.updateBodyAfterConvertedFromHead(state, this.getBodyBlock().defaultBlockState());
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GrowingPlantHeadBlock.AGE);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return this.canGrowInto(level.getBlockState(pos.relative(super.growthDirection)));
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        BlockPos blockPos = pos.relative(super.growthDirection);
        for (int min = Math.min(state.getValue((Property<Integer>)GrowingPlantHeadBlock.AGE) + 1, 25), blocksToGrowWhenBonemealed = this.getBlocksToGrowWhenBonemealed(random), i = 0; i < blocksToGrowWhenBonemealed && this.canGrowInto(level.getBlockState(blockPos)); blockPos = blockPos.relative(super.growthDirection), min = Math.min(min + 1, 25), ++i) {
            level.setBlockAndUpdate(blockPos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)GrowingPlantHeadBlock.AGE, min));
        }
    }
    
    protected abstract int getBlocksToGrowWhenBonemealed(final RandomSource p0);
    
    protected abstract boolean canGrowInto(final BlockState p0);
    
    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return this;
    }
    
    static {
        AGE = BlockStateProperties.AGE_25;
    }
}
