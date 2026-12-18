/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.data.util.Conversions;
import org.jspecify.annotations.Nullable;

public interface PaperRegistryBuilder<M, T>
extends RegistryBuilder<T> {
    public M build();

    @FunctionalInterface
    public static interface Filler<M, T, B extends PaperRegistryBuilder<M, T>> {
        public B fill(Conversions var1, @Nullable M var2);

        default public B create(Conversions conversions) {
            return this.fill(conversions, null);
        }
    }
}

