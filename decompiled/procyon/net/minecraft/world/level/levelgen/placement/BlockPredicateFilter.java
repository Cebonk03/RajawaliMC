// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import com.mojang.serialization.MapCodec;

public class BlockPredicateFilter extends PlacementFilter
{
    public static final MapCodec<BlockPredicateFilter> CODEC;
    private final BlockPredicate predicate;
    
    private BlockPredicateFilter(final BlockPredicate predicate) {
        this.predicate = predicate;
    }
    
    public static BlockPredicateFilter forPredicate(final BlockPredicate predicate) {
        return new BlockPredicateFilter(predicate);
    }
    
    @Override
    protected boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        return this.predicate.test(context.getLevel(), pos);
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.BLOCK_PREDICATE_FILTER;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockPredicate.CODEC.fieldOf("predicate").forGetter(filter -> filter.predicate)).apply(instance, BlockPredicateFilter::new));
    }
}
