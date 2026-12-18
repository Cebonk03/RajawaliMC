// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.tag;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.types.PrioritizableLifecycleEventType;
import java.util.Objects;
import io.papermc.paper.plugin.lifecycle.event.types.AbstractLifecycleEventType;
import io.papermc.paper.registry.RegistryKey;
import net.minecraft.resources.ResourceKey;
import io.papermc.paper.registry.PaperRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import net.minecraft.tags.TagLoader;
import java.util.List;
import net.minecraft.resources.Identifier;
import java.util.Map;
import io.papermc.paper.registry.event.RegistryEventMap;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public class PaperTagListenerManager
{
    public static final String PRE_FLATTEN_EVENT_NAME = "pre-flatten";
    public static final String POST_FLATTEN_EVENT_NAME = "post-flatten";
    public static final PaperTagListenerManager INSTANCE;
    public final RegistryEventMap preFlatten;
    public final RegistryEventMap postFlatten;
    
    private PaperTagListenerManager() {
        this.preFlatten = new RegistryEventMap("pre-flatten");
        this.postFlatten = new RegistryEventMap("post-flatten");
    }
    
    public <A> Map<Identifier, List<TagLoader.EntryWithSource>> firePreFlattenEvent(final Map<Identifier, List<TagLoader.EntryWithSource>> initial, final TagEventConfig<?, A> config) {
        if (config == null || config.preFlatten() == null || !config.preFlatten().hasHandlers()) {
            return initial;
        }
        final PaperPreFlattenTagRegistrar<A> registrar = new PaperPreFlattenTagRegistrar<A>(initial, config);
        LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(config.preFlatten(), registrar, BootstrapContext.class, config.cause());
        return Map.copyOf((Map<? extends Identifier, ? extends List<TagLoader.EntryWithSource>>)registrar.tags);
    }
    
    public <M, A> Map<Identifier, List<M>> firePostFlattenEvent(final Map<Identifier, List<M>> initial, final TagEventConfig<M, A> config) {
        if (config == null || config.postFlatten() == null || !config.postFlatten().hasHandlers()) {
            return initial;
        }
        final PaperPostFlattenTagRegistrar<M, A> registrar = new PaperPostFlattenTagRegistrar<M, A>(initial, config);
        LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(config.postFlatten(), registrar, BootstrapContext.class, config.cause());
        return Map.copyOf((Map<? extends Identifier, ? extends List<M>>)registrar.tags);
    }
    
    public <M, B> TagEventConfig<Holder<M>, B> createEventConfig(final Registry<M> registry, final ReloadableRegistrarEvent.Cause cause) {
        if (PaperRegistries.getEntry((ResourceKey<? extends Registry<Object>>)registry.key()) == null) {
            return null;
        }
        final RegistryKey<B> registryKey = PaperRegistries.registryFromNms((ResourceKey<? extends Registry<Object>>)registry.key());
        AbstractLifecycleEventType<BootstrapContext, ReloadableRegistrarEvent<PreFlattenTagRegistrar<B>>, ?> preFlatten = null;
        if (this.preFlatten.hasHandlers(registryKey)) {
            preFlatten = (AbstractLifecycleEventType)this.preFlatten.getEventType(registryKey);
        }
        AbstractLifecycleEventType<BootstrapContext, ReloadableRegistrarEvent<PostFlattenTagRegistrar<B>>, ?> postFlatten = null;
        if (this.postFlatten.hasHandlers(registryKey)) {
            postFlatten = (AbstractLifecycleEventType)this.postFlatten.getEventType(registryKey);
        }
        final AbstractLifecycleEventType<BootstrapContext, ReloadableRegistrarEvent<PreFlattenTagRegistrar<B>>, ?> preFlatten2 = preFlatten;
        final AbstractLifecycleEventType<BootstrapContext, ReloadableRegistrarEvent<PostFlattenTagRegistrar<B>>, ?> postFlatten2 = postFlatten;
        Objects.requireNonNull(registry);
        return new TagEventConfig<Holder<M>, B>((AbstractLifecycleEventType<BootstrapContext, ? extends ReloadableRegistrarEvent<PreFlattenTagRegistrar<Object>>, ?>)preFlatten2, (AbstractLifecycleEventType<BootstrapContext, ? extends ReloadableRegistrarEvent<PostFlattenTagRegistrar<Object>>, ?>)postFlatten2, cause, registry::get, h -> ((Holder.Reference)h).key().identifier(), PaperRegistries.registryFromNms((ResourceKey<? extends Registry<Object>>)registry.key()));
    }
    
    public <T> PrioritizableLifecycleEventType.Simple<BootstrapContext, ReloadableRegistrarEvent<PreFlattenTagRegistrar<T>>> getPreFlattenType(final RegistryKey<T> registryKey) {
        return this.preFlatten.getOrCreate(registryKey, (ignored, name) -> new PrioritizableLifecycleEventType.Simple(name, BootstrapContext.class));
    }
    
    public <T> PrioritizableLifecycleEventType.Simple<BootstrapContext, ReloadableRegistrarEvent<PostFlattenTagRegistrar<T>>> getPostFlattenType(final RegistryKey<T> registryKey) {
        return this.postFlatten.getOrCreate(registryKey, (ignored, name) -> new PrioritizableLifecycleEventType.Simple(name, BootstrapContext.class));
    }
    
    static {
        INSTANCE = new PaperTagListenerManager();
    }
}
