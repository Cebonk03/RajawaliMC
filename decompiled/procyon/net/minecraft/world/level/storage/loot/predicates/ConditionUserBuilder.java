// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import java.util.Iterator;
import java.util.function.Function;

public interface ConditionUserBuilder<T extends ConditionUserBuilder<T>>
{
    T when(final LootItemCondition.Builder p0);
    
    default <E> T when(final Iterable<E> builderSources, final Function<E, LootItemCondition.Builder> toBuilderFunction) {
        T conditionUserBuilder = this.unwrap();
        for (final E object : builderSources) {
            conditionUserBuilder = conditionUserBuilder.when(toBuilderFunction.apply(object));
        }
        return conditionUserBuilder;
    }
    
    T unwrap();
}
