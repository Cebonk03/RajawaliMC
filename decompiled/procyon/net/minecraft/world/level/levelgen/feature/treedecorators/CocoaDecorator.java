// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.treedecorators;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.MapCodec;

public class CocoaDecorator extends TreeDecorator
{
    public static final MapCodec<CocoaDecorator> CODEC;
    private final float probability;
    
    public CocoaDecorator(final float probability) {
        this.probability = probability;
    }
    
    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.COCOA;
    }
    
    @Override
    public void place(final Context context) {
        if (context.logs().isEmpty()) {
            return;
        }
        final RandomSource randomSource = context.random();
        if (randomSource.nextFloat() < this.probability) {
            final List<BlockPos> list = context.logs();
            if (!list.isEmpty()) {
                final int y = list.getFirst().getY();
                list.stream().filter(pos -> pos.getY() - y <= 2).forEach(blockPos -> {
                    Direction.Plane.HORIZONTAL.iterator();
                    final Iterator iterator;
                    while (iterator.hasNext()) {
                        final Direction direction = iterator.next();
                        if (randomSource.nextFloat() <= 0.25f) {
                            final Direction opposite = direction.getOpposite();
                            final BlockPos blockPos2 = blockPos.offset(opposite.getStepX(), 0, opposite.getStepZ());
                            if (context.isAir(blockPos2)) {
                                context.setBlock(blockPos2, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.COCOA.defaultBlockState()).setValue((Property<Comparable>)CocoaBlock.AGE, randomSource.nextInt(3))).setValue(HorizontalDirectionalBlock.FACING, direction));
                            }
                            else {
                                continue;
                            }
                        }
                    }
                });
            }
        }
    }
    
    static {
        CODEC = Codec.floatRange(0.0f, 1.0f).fieldOf("probability").xmap((Function<? super Float, ? extends CocoaDecorator>)CocoaDecorator::new, decorator -> decorator.probability);
    }
}
