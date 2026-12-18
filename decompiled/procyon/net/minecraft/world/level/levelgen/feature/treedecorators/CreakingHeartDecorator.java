// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.treedecorators;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import java.util.Optional;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.CreakingHeartState;
import net.minecraft.world.level.block.CreakingHeartBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Direction;
import net.minecraft.util.Util;
import java.util.Collection;
import net.minecraft.core.BlockPos;
import java.util.ArrayList;
import com.mojang.serialization.MapCodec;

public class CreakingHeartDecorator extends TreeDecorator
{
    public static final MapCodec<CreakingHeartDecorator> CODEC;
    private final float probability;
    
    public CreakingHeartDecorator(final float probability) {
        this.probability = probability;
    }
    
    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.CREAKING_HEART;
    }
    
    @Override
    public void place(final Context context) {
        final RandomSource randomSource = context.random();
        final List<BlockPos> list = context.logs();
        if (!list.isEmpty() && randomSource.nextFloat() < this.probability) {
            final List<BlockPos> list2 = new ArrayList<BlockPos>(list);
            Util.shuffle(list2, randomSource);
            final Optional<BlockPos> optional = list2.stream().filter(pos -> {
                final Direction[] values = Direction.VALUES;
                final int length = values.length;
                int i = 0;
                while (i < length) {
                    final Direction direction = values[i];
                    if (!context.checkBlock(pos.relative(direction), blockState -> blockState.is(BlockTags.LOGS))) {
                        return false;
                    }
                    else {
                        ++i;
                    }
                }
                return true;
            }).findFirst();
            if (!optional.isEmpty()) {
                context.setBlock(optional.get(), ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.CREAKING_HEART.defaultBlockState()).setValue(CreakingHeartBlock.STATE, CreakingHeartState.DORMANT)).setValue((Property<Comparable>)CreakingHeartBlock.NATURAL, true));
            }
        }
    }
    
    static {
        CODEC = Codec.floatRange(0.0f, 1.0f).fieldOf("probability").xmap((Function<? super Float, ? extends CreakingHeartDecorator>)CreakingHeartDecorator::new, creakingHeartDecorator -> creakingHeartDecorator.probability);
    }
}
