// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.tag;

import io.papermc.paper.registry.RegistryKey;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import java.util.function.Function;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.types.AbstractLifecycleEventType;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
record TagEventConfig<M, A>(AbstractLifecycleEventType<BootstrapContext, ? extends ReloadableRegistrarEvent<PreFlattenTagRegistrar<A>>, ?> preFlatten, AbstractLifecycleEventType<BootstrapContext, ? extends ReloadableRegistrarEvent<PostFlattenTagRegistrar<A>>, ?> postFlatten, ReloadableRegistrarEvent.Cause cause, Function<Identifier, Optional<? extends M>> fromIdConverter, Function<M, Identifier> toIdConverter, RegistryKey<A> apiRegistryKey) {}
