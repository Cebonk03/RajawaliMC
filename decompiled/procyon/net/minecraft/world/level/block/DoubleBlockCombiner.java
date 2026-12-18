// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class DoubleBlockCombiner
{
    public static <S extends BlockEntity> NeighborCombineResult<S> combineWithNeigbour(final BlockEntityType<S> blockEntityType, final Function<BlockState, BlockType> doubleBlockTypeGetter, final Function<BlockState, Direction> directionGetter, final Property<Direction> directionProperty, final BlockState state, final LevelAccessor level, final BlockPos pos, final BiPredicate<LevelAccessor, BlockPos> blockedChestTest) {
        final S blockEntity = blockEntityType.getBlockEntity(level, pos);
        if (blockEntity == null) {
            return Combiner::acceptNone;
        }
        if (blockedChestTest.test(level, pos)) {
            return Combiner::acceptNone;
        }
        final BlockType blockType = doubleBlockTypeGetter.apply(state);
        final boolean flag = blockType == BlockType.SINGLE;
        final boolean flag2 = blockType == BlockType.FIRST;
        if (flag) {
            return new NeighborCombineResult.Single<S>(blockEntity);
        }
        final BlockPos blockPos = pos.relative(directionGetter.apply(state));
        final BlockState blockState = level.getBlockStateIfLoaded(blockPos);
        if (blockState == null) {
            return new NeighborCombineResult.Single<S>(blockEntity);
        }
        if (blockState.is(state.getBlock())) {
            final BlockType blockType2 = doubleBlockTypeGetter.apply(blockState);
            if (blockType2 != BlockType.SINGLE && blockType != blockType2 && blockState.getValue(directionProperty) == state.getValue(directionProperty)) {
                if (blockedChestTest.test(level, blockPos)) {
                    return Combiner::acceptNone;
                }
                final S blockEntity2 = blockEntityType.getBlockEntity(level, blockPos);
                if (blockEntity2 != null) {
                    final S blockEntity3 = flag2 ? blockEntity : blockEntity2;
                    final S blockEntity4 = flag2 ? blockEntity2 : blockEntity;
                    return new NeighborCombineResult.Double<S>(blockEntity3, blockEntity4);
                }
            }
        }
        return new NeighborCombineResult.Single<S>(blockEntity);
    }
    
    public enum BlockType
    {
        SINGLE, 
        FIRST, 
        SECOND;
    }
    
    public interface NeighborCombineResult<S>
    {
         <T> T apply(final Combiner<? super S, T> p0);
        
        public static final class Double<S> implements NeighborCombineResult<S>
        {
            private final S first;
            private final S second;
            
            public Double(final S first, final S second) {
                this.first = first;
                this.second = second;
            }
            
            @Override
            public <T> T apply(final Combiner<? super S, T> combiner) {
                return combiner.acceptDouble((Object)this.first, (Object)this.second);
            }
        }
        
        public static final class Single<S> implements NeighborCombineResult<S>
        {
            private final S single;
            
            public Single(final S single) {
                this.single = single;
            }
            
            @Override
            public <T> T apply(final Combiner<? super S, T> combiner) {
                return combiner.acceptSingle(this.single);
            }
        }
    }
    
    public interface Combiner<S, T>
    {
        T acceptDouble(final S p0, final S p1);
        
        T acceptSingle(final S p0);
        
        T acceptNone();
    }
}
