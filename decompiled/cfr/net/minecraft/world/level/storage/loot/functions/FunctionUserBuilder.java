/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.Arrays;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

public interface FunctionUserBuilder<T extends FunctionUserBuilder<T>> {
    public T apply(LootItemFunction.Builder var1);

    default public <E> T apply(Iterable<E> builderSources, Function<E, LootItemFunction.Builder> toBuilderFunction) {
        T functionUserBuilder = this.unwrap();
        for (E object : builderSources) {
            functionUserBuilder = functionUserBuilder.apply(toBuilderFunction.apply(object));
        }
        return functionUserBuilder;
    }

    default public <E> T apply(E[] builderSources, Function<E, LootItemFunction.Builder> toBuilderFunction) {
        return this.apply(Arrays.asList(builderSources), toBuilderFunction);
    }

    public T unwrap();
}

