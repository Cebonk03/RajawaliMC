/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.event.type;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.PrioritizedLifecycleEventHandlerConfiguration;
import io.papermc.paper.registry.TypedKey;
import java.lang.invoke.LambdaMetafactory;
import java.util.function.Predicate;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.NonExtendable
public interface RegistryEntryAddConfiguration<T>
extends PrioritizedLifecycleEventHandlerConfiguration<BootstrapContext> {
    @Contract(value="_ -> this", mutates="this")
    default public RegistryEntryAddConfiguration<T> filter(TypedKey<T> key) {
        return this.filter((Predicate<TypedKey<T>>)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Z, equals(java.lang.Object ), (Lio/papermc/paper/registry/TypedKey;)Z)(key));
    }

    @Contract(value="_ -> this", mutates="this")
    public RegistryEntryAddConfiguration<T> filter(Predicate<TypedKey<T>> var1);

    @Override
    public RegistryEntryAddConfiguration<T> priority(int var1);

    @Override
    public RegistryEntryAddConfiguration<T> monitor();
}

