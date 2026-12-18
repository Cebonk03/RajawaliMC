// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.util.RandomSource;
import java.util.Set;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import java.util.HashSet;
import net.minecraft.core.Direction;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import com.mojang.serialization.MapCodec;

public class AttachedToLeavesDecorator extends TreeDecorator
{
    public static final MapCodec<AttachedToLeavesDecorator> CODEC;
    protected final float probability;
    protected final int exclusionRadiusXZ;
    protected final int exclusionRadiusY;
    protected final BlockStateProvider blockProvider;
    protected final int requiredEmptyBlocks;
    protected final List<Direction> directions;
    
    public AttachedToLeavesDecorator(final float probability, final int exclusionRadiusXZ, final int exclusionRadiusY, final BlockStateProvider blockProvider, final int requiredEmptyBlocks, final List<Direction> directions) {
        this.probability = probability;
        this.exclusionRadiusXZ = exclusionRadiusXZ;
        this.exclusionRadiusY = exclusionRadiusY;
        this.blockProvider = blockProvider;
        this.requiredEmptyBlocks = requiredEmptyBlocks;
        this.directions = directions;
    }
    
    @Override
    public void place(final Context context) {
        final Set<BlockPos> set = new HashSet<BlockPos>();
        final RandomSource randomSource = context.random();
        for (final BlockPos blockPos : Util.shuffledCopy(context.leaves(), randomSource)) {
            final Direction direction = Util.getRandom(this.directions, randomSource);
            final BlockPos blockPos2 = blockPos.relative(direction);
            if (!set.contains(blockPos2) && randomSource.nextFloat() < this.probability && this.hasRequiredEmptyBlocks(context, blockPos, direction)) {
                final BlockPos blockPos3 = blockPos2.offset(-this.exclusionRadiusXZ, -this.exclusionRadiusY, -this.exclusionRadiusXZ);
                final BlockPos blockPos4 = blockPos2.offset(this.exclusionRadiusXZ, this.exclusionRadiusY, this.exclusionRadiusXZ);
                for (final BlockPos blockPos5 : BlockPos.betweenClosed(blockPos3, blockPos4)) {
                    set.add(blockPos5.immutable());
                }
                context.setBlock(blockPos2, this.blockProvider.getState(randomSource, blockPos2));
            }
        }
    }
    
    private boolean hasRequiredEmptyBlocks(final Context context, final BlockPos pos, final Direction direction) {
        for (int i = 1; i <= this.requiredEmptyBlocks; ++i) {
            final BlockPos blockPos = pos.relative(direction, i);
            if (!context.isAir(blockPos)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.ATTACHED_TO_LEAVES;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.floatRange(0.0f, 1.0f).fieldOf("probability").forGetter(decorator -> decorator.probability), Codec.intRange(0, 16).fieldOf("exclusion_radius_xz").forGetter(decorator -> decorator.exclusionRadiusXZ), Codec.intRange(0, 16).fieldOf("exclusion_radius_y").forGetter(decorator -> decorator.exclusionRadiusY), BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(decorator -> decorator.blockProvider), Codec.intRange(1, 16).fieldOf("required_empty_blocks").forGetter(decorator -> decorator.requiredEmptyBlocks), ExtraCodecs.nonEmptyList(Direction.CODEC.listOf()).fieldOf("directions").forGetter(decorator -> decorator.directions)).apply(instance, AttachedToLeavesDecorator::new));
    }
}
