// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.resources;

import com.mojang.serialization.Lifecycle;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderGetter;
import java.util.function.Function;
import net.minecraft.core.HolderOwner;
import java.util.Optional;
import net.minecraft.core.Registry;
import com.mojang.serialization.Dynamic;
import net.minecraft.core.HolderLookup;
import com.mojang.serialization.DynamicOps;

public class RegistryOps<T> extends DelegatingOps<T>
{
    public final RegistryInfoLookup lookupProvider;
    
    public static <T> RegistryOps<T> create(final DynamicOps<T> delegate, final HolderLookup.Provider registries) {
        return create(delegate, new HolderLookupAdapter(registries));
    }
    
    public static <T> RegistryOps<T> create(final DynamicOps<T> delegate, final RegistryInfoLookup lookupProvider) {
        return new RegistryOps<T>(delegate, lookupProvider);
    }
    
    public static <T> Dynamic<T> injectRegistryContext(final Dynamic<T> dynamic, final HolderLookup.Provider registries) {
        return new Dynamic<T>(registries.createSerializationContext(dynamic.getOps()), dynamic.getValue());
    }
    
    private RegistryOps(final DynamicOps<T> delegate, final RegistryInfoLookup lookupProvider) {
        super(delegate);
        this.lookupProvider = lookupProvider;
    }
    
    public <U> RegistryOps<U> withParent(final DynamicOps<U> ops) {
        return (ops == super.delegate) ? this : new RegistryOps<U>((DynamicOps<Object>)ops, this.lookupProvider);
    }
    
    public <E> Optional<HolderOwner<E>> owner(final ResourceKey<? extends Registry<? extends E>> registryKey) {
        return this.lookupProvider.lookup((ResourceKey<? extends Registry<?>>)registryKey).map((Function<? super RegistryInfo<Object>, ? extends HolderOwner<E>>)RegistryInfo::owner);
    }
    
    public <E> Optional<HolderGetter<E>> getter(final ResourceKey<? extends Registry<? extends E>> registryKey) {
        return this.lookupProvider.lookup((ResourceKey<? extends Registry<?>>)registryKey).map((Function<? super RegistryInfo<Object>, ? extends HolderGetter<E>>)RegistryInfo::getter);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            final RegistryOps<?> registryOps = (RegistryOps<?>)other;
            return super.delegate.equals(registryOps.delegate) && this.lookupProvider.equals(registryOps.lookupProvider);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return super.delegate.hashCode() * 31 + this.lookupProvider.hashCode();
    }
    
    public static <E, O> RecordCodecBuilder<O, HolderGetter<E>> retrieveGetter(final ResourceKey<? extends Registry<? extends E>> registryKey) {
        return ExtraCodecs.retrieveContext(ops -> {
            DataResult<Object> error;
            if (ops instanceof RegistryOps) {
                final RegistryOps<?> registryOps = (RegistryOps<?>)ops;
                error = registryOps.lookupProvider.lookup((ResourceKey<? extends Registry<?>>)registryKey).map(registryInfo -> DataResult.success(registryInfo.getter(), registryInfo.elementsLifecycle())).orElseGet(() -> DataResult.error(() -> "Unknown registry: " + String.valueOf(registryKey)));
            }
            else {
                error = DataResult.error(() -> "Not a registry ops");
            }
            return error;
        }).forGetter(object -> null);
    }
    
    public static <E, O> RecordCodecBuilder<O, Holder.Reference<E>> retrieveElement(final ResourceKey<E> key) {
        final ResourceKey<? extends Registry<E>> resourceKey = (ResourceKey<? extends Registry<E>>)ResourceKey.createRegistryKey(key.registry());
        return ExtraCodecs.retrieveContext(ops -> {
            DataResult<Object> error;
            if (ops instanceof RegistryOps) {
                final RegistryOps<?> registryOps = (RegistryOps<?>)ops;
                error = registryOps.lookupProvider.lookup((ResourceKey<? extends Registry<?>>)resourceKey).flatMap(registryInfo -> registryInfo.getter().get(key)).map((Function<? super Object, ? extends DataResult<Object>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Can't find value: " + String.valueOf(key)));
            }
            else {
                error = DataResult.error(() -> "Not a registry ops");
            }
            return error;
        }).forGetter(object -> null);
    }
    
    public static final class HolderLookupAdapter implements RegistryInfoLookup
    {
        private final HolderLookup.Provider lookupProvider;
        private final Map<ResourceKey<? extends Registry<?>>, Optional<? extends RegistryInfo<?>>> lookups;
        
        public HolderLookupAdapter(final HolderLookup.Provider lookupProvider) {
            this.lookups = new ConcurrentHashMap<ResourceKey<? extends Registry<?>>, Optional<? extends RegistryInfo<?>>>();
            this.lookupProvider = lookupProvider;
        }
        
        @Override
        public <E> Optional<RegistryInfo<E>> lookup(final ResourceKey<? extends Registry<? extends E>> registryKey) {
            return this.lookups.computeIfAbsent(registryKey, (Function<? super ResourceKey<? extends Registry<? extends E>>, ? extends Optional<RegistryInfo<E>>>)this::createLookup);
        }
        
        private Optional<RegistryInfo<Object>> createLookup(final ResourceKey<? extends Registry<?>> registryKey) {
            return this.lookupProvider.lookup(registryKey).map((Function<? super HolderLookup.RegistryLookup<Object>, ? extends RegistryInfo<Object>>)RegistryInfo::fromRegistryLookup);
        }
        
        @Override
        public boolean equals(final Object other) {
            if (this != other) {
                if (other instanceof final HolderLookupAdapter holderLookupAdapter) {
                    if (this.lookupProvider.equals(holderLookupAdapter.lookupProvider)) {
                        return true;
                    }
                }
                return false;
            }
            return true;
        }
        
        @Override
        public int hashCode() {
            return this.lookupProvider.hashCode();
        }
        
        @Override
        public HolderLookup.Provider lookupForValueCopyViaBuilders() {
            return this.lookupProvider;
        }
    }
    
    record RegistryInfo<T>(HolderOwner<T> owner, HolderGetter<T> getter, Lifecycle elementsLifecycle) {
        public static <T> RegistryInfo<T> fromRegistryLookup(final HolderLookup.RegistryLookup<T> registryLookup) {
            return new RegistryInfo<T>(registryLookup, registryLookup, registryLookup.registryLifecycle());
        }
    }
    
    public interface RegistryInfoLookup
    {
         <T> Optional<RegistryInfo<T>> lookup(final ResourceKey<? extends Registry<? extends T>> p0);
        
        HolderLookup.Provider lookupForValueCopyViaBuilders();
    }
}
