// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class StandingSignBlock extends SignBlock
{
    public static final MapCodec<StandingSignBlock> CODEC;
    public static final IntegerProperty ROTATION;
    
    public MapCodec<StandingSignBlock> codec() {
        return StandingSignBlock.CODEC;
    }
    
    public StandingSignBlock(final WoodType type, final Properties properties) {
        super(type, properties.sound(type.soundType()));
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)StandingSignBlock.ROTATION, 0)).setValue((Property<Comparable>)SignBlock.WATERLOGGED, false));
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid();
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)StandingSignBlock.ROTATION, RotationSegment.convertToSegment(context.getRotation() + 180.0f))).setValue((Property<Comparable>)SignBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction == Direction.DOWN && !this.canSurvive(state, level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public float getYRotationDegrees(final BlockState state) {
        return RotationSegment.convertToDegrees(state.getValue((Property<Integer>)StandingSignBlock.ROTATION));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)StandingSignBlock.ROTATION, rotation.rotate(state.getValue((Property<Integer>)StandingSignBlock.ROTATION), 16));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)StandingSignBlock.ROTATION, mirror.mirror(state.getValue((Property<Integer>)StandingSignBlock.ROTATION), 16));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(StandingSignBlock.ROTATION, SignBlock.WATERLOGGED);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WoodType.CODEC.fieldOf("wood_type").forGetter(SignBlock::type), BlockBehaviour.propertiesCodec()).apply(instance, StandingSignBlock::new));
        ROTATION = BlockStateProperties.ROTATION_16;
    }
}
