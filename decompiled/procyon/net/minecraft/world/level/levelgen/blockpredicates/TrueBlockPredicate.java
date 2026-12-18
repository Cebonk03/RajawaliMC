// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import com.mojang.serialization.MapCodec;

class TrueBlockPredicate implements BlockPredicate
{
    public static TrueBlockPredicate INSTANCE;
    public static final MapCodec<TrueBlockPredicate> CODEC;
    
    private TrueBlockPredicate() {
    }
    
    @Override
    public boolean test(final WorldGenLevel level, final BlockPos pos) {
        return true;
    }
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.TRUE;
    }
    
    static {
        TrueBlockPredicate.INSTANCE = new TrueBlockPredicate();
        CODEC = MapCodec.unit(() -> TrueBlockPredicate.INSTANCE);
    }
}
