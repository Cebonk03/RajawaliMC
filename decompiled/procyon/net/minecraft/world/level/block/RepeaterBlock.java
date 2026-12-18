// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class RepeaterBlock extends DiodeBlock
{
    public static final MapCodec<RepeaterBlock> CODEC;
    public static final BooleanProperty LOCKED;
    public static final IntegerProperty DELAY;
    
    public MapCodec<RepeaterBlock> codec() {
        return RepeaterBlock.CODEC;
    }
    
    protected RepeaterBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)RepeaterBlock.DELAY, 1)).setValue((Property<Comparable>)RepeaterBlock.LOCKED, false)).setValue((Property<Comparable>)DiodeBlock.POWERED, false));
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!player.getAbilities().mayBuild) {
            return InteractionResult.PASS;
        }
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)RepeaterBlock.DELAY), 3);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected int getDelay(final BlockState state) {
        return state.getValue((Property<Integer>)RepeaterBlock.DELAY) * 2;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = super.getStateForPlacement(context);
        return ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)RepeaterBlock.LOCKED, this.isLocked(context.getLevel(), context.getClickedPos(), blockState));
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (direction == Direction.DOWN && !this.canSurviveOn(level, neighborPos, neighborState)) {
            return Blocks.AIR.defaultBlockState();
        }
        return (!level.isClientSide() && direction.getAxis() != state.getValue(HorizontalDirectionalBlock.FACING).getAxis()) ? ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RepeaterBlock.LOCKED, this.isLocked(level, pos, state)) : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public boolean isLocked(final LevelReader level, final BlockPos pos, final BlockState state) {
        return this.getAlternateSignal(level, pos, state) > 0;
    }
    
    @Override
    protected boolean sideInputDiodesOnly() {
        return true;
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)DiodeBlock.POWERED)) {
            final Direction direction = state.getValue(HorizontalDirectionalBlock.FACING);
            final double d = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            final double d2 = pos.getY() + 0.4 + (random.nextDouble() - 0.5) * 0.2;
            final double d3 = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            float f = -5.0f;
            if (random.nextBoolean()) {
                f = (float)(state.getValue((Property<Integer>)RepeaterBlock.DELAY) * 2 - 1);
            }
            f /= 16.0f;
            final double d4 = f * direction.getStepX();
            final double d5 = f * direction.getStepZ();
            level.addParticle(DustParticleOptions.REDSTONE, d + d4, d2, d3 + d5, 0.0, 0.0, 0.0);
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, RepeaterBlock.DELAY, RepeaterBlock.LOCKED, DiodeBlock.POWERED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(RepeaterBlock::new);
        LOCKED = BlockStateProperties.LOCKED;
        DELAY = BlockStateProperties.DELAY;
    }
}
