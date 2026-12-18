// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Util;
import net.minecraft.core.Direction;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import com.mojang.serialization.MapCodec;

public class AttachedToLogsDecorator extends TreeDecorator
{
    public static final MapCodec<AttachedToLogsDecorator> CODEC;
    private final float probability;
    private final BlockStateProvider blockProvider;
    private final List<Direction> directions;
    
    public AttachedToLogsDecorator(final float probability, final BlockStateProvider blockProvider, final List<Direction> directions) {
        this.probability = probability;
        this.blockProvider = blockProvider;
        this.directions = directions;
    }
    
    @Override
    public void place(final Context context) {
        final RandomSource randomSource = context.random();
        for (final BlockPos blockPos : Util.shuffledCopy(context.logs(), randomSource)) {
            final Direction direction = Util.getRandom(this.directions, randomSource);
            final BlockPos blockPos2 = blockPos.relative(direction);
            if (randomSource.nextFloat() <= this.probability && context.isAir(blockPos2)) {
                context.setBlock(blockPos2, this.blockProvider.getState(randomSource, blockPos2));
            }
        }
    }
    
    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.ATTACHED_TO_LOGS;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.floatRange(0.0f, 1.0f).fieldOf("probability").forGetter(attachedToLogsDecorator -> attachedToLogsDecorator.probability), BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(attachedToLogsDecorator -> attachedToLogsDecorator.blockProvider), ExtraCodecs.nonEmptyList(Direction.CODEC.listOf()).fieldOf("directions").forGetter(attachedToLogsDecorator -> attachedToLogsDecorator.directions)).apply(instance, AttachedToLogsDecorator::new));
    }
}
