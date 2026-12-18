// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import io.papermc.paper.registry.legacy.LegacyRegistryIdentifiers;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.resources.ResourceKey;
import io.papermc.paper.registry.legacy.DelayedRegistry;
import java.util.NoSuchElementException;
import io.papermc.paper.registry.legacy.DelayedRegistryEntry;
import org.bukkit.Registry;
import org.bukkit.Keyed;
import org.jetbrains.annotations.VisibleForTesting;
import io.papermc.paper.registry.entry.RegistryEntry;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class PaperRegistryAccess implements RegistryAccess
{
    private final Map<RegistryKey<?>, RegistryHolder<?>> registries;
    
    public PaperRegistryAccess() {
        this.registries = new ConcurrentHashMap<RegistryKey<?>, RegistryHolder<?>>();
    }
    
    public static PaperRegistryAccess instance() {
        return RegistryAccessHolder.INSTANCE.orElseThrow(() -> new IllegalStateException("No RegistryAccess implementation found"));
    }
    
    @VisibleForTesting
    public Set<RegistryKey<?>> getLoadedServerBackedRegistries() {
        return this.registries.keySet().stream().filter(registryHolder -> {
            final RegistryEntry<?, ?> entry = PaperRegistries.getEntry((RegistryKey<?>)registryHolder);
            return entry != null && !(entry.meta() instanceof RegistryEntryMeta.ApiOnly);
        }).collect((Collector<? super Object, ?, Set<RegistryKey<?>>>)Collectors.toUnmodifiableSet());
    }
    
    @Deprecated(forRemoval = true)
    @Override
    public <T extends Keyed> Registry<T> getRegistry(final Class<T> type) {
        final RegistryKey<T> registryKey = byType(type);
        if (registryKey == null) {
            return null;
        }
        final RegistryEntry<?, T> entry = PaperRegistries.getEntry((RegistryKey<? super T>)registryKey);
        final RegistryHolder<T> registry = (RegistryHolder<T>)this.registries.get(registryKey);
        if (registry != null) {
            return registry.get();
        }
        if (entry instanceof DelayedRegistryEntry) {
            final RegistryHolder<T> delayedHolder = new RegistryHolder.Delayed<T, Object>();
            this.registries.put(registryKey, delayedHolder);
            return delayedHolder.get();
        }
        return null;
    }
    
    @Override
    public <T extends Keyed> Registry<T> getRegistry(final RegistryKey<T> key) {
        if (PaperRegistries.getEntry((RegistryKey<? super Keyed>)key) == null) {
            throw new NoSuchElementException(String.valueOf(key) + " is not a valid registry key");
        }
        final RegistryHolder<T> registryHolder = (RegistryHolder<T>)this.registries.get(key);
        if (registryHolder == null) {
            throw new IllegalArgumentException(String.valueOf(key) + " points to a registry that is not available yet");
        }
        return possiblyUnwrap(registryHolder.get());
    }
    
    public <M, T extends Keyed, B extends PaperRegistryBuilder<M, T>> WritableCraftRegistry<M, T, B> getWritableRegistry(final RegistryKey<T> key) {
        final Registry<T> registry = this.getRegistry(key);
        if (registry instanceof final WritableCraftRegistry writableCraftRegistry) {
            return writableCraftRegistry;
        }
        throw new IllegalArgumentException(String.valueOf(key) + " does not point to a writable registry");
    }
    
    private static <T extends Keyed> Registry<T> possiblyUnwrap(final Registry<T> registry) {
        if (registry instanceof final DelayedRegistry delayedRegistry2) {
            final DelayedRegistry<T, ?> delayedRegistry = delayedRegistry2;
            return delayedRegistry.delegate();
        }
        return registry;
    }
    
    public <M> void registerReloadableRegistry(final net.minecraft.core.Registry<M> registry) {
        this.registerRegistry(registry, true);
    }
    
    public <M> void registerRegistry(final net.minecraft.core.Registry<M> registry) {
        this.registerRegistry(registry, false);
    }
    
    public <M> void lockReferenceHolders(final ResourceKey<? extends net.minecraft.core.Registry<M>> resourceKey) {
        final RegistryEntry<M, Keyed> entry = PaperRegistries.getEntry(resourceKey);
        if (entry != null) {
            final RegistryEntryMeta<M, Keyed> meta = entry.meta();
            if (meta instanceof RegistryEntryMeta.ServerSide) {
                final RegistryEntryMeta.ServerSide<M, Keyed> serverSide = (RegistryEntryMeta.ServerSide<M, Keyed>)meta;
                if (serverSide.registryTypeMapper().constructorUsesHolder()) {
                    final CraftRegistry<?, M> registry = (CraftRegistry)this.getRegistry(entry.apiKey());
                    registry.lockReferenceHolders();
                }
            }
        }
    }
    
    private <M, B extends Keyed, R extends Registry<B>> void registerRegistry(final net.minecraft.core.Registry<M> registry, final boolean replace) {
        final RegistryEntry<M, B> entry = PaperRegistries.getEntry(registry.key());
        if (entry == null) {
            return;
        }
        final RegistryHolder<B> registryHolder = (RegistryHolder<B>)this.registries.get(entry.apiKey());
        if (registryHolder == null || replace) {
            this.registries.put(entry.apiKey(), entry.createRegistryHolder(registry));
        }
        else {
            if (!(registryHolder instanceof RegistryHolder.Delayed) || !(entry instanceof DelayedRegistryEntry)) {
                throw new IllegalArgumentException(String.valueOf(registry.key()) + " has already been created");
            }
            final DelayedRegistryEntry<M, B> delayedEntry = (DelayedRegistryEntry)entry;
            ((RegistryHolder.Delayed)registryHolder).loadFrom(delayedEntry, registry);
        }
    }
    
    @Deprecated
    @VisibleForTesting
    public static <T extends Keyed> RegistryKey<T> byType(final Class<T> type) {
        return (RegistryKey)LegacyRegistryIdentifiers.CLASS_TO_KEY_MAP.get(type);
    }
}
