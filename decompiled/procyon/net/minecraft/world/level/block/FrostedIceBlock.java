// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class FrostedIceBlock extends IceBlock
{
    public static final MapCodec<FrostedIceBlock> CODEC;
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE;
    private static final int NEIGHBORS_TO_AGE = 4;
    private static final int NEIGHBORS_TO_MELT = 2;
    
    @Override
    public MapCodec<FrostedIceBlock> codec() {
        return FrostedIceBlock.CODEC;
    }
    
    public FrostedIceBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)FrostedIceBlock.AGE, 0));
    }
    
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        level.scheduleTick(pos, this, Mth.nextInt(level.getRandom(), 60, 120));
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!level.paperConfig().environment.frostedIce.enabled) {
            return;
        }
        if (random.nextInt(3) == 0 || this.fewerNeigboursThan(level, pos, 4)) {
            final int i = (level.dimension() == Level.END) ? level.getBrightness(LightLayer.BLOCK, pos) : level.getMaxLocalRawBrightness(pos);
            if (i > 11 - state.getValue((Property<Integer>)FrostedIceBlock.AGE) - state.getLightBlock() && this.slightlyMelt(state, level, pos)) {
                final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                for (final Direction direction : Direction.VALUES) {
                    mutableBlockPos.setWithOffset(pos, direction);
                    final BlockState blockState = level.getBlockState(mutableBlockPos);
                    if (blockState.is(this) && !this.slightlyMelt(blockState, level, mutableBlockPos)) {
                        level.scheduleTick(mutableBlockPos, this, Mth.nextInt(random, level.paperConfig().environment.frostedIce.delay.min, level.paperConfig().environment.frostedIce.delay.max));
                    }
                }
                return;
            }
        }
        level.scheduleTick(pos, this, Mth.nextInt(random, level.paperConfig().environment.frostedIce.delay.min, level.paperConfig().environment.frostedIce.delay.max));
    }
    
    private boolean slightlyMelt(final BlockState state, final Level level, final BlockPos pos) {
        final int ageValue = state.getValue((Property<Integer>)FrostedIceBlock.AGE);
        if (ageValue < 3) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)FrostedIceBlock.AGE, ageValue + 1), 2);
            return false;
        }
        this.melt(state, level, pos);
        return true;
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (neighborBlock.defaultBlockState().is(this) && this.fewerNeigboursThan(level, pos, 2)) {
            this.melt(state, level, pos);
        }
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
    }
    
    private boolean fewerNeigboursThan(final BlockGetter level, final BlockPos pos, final int neighborsRequired) {
        int i = 0;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Direction direction : Direction.VALUES) {
            mutableBlockPos.setWithOffset(pos, direction);
            if (level.getBlockState(mutableBlockPos).is(this) && ++i >= neighborsRequired) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FrostedIceBlock.AGE);
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return ItemStack.EMPTY;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(FrostedIceBlock::new);
        AGE = BlockStateProperties.AGE_3;
    }
}
