// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import com.mojang.serialization.MapCodec;

class NotPredicate implements BlockPredicate
{
    public static final MapCodec<NotPredicate> CODEC;
    private final BlockPredicate predicate;
    
    public NotPredicate(final BlockPredicate predicate) {
        this.predicate = predicate;
    }
    
    @Override
    public boolean test(final WorldGenLevel level, final BlockPos pos) {
        return !this.predicate.test(level, pos);
    }
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.NOT;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockPredicate.CODEC.fieldOf("predicate").forGetter(notPredicate -> notPredicate.predicate)).apply(instance, NotPredicate::new));
    }
}
