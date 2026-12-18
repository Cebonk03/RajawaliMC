// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import java.util.List;
import com.mojang.serialization.MapCodec;

class AnyOfPredicate extends CombiningPredicate
{
    public static final MapCodec<AnyOfPredicate> CODEC;
    
    public AnyOfPredicate(final List<BlockPredicate> predicates) {
        super(predicates);
    }
    
    @Override
    public boolean test(final WorldGenLevel worldGenLevel, final BlockPos blockPos) {
        for (final BlockPredicate blockPredicate : super.predicates) {
            if (blockPredicate.test(worldGenLevel, blockPos)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.ANY_OF;
    }
    
    static {
        CODEC = CombiningPredicate.codec(AnyOfPredicate::new);
    }
}
