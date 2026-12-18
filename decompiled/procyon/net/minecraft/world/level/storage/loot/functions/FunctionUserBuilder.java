// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import java.util.Arrays;
import java.util.Iterator;
import java.util.function.Function;

public interface FunctionUserBuilder<T extends FunctionUserBuilder<T>>
{
    T apply(final LootItemFunction.Builder p0);
    
    default <E> T apply(final Iterable<E> builderSources, final Function<E, LootItemFunction.Builder> toBuilderFunction) {
        T functionUserBuilder = this.unwrap();
        for (final E object : builderSources) {
            functionUserBuilder = functionUserBuilder.apply(toBuilderFunction.apply(object));
        }
        return functionUserBuilder;
    }
    
    default <E> T apply(final E[] builderSources, final Function<E, LootItemFunction.Builder> toBuilderFunction) {
        return this.apply(Arrays.asList(builderSources), toBuilderFunction);
    }
    
    T unwrap();
}
