// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import java.util.List;
import com.mojang.serialization.MapCodec;

class AllOfPredicate extends CombiningPredicate
{
    public static final MapCodec<AllOfPredicate> CODEC;
    
    public AllOfPredicate(final List<BlockPredicate> predicates) {
        super(predicates);
    }
    
    @Override
    public boolean test(final WorldGenLevel level, final BlockPos pos) {
        for (final BlockPredicate blockPredicate : super.predicates) {
            if (!blockPredicate.test(level, pos)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.ALL_OF;
    }
    
    static {
        CODEC = CombiningPredicate.codec(AllOfPredicate::new);
    }
}
