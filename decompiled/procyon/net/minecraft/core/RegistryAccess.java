// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.stream.Collector;
import com.google.common.collect.ImmutableMap;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;
import com.mojang.logging.LogUtils;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import org.slf4j.Logger;

public interface RegistryAccess extends HolderLookup.Provider
{
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final Frozen EMPTY = new ImmutableRegistryAccess(Map.of()).freeze();
    
     <E> Optional<Registry<E>> lookup(final ResourceKey<? extends Registry<? extends E>> p0);
    
    default <E> Registry<E> lookupOrThrow(final ResourceKey<? extends Registry<? extends E>> registryKey) {
        return (Registry)this.lookup((ResourceKey<? extends Registry<?>>)registryKey).orElseThrow(() -> new IllegalStateException("Missing registry: " + String.valueOf(registryKey)));
    }
    
    Stream<RegistryEntry<?>> registries();
    
    default Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys() {
        return this.registries().map(registryEntry -> registryEntry.key);
    }
    
    default Frozen fromRegistryOfRegistries(final Registry<? extends Registry<?>> registryOfRegistries) {
        return new Frozen() {
            @Override
            public <T> Optional<Registry<T>> lookup(final ResourceKey<? extends Registry<? extends T>> registryKey) {
                final Registry<Registry<T>> registry = (Registry<Registry<T>>)registryOfRegistries;
                return registry.getOptional((ResourceKey<Registry<T>>)registryKey);
            }
            
            @Override
            public Stream<RegistryEntry<?>> registries() {
                return registryOfRegistries.entrySet().stream().map(RegistryEntry::fromMapEntry);
            }
            
            @Override
            public Frozen freeze() {
                return this;
            }
        };
    }
    
    default Frozen freeze() {
        class FrozenAccess extends ImmutableRegistryAccess implements Frozen
        {
            protected FrozenAccess(final RegistryAccess this$0, final Stream<RegistryEntry<?>> registries) {
                super(registries);
            }
        }
        
        return new FrozenAccess(this.registries().map((Function<? super RegistryEntry<?>, ? extends RegistryEntry<?>>)RegistryEntry::freeze));
    }
    
    public static class ImmutableRegistryAccess implements RegistryAccess
    {
        private final Map<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>> registries;
        
        public ImmutableRegistryAccess(final List<? extends Registry<?>> registries) {
            this.registries = registries.stream().collect(Collectors.toUnmodifiableMap((Function<? super Object, ? extends ResourceKey<? extends Registry<?>>>)Registry::key, registry -> registry));
        }
        
        public ImmutableRegistryAccess(final Map<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>> registries) {
            this.registries = Map.copyOf(registries);
        }
        
        public ImmutableRegistryAccess(final Stream<RegistryEntry<?>> registries) {
            this.registries = registries.collect((Collector<? super RegistryEntry<?>, ?, Map<? extends ResourceKey<? extends Registry<?>>, ? extends Registry<?>>>)ImmutableMap.toImmutableMap((Function<? super RegistryEntry<?>, ?>)RegistryEntry::key, (Function<? super RegistryEntry<?>, ?>)RegistryEntry::value));
        }
        
        @Override
        public <E> Optional<Registry<E>> lookup(final ResourceKey<? extends Registry<? extends E>> registryKey) {
            return Optional.ofNullable((Registry)this.registries.get(registryKey)).map(registry -> registry);
        }
        
        @Override
        public Stream<RegistryEntry<?>> registries() {
            return this.registries.entrySet().stream().map((Function<? super Object, ? extends RegistryEntry<?>>)RegistryEntry::fromMapEntry);
        }
    }
    
    record RegistryEntry<T>(ResourceKey<? extends Registry<T>> key, Registry<T> value) {
        private static <T, R extends Registry<? extends T>> RegistryEntry<T> fromMapEntry(final Map.Entry<? extends ResourceKey<? extends Registry<?>>, R> mapEntry) {
            return fromUntyped((ResourceKey<? extends Registry<?>>)mapEntry.getKey(), mapEntry.getValue());
        }
        
        private static <T> RegistryEntry<T> fromUntyped(final ResourceKey<? extends Registry<?>> key, final Registry<?> value) {
            return new RegistryEntry<T>((ResourceKey<? extends Registry<T>>)key, (Registry<T>)value);
        }
        
        private RegistryEntry<T> freeze() {
            return new RegistryEntry<T>(this.key, this.value.freeze());
        }
    }
    
    public interface Frozen extends RegistryAccess
    {
    }
}
