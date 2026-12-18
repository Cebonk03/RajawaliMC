// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class CoralWallFanBlock extends BaseCoralWallFanBlock
{
    public static final MapCodec<CoralWallFanBlock> CODEC;
    private final Block deadBlock;
    
    @Override
    public MapCodec<CoralWallFanBlock> codec() {
        return CoralWallFanBlock.CODEC;
    }
    
    protected CoralWallFanBlock(final Block deadBlock, final Properties properties) {
        super(properties);
        this.deadBlock = deadBlock;
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        this.tryScheduleDieTick(state, level, level, level.random, pos);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!BaseCoralPlantTypeBlock.scanForWater(state, level, pos)) {
            if (CraftEventFactory.callBlockFadeEvent(level, pos, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.deadBlock.defaultBlockState()).setValue((Property<Comparable>)BaseCoralPlantTypeBlock.WATERLOGGED, false)).setValue(BaseCoralWallFanBlock.FACING, (Direction)state.getValue((Property<V>)BaseCoralWallFanBlock.FACING))).isCancelled()) {
                return;
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.deadBlock.defaultBlockState()).setValue((Property<Comparable>)BaseCoralPlantTypeBlock.WATERLOGGED, false)).setValue(BaseCoralWallFanBlock.FACING, (Direction)state.getValue((Property<V>)BaseCoralWallFanBlock.FACING)), 2);
        }
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (direction.getOpposite() == state.getValue(BaseCoralWallFanBlock.FACING) && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (state.getValue((Property<Boolean>)BaseCoralPlantTypeBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        this.tryScheduleDieTick(state, level, scheduledTickAccess, random, pos);
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(CoralBlock.DEAD_CORAL_FIELD.forGetter(coralWallFanBlock -> coralWallFanBlock.deadBlock), BlockBehaviour.propertiesCodec()).apply(instance, CoralWallFanBlock::new));
    }
}
