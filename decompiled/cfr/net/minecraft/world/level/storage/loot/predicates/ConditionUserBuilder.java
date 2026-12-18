/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public interface ConditionUserBuilder<T extends ConditionUserBuilder<T>> {
    public T when(LootItemCondition.Builder var1);

    default public <E> T when(Iterable<E> builderSources, Function<E, LootItemCondition.Builder> toBuilderFunction) {
        T conditionUserBuilder = this.unwrap();
        for (E object : builderSources) {
            conditionUserBuilder = conditionUserBuilder.when(toBuilderFunction.apply(object));
        }
        return conditionUserBuilder;
    }

    public T unwrap();
}

