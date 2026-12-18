// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.event;

import io.papermc.paper.registry.RegistryBuilderFactory;
import java.util.function.Consumer;
import io.papermc.paper.registry.TypedKey;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.registry.RegistryBuilder;

@ApiStatus.NonExtendable
public interface WritableRegistry<T, B extends RegistryBuilder<T>>
{
    default void register(final TypedKey<T> key, final Consumer<? super B> value) {
        this.registerWith(key, factory -> value.accept(factory.empty()));
    }
    
    void registerWith(final TypedKey<T> p0, final Consumer<RegistryBuilderFactory<T, B>> p1);
}
