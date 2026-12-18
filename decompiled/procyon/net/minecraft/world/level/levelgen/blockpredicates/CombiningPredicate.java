// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import java.util.List;

abstract class CombiningPredicate implements BlockPredicate
{
    protected final List<BlockPredicate> predicates;
    
    protected CombiningPredicate(final List<BlockPredicate> predicates) {
        this.predicates = predicates;
    }
    
    public static <T extends CombiningPredicate> MapCodec<T> codec(final Function<List<BlockPredicate>, T> factory) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(BlockPredicate.CODEC.listOf().fieldOf("predicates").forGetter(combiningPredicate -> combiningPredicate.predicates)).apply(instance, factory));
    }
}
