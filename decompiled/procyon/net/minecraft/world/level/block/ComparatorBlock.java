// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.ticks.TickPriority;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.ComparatorMode;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class ComparatorBlock extends DiodeBlock implements EntityBlock
{
    public static final MapCodec<ComparatorBlock> CODEC;
    public static final EnumProperty<ComparatorMode> MODE;
    
    public MapCodec<ComparatorBlock> codec() {
        return ComparatorBlock.CODEC;
    }
    
    public ComparatorBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)DiodeBlock.POWERED, false)).setValue(ComparatorBlock.MODE, ComparatorMode.COMPARE));
    }
    
    @Override
    protected int getDelay(final BlockState state) {
        return 2;
    }
    
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction == Direction.DOWN && !this.canSurviveOn(level, neighborPos, neighborState)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected int getOutputSignal(final BlockGetter level, final BlockPos pos, final BlockState state) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        return (blockEntity instanceof ComparatorBlockEntity) ? ((ComparatorBlockEntity)blockEntity).getOutputSignal() : 0;
    }
    
    private int calculateOutputSignal(final Level level, final BlockPos pos, final BlockState state) {
        final int inputSignal = this.getInputSignal(level, pos, state);
        if (inputSignal == 0) {
            return 0;
        }
        final int alternateSignal = this.getAlternateSignal(level, pos, state);
        if (alternateSignal > inputSignal) {
            return 0;
        }
        return (state.getValue(ComparatorBlock.MODE) == ComparatorMode.SUBTRACT) ? (inputSignal - alternateSignal) : inputSignal;
    }
    
    @Override
    protected boolean shouldTurnOn(final Level level, final BlockPos pos, final BlockState state) {
        final int inputSignal = this.getInputSignal(level, pos, state);
        if (inputSignal == 0) {
            return false;
        }
        final int alternateSignal = this.getAlternateSignal(level, pos, state);
        return inputSignal > alternateSignal || (inputSignal == alternateSignal && state.getValue(ComparatorBlock.MODE) == ComparatorMode.COMPARE);
    }
    
    @Override
    protected int getInputSignal(final Level level, final BlockPos pos, final BlockState state) {
        int i = super.getInputSignal(level, pos, state);
        final Direction direction = state.getValue(HorizontalDirectionalBlock.FACING);
        BlockPos blockPos = pos.relative(direction);
        BlockState blockState = level.getBlockState(blockPos);
        if (blockState.hasAnalogOutputSignal()) {
            i = blockState.getAnalogOutputSignal(level, blockPos, direction.getOpposite());
        }
        else if (i < 15 && blockState.isRedstoneConductor(level, blockPos)) {
            blockPos = blockPos.relative(direction);
            blockState = level.getBlockState(blockPos);
            final ItemFrame itemFrame = this.getItemFrame(level, direction, blockPos);
            final int max = Math.max((itemFrame == null) ? Integer.MIN_VALUE : itemFrame.getAnalogOutput(), blockState.hasAnalogOutputSignal() ? blockState.getAnalogOutputSignal(level, blockPos, direction.getOpposite()) : Integer.MIN_VALUE);
            if (max != Integer.MIN_VALUE) {
                i = max;
            }
        }
        return i;
    }
    
    private ItemFrame getItemFrame(final Level level, final Direction facing, final BlockPos pos) {
        final List<ItemFrame> entitiesOfClass = level.getEntitiesOfClass(ItemFrame.class, new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1), itemFrame -> itemFrame.getDirection() == facing);
        return (entitiesOfClass.size() == 1) ? entitiesOfClass.get(0) : null;
    }
    
    @Override
    protected InteractionResult useWithoutItem(BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!player.getAbilities().mayBuild) {
            return InteractionResult.PASS;
        }
        state = ((StateHolder<O, BlockState>)state).cycle(ComparatorBlock.MODE);
        final float f = (state.getValue(ComparatorBlock.MODE) == ComparatorMode.SUBTRACT) ? 0.55f : 0.5f;
        level.playSound(player, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.3f, f);
        level.setBlock(pos, state, 2);
        this.refreshOutputState(level, pos, state);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected void checkTickOnNeighbor(final Level level, final BlockPos pos, final BlockState state) {
        if (!level.getBlockTicks().willTickThisTick(pos, this)) {
            final int i = this.calculateOutputSignal(level, pos, state);
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            final int i2 = (blockEntity instanceof ComparatorBlockEntity) ? ((ComparatorBlockEntity)blockEntity).getOutputSignal() : 0;
            if (i != i2 || state.getValue((Property<Boolean>)DiodeBlock.POWERED) != this.shouldTurnOn(level, pos, state)) {
                final TickPriority tickPriority = this.shouldPrioritize(level, pos, state) ? TickPriority.HIGH : TickPriority.NORMAL;
                level.scheduleTick(pos, this, 2, tickPriority);
            }
        }
    }
    
    private void refreshOutputState(final Level level, final BlockPos pos, final BlockState state) {
        final int i = this.calculateOutputSignal(level, pos, state);
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        int i2 = 0;
        if (blockEntity instanceof final ComparatorBlockEntity comparatorBlockEntity) {
            i2 = comparatorBlockEntity.getOutputSignal();
            comparatorBlockEntity.setOutputSignal(i);
        }
        if (i2 != i || state.getValue(ComparatorBlock.MODE) == ComparatorMode.COMPARE) {
            final boolean shouldTurnOn = this.shouldTurnOn(level, pos, state);
            final boolean poweredValue = state.getValue((Property<Boolean>)DiodeBlock.POWERED);
            if (poweredValue && !shouldTurnOn) {
                if (CraftEventFactory.callRedstoneChange(level, pos, 15, 0).getNewCurrent() != 0) {
                    return;
                }
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DiodeBlock.POWERED, false), 2);
            }
            else if (!poweredValue && shouldTurnOn) {
                if (CraftEventFactory.callRedstoneChange(level, pos, 0, 15).getNewCurrent() != 15) {
                    return;
                }
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DiodeBlock.POWERED, true), 2);
            }
            this.updateNeighborsInFront(level, pos, state);
        }
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        this.refreshOutputState(level, pos, state);
    }
    
    @Override
    protected boolean triggerEvent(final BlockState state, final Level level, final BlockPos pos, final int id, final int param) {
        super.triggerEvent(state, level, pos, id, param);
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity != null && blockEntity.triggerEvent(id, param);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new ComparatorBlockEntity(pos, state);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, ComparatorBlock.MODE, DiodeBlock.POWERED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(ComparatorBlock::new);
        MODE = BlockStateProperties.MODE_COMPARATOR;
    }
}
