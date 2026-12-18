// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.treedecorators;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Util;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.mojang.serialization.MapCodec;

public class BeehiveDecorator extends TreeDecorator
{
    public static final MapCodec<BeehiveDecorator> CODEC;
    private static final Direction WORLDGEN_FACING;
    private static final Direction[] SPAWN_DIRECTIONS;
    private final float probability;
    
    public BeehiveDecorator(final float probability) {
        this.probability = probability;
    }
    
    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.BEEHIVE;
    }
    
    @Override
    public void place(final Context context) {
        final List<BlockPos> list = context.leaves();
        final List<BlockPos> list2 = context.logs();
        if (!list2.isEmpty()) {
            final RandomSource randomSource = context.random();
            if (randomSource.nextFloat() < this.probability) {
                final int i = list.isEmpty() ? Math.min(list2.getFirst().getY() + 1 + randomSource.nextInt(3), list2.getLast().getY()) : Math.max(list.getFirst().getY() - 1, list2.getFirst().getY() + 1);
                final List<BlockPos> list3 = list2.stream().filter(blockPos -> blockPos.getY() == i).flatMap(blockPos -> {
                    Stream.of(BeehiveDecorator.SPAWN_DIRECTIONS);
                    Objects.requireNonNull(blockPos);
                    final Stream<Direction> stream;
                    return stream.map((Function<? super Direction, ?>)blockPos::relative);
                }).collect((Collector<? super Object, ?, List<BlockPos>>)Collectors.toList());
                if (!list3.isEmpty()) {
                    Util.shuffle(list3, randomSource);
                    final Optional<BlockPos> optional = list3.stream().filter(blockPos -> context.isAir(blockPos) && context.isAir(blockPos.relative(BeehiveDecorator.WORLDGEN_FACING))).findFirst();
                    if (!optional.isEmpty()) {
                        context.setBlock(optional.get(), ((StateHolder<O, BlockState>)Blocks.BEE_NEST.defaultBlockState()).setValue(BeehiveBlock.FACING, BeehiveDecorator.WORLDGEN_FACING));
                        context.level().getBlockEntity(optional.get(), BlockEntityType.BEEHIVE).ifPresent(beehiveBlockEntity -> {
                            for (int i2 = 2 + randomSource.nextInt(2), i3 = 0; i3 < i2; ++i3) {
                                beehiveBlockEntity.storeBee(BeehiveBlockEntity.Occupant.create(randomSource.nextInt(599)));
                            }
                        });
                    }
                }
            }
        }
    }
    
    static {
        CODEC = Codec.floatRange(0.0f, 1.0f).fieldOf("probability").xmap((Function<? super Float, ? extends BeehiveDecorator>)BeehiveDecorator::new, decorator -> decorator.probability);
        WORLDGEN_FACING = Direction.SOUTH;
        SPAWN_DIRECTIONS = Direction.Plane.HORIZONTAL.stream().filter(direction -> direction != BeehiveDecorator.WORLDGEN_FACING.getOpposite()).toArray(Direction[]::new);
    }
}
