// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.function.Supplier;
import net.minecraft.tags.TagKey;
import java.util.Iterator;
import net.minecraft.data.worldgen.BootstrapContext;
import com.google.common.collect.ImmutableMap;
import net.minecraft.resources.Identifier;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.apache.commons.lang3.mutable.MutableObject;
import com.mojang.serialization.DynamicOps;
import java.util.HashMap;
import net.minecraft.resources.RegistryOps;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Map;
import com.mojang.serialization.Lifecycle;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import java.util.ArrayList;
import java.util.List;

public class RegistrySetBuilder
{
    private final List<RegistryStub<?>> entries;
    
    public RegistrySetBuilder() {
        this.entries = new ArrayList<RegistryStub<?>>();
    }
    
    static <T> HolderGetter<T> wrapContextLookup(final HolderLookup.RegistryLookup<T> lookup) {
        return new EmptyTagLookup<T>(lookup) {
            @Override
            public Optional<Holder.Reference<T>> get(final ResourceKey<T> resourceKey) {
                return lookup.get(resourceKey);
            }
        };
    }
    
    static <T> HolderLookup.RegistryLookup<T> lookupFromMap(final ResourceKey<? extends Registry<? extends T>> registryKey, final Lifecycle registryLifecycle, final HolderOwner<T> owner, final Map<ResourceKey<T>, Holder.Reference<T>> elements) {
        return new EmptyTagRegistryLookup<T>(owner) {
            @Override
            public Optional<T> getValueForCopying(final ResourceKey<T> resourceKey) {
                return this.get(resourceKey).map((Function<? super Holder.Reference<T>, ? extends T>)Holder.Reference::value);
            }
            
            @Override
            public ResourceKey<? extends Registry<? extends T>> key() {
                return registryKey;
            }
            
            @Override
            public Lifecycle registryLifecycle() {
                return registryLifecycle;
            }
            
            @Override
            public Optional<Holder.Reference<T>> get(final ResourceKey<T> resourceKey) {
                return Optional.ofNullable((Holder.Reference<T>)elements.get(resourceKey));
            }
            
            @Override
            public Stream<Holder.Reference<T>> listElements() {
                return elements.values().stream();
            }
        };
    }
    
    public <T> RegistrySetBuilder add(final ResourceKey<? extends Registry<T>> key, final Lifecycle lifecycle, final RegistryBootstrap<T> bootstrap) {
        this.entries.add(new RegistryStub<Object>((ResourceKey<? extends Registry<Object>>)key, lifecycle, (RegistryBootstrap<Object>)bootstrap));
        return this;
    }
    
    public <T> RegistrySetBuilder add(final ResourceKey<? extends Registry<T>> key, final RegistryBootstrap<T> bootstrap) {
        return this.add(key, Lifecycle.stable(), bootstrap);
    }
    
    private BuildState createState(final RegistryAccess registryAccess) {
        final BuildState buildState = BuildState.create(registryAccess, this.entries.stream().map((Function<? super Object, ? extends ResourceKey<? extends Registry<?>>>)RegistryStub::key));
        this.entries.forEach(entry -> entry.apply(buildState));
        return buildState;
    }
    
    private static HolderLookup.Provider buildProviderWithContext(final UniversalOwner owner, final RegistryAccess registryAccess, final Stream<HolderLookup.RegistryLookup<?>> lookups) {
        record Entry<T>(HolderLookup.RegistryLookup<T> lookup, RegistryOps.RegistryInfo<T> opsInfo) {
            public static <T> Entry<T> createForContextRegistry(final HolderLookup.RegistryLookup<T> lookup) {
                return new Entry<T>(new EmptyTagLookupWrapper<T>(lookup, lookup), RegistryOps.RegistryInfo.fromRegistryLookup(lookup));
            }
            
            public static <T> Entry<T> createForNewRegistry(final UniversalOwner owner1, final HolderLookup.RegistryLookup<T> lookup) {
                return new Entry<T>(new EmptyTagLookupWrapper<T>(owner1.cast(), lookup), new RegistryOps.RegistryInfo<T>(owner1.cast(), lookup, lookup.registryLifecycle()));
            }
        }
        final Map<ResourceKey<? extends Registry<?>>, Entry<?>> map = new HashMap<ResourceKey<? extends Registry<?>>, Entry<?>>();
        registryAccess.registries().forEach(registry -> map.put(registry.key(), Entry.createForContextRegistry((HolderLookup.RegistryLookup<Object>)registry.value())));
        lookups.forEach(lookup -> map.put(lookup.key(), Entry.createForNewRegistry(owner, (HolderLookup.RegistryLookup<Object>)lookup)));
        return new HolderLookup.Provider() {
            @Override
            public Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys() {
                return map.keySet().stream();
            }
            
             <T> Optional<Entry<T>> getEntry(final ResourceKey<? extends Registry<? extends T>> registryKey) {
                return Optional.ofNullable((Entry<T>)map.get(registryKey));
            }
            
            @Override
            public <T> Optional<HolderLookup.RegistryLookup<T>> lookup(final ResourceKey<? extends Registry<? extends T>> registryKey) {
                return this.getEntry((ResourceKey<? extends Registry<?>>)registryKey).map((Function<? super Entry<Object>, ? extends HolderLookup.RegistryLookup<T>>)Entry::lookup);
            }
            
            @Override
            public <V> RegistryOps<V> createSerializationContext(final DynamicOps<V> ops) {
                return RegistryOps.create(ops, new RegistryOps.RegistryInfoLookup() {
                    @Override
                    public <T> Optional<RegistryOps.RegistryInfo<T>> lookup(final ResourceKey<? extends Registry<? extends T>> registryKey) {
                        return Provider.this.getEntry((ResourceKey<? extends Registry<?>>)registryKey).map((Function<? super Entry<Object>, ? extends RegistryOps.RegistryInfo<T>>)Entry::opsInfo);
                    }
                    
                    @Override
                    public HolderLookup.Provider lookupForValueCopyViaBuilders() {
                        throw new UnsupportedOperationException("Not implemented");
                    }
                });
            }
        };
    }
    
    public HolderLookup.Provider build(final RegistryAccess registryAccess) {
        final BuildState buildState = this.createState(registryAccess);
        final Stream<HolderLookup.RegistryLookup<?>> stream = this.entries.stream().map(entry -> entry.collectRegisteredValues(buildState).buildAsLookup(buildState.owner));
        final HolderLookup.Provider provider = buildProviderWithContext(buildState.owner, registryAccess, stream);
        buildState.reportNotCollectedHolders();
        buildState.reportUnclaimedRegisteredValues();
        buildState.throwOnError();
        return provider;
    }
    
    private HolderLookup.Provider createLazyFullPatchedRegistries(final RegistryAccess registry, final HolderLookup.Provider lookupProvider, final Cloner.Factory clonerFactory, final Map<ResourceKey<? extends Registry<?>>, RegistryContents<?>> registries, final HolderLookup.Provider registryLookupProvider) {
        final UniversalOwner universalOwner = new UniversalOwner();
        final MutableObject<HolderLookup.Provider> mutableObject = new MutableObject<HolderLookup.Provider>();
        final List<HolderLookup.RegistryLookup<?>> list = registries.keySet().stream().map(key -> this.createLazyFullPatchedRegistries((HolderOwner<Object>)universalOwner, clonerFactory, key, registryLookupProvider, lookupProvider, mutableObject)).collect((Collector<? super Object, ?, List<HolderLookup.RegistryLookup<?>>>)Collectors.toUnmodifiableList());
        final HolderLookup.Provider provider = buildProviderWithContext(universalOwner, registry, list.stream());
        mutableObject.setValue(provider);
        return provider;
    }
    
    private <T> HolderLookup.RegistryLookup<T> createLazyFullPatchedRegistries(final HolderOwner<T> owner, final Cloner.Factory clonerFactory, final ResourceKey<? extends Registry<? extends T>> registryKey, final HolderLookup.Provider registryLookupProvider, final HolderLookup.Provider lookupProvider, final MutableObject<HolderLookup.Provider> object) {
        final Cloner<T> cloner = clonerFactory.cloner(registryKey);
        if (cloner == null) {
            throw new NullPointerException("No cloner for " + String.valueOf(registryKey.identifier()));
        }
        final Map<ResourceKey<T>, Holder.Reference<T>> map = new HashMap<ResourceKey<T>, Holder.Reference<T>>();
        final HolderLookup.RegistryLookup<T> registryLookup = registryLookupProvider.lookupOrThrow(registryKey);
        registryLookup.listElements().forEach(element -> {
            final ResourceKey<Object> resourceKey = element.key();
            final LazyHolder<Object> lazyHolder = new LazyHolder<Object>(owner, resourceKey);
            lazyHolder.supplier = (Supplier<Object>)(() -> cloner.clone(element.value(), registryLookupProvider, (HolderLookup.Provider)object.get()));
            map.put(resourceKey, lazyHolder);
            return;
        });
        final HolderLookup.RegistryLookup<T> registryLookup2 = lookupProvider.lookupOrThrow(registryKey);
        registryLookup2.listElements().forEach(element -> {
            final ResourceKey<Object> resourceKey2 = element.key();
            map.computeIfAbsent(resourceKey2, resourceKey1 -> {
                final LazyHolder<Object> lazyHolder2 = new LazyHolder<Object>(owner, resourceKey);
                lazyHolder2.supplier = (Supplier<Object>)(() -> cloner.clone(element.value(), lookupProvider, (HolderLookup.Provider)object.get()));
                return lazyHolder2;
            });
            return;
        });
        final Lifecycle lifecycle = registryLookup.registryLifecycle().add(registryLookup2.registryLifecycle());
        return lookupFromMap(registryKey, lifecycle, owner, map);
    }
    
    public PatchedRegistries buildPatch(final RegistryAccess registryAccess, final HolderLookup.Provider lookupProvider, final Cloner.Factory clonerFactory) {
        final BuildState buildState = this.createState(registryAccess);
        final Map<ResourceKey<? extends Registry<?>>, RegistryContents<?>> map = new HashMap<ResourceKey<? extends Registry<?>>, RegistryContents<?>>();
        this.entries.stream().map(entry -> entry.collectRegisteredValues(buildState)).forEach(registryContents -> map.put(registryContents.key, registryContents));
        final Set<ResourceKey<? extends Registry<?>>> set = registryAccess.listRegistryKeys().collect((Collector<? super ResourceKey<? extends Registry<?>>, ?, Set<ResourceKey<? extends Registry<?>>>>)Collectors.toUnmodifiableSet());
        lookupProvider.listRegistryKeys().filter(registry -> !set.contains(registry)).forEach(registry -> map.putIfAbsent(registry, new RegistryContents(registry, Lifecycle.stable(), Map.of())));
        final Stream<HolderLookup.RegistryLookup<?>> stream = map.values().stream().map(registryContents -> registryContents.buildAsLookup(buildState.owner));
        final HolderLookup.Provider provider = buildProviderWithContext(buildState.owner, registryAccess, stream);
        buildState.reportUnclaimedRegisteredValues();
        buildState.throwOnError();
        final HolderLookup.Provider provider2 = this.createLazyFullPatchedRegistries(registryAccess, lookupProvider, clonerFactory, map, provider);
        return new PatchedRegistries(provider2, provider);
    }
    
    record BuildState(UniversalOwner owner, UniversalLookup lookup, Map<Identifier, HolderGetter<?>> registries, Map<ResourceKey<?>, RegisteredValue<?>> registeredValues, List<RuntimeException> errors) {
        public static BuildState create(final RegistryAccess registryAccess, final Stream<ResourceKey<? extends Registry<?>>> registries) {
            final UniversalOwner universalOwner = new UniversalOwner();
            final List<RuntimeException> list = new ArrayList<RuntimeException>();
            final UniversalLookup universalLookup = new UniversalLookup(universalOwner);
            final ImmutableMap.Builder<Identifier, HolderGetter<?>> builder = ImmutableMap.builder();
            registryAccess.registries().forEach(registryEntry -> builder.put(registryEntry.key().identifier(), RegistrySetBuilder.wrapContextLookup((HolderLookup.RegistryLookup<Object>)registryEntry.value())));
            registries.forEach(registryKey -> builder.put(registryKey.identifier(), universalLookup));
            return new BuildState(universalOwner, universalLookup, builder.build(), new HashMap<ResourceKey<?>, RegisteredValue<?>>(), list);
        }
        
        public <T> BootstrapContext<T> bootstrapContext() {
            return new BootstrapContext<T>() {
                @Override
                public Holder.Reference<T> register(final ResourceKey<T> key, final T value, final Lifecycle registryLifecycle) {
                    final RegisteredValue<?> registeredValue = BuildState.this.registeredValues.put(key, new RegisteredValue<Object>(value, registryLifecycle));
                    if (registeredValue != null) {
                        BuildState.this.errors.add(new IllegalStateException("Duplicate registration for " + String.valueOf(key) + ", new=" + String.valueOf(value) + ", old=" + String.valueOf(registeredValue.value)));
                    }
                    return BuildState.this.lookup.getOrCreate(key);
                }
                
                @Override
                public <S> HolderGetter<S> lookup(final ResourceKey<? extends Registry<? extends S>> registryKey) {
                    return (HolderGetter)BuildState.this.registries.getOrDefault(registryKey.identifier(), BuildState.this.lookup);
                }
            };
        }
        
        public void reportUnclaimedRegisteredValues() {
            this.registeredValues.forEach((resourceKey, registeredValue) -> this.errors.add(new IllegalStateException("Orpaned value " + String.valueOf(registeredValue.value) + " for key " + String.valueOf(resourceKey))));
        }
        
        public void reportNotCollectedHolders() {
            for (ResourceKey<Object> resourceKey : this.lookup.holders.keySet()) {
                this.errors.add(new IllegalStateException("Unreferenced key: " + String.valueOf(resourceKey)));
            }
        }
        
        public void throwOnError() {
            if (!this.errors.isEmpty()) {
                final IllegalStateException illegalStateException = new IllegalStateException("Errors during registry creation");
                for (final RuntimeException runtimeException : this.errors) {
                    illegalStateException.addSuppressed(runtimeException);
                }
                throw illegalStateException;
            }
        }
    }
    
    abstract static class EmptyTagLookup<T> implements HolderGetter<T>
    {
        protected final HolderOwner<T> owner;
        
        protected EmptyTagLookup(final HolderOwner<T> owner) {
            this.owner = owner;
        }
        
        @Override
        public Optional<HolderSet.Named<T>> get(final TagKey<T> tagKey) {
            return Optional.of(HolderSet.emptyNamed(this.owner, tagKey));
        }
    }
    
    static class EmptyTagLookupWrapper<T> extends EmptyTagRegistryLookup<T> implements HolderLookup.RegistryLookup.Delegate<T>
    {
        private final HolderLookup.RegistryLookup<T> parent;
        
        EmptyTagLookupWrapper(final HolderOwner<T> owner, final HolderLookup.RegistryLookup<T> parent) {
            super(owner);
            this.parent = parent;
        }
        
        @Override
        public HolderLookup.RegistryLookup<T> parent() {
            return this.parent;
        }
    }
    
    abstract static class EmptyTagRegistryLookup<T> extends EmptyTagLookup<T> implements HolderLookup.RegistryLookup<T>
    {
        protected EmptyTagRegistryLookup(final HolderOwner<T> owner) {
            super(owner);
        }
        
        @Override
        public Stream<HolderSet.Named<T>> listTags() {
            throw new UnsupportedOperationException("Tags are not available in datagen");
        }
    }
    
    static class LazyHolder<T> extends Holder.Reference<T>
    {
        Supplier<T> supplier;
        
        protected LazyHolder(final HolderOwner<T> owner, final ResourceKey<T> key) {
            super(Type.STAND_ALONE, (HolderOwner<Object>)owner, (ResourceKey<Object>)key, null);
        }
        
        @Override
        protected void bindValue(final T value) {
            super.bindValue(value);
            this.supplier = null;
        }
        
        @Override
        public T value() {
            if (this.supplier != null) {
                this.bindValue(this.supplier.get());
            }
            return super.value();
        }
    }
    
    record PatchedRegistries(HolderLookup.Provider full, HolderLookup.Provider patches) {}
    
    record RegisteredValue<T>(T value, Lifecycle lifecycle) {}
    
    record RegistryContents<T>(ResourceKey<? extends Registry<? extends T>> key, Lifecycle lifecycle, Map<ResourceKey<T>, ValueAndHolder<T>> values) {
        public HolderLookup.RegistryLookup<T> buildAsLookup(final UniversalOwner owner) {
            final Map<ResourceKey<T>, Holder.Reference<T>> map = this.values.entrySet().stream().collect(Collectors.toUnmodifiableMap((Function<? super Object, ? extends ResourceKey<T>>)Map.Entry::getKey, entry -> {
                final ValueAndHolder<T> valueAndHolder = entry.getValue();
                final Holder.Reference<T> reference = valueAndHolder.holder().orElseGet(() -> Holder.Reference.createStandAlone(owner.cast(), entry.getKey()));
                reference.bindValue(valueAndHolder.value().value());
                return reference;
            }));
            return RegistrySetBuilder.lookupFromMap(this.key, this.lifecycle, owner.cast(), map);
        }
    }
    
    record RegistryStub<T>(ResourceKey<? extends Registry<T>> key, Lifecycle lifecycle, RegistryBootstrap<T> bootstrap) {
        void apply(final BuildState state) {
            this.bootstrap.run(state.bootstrapContext());
        }
        
        public RegistryContents<T> collectRegisteredValues(final BuildState buildState) {
            final Map<ResourceKey<T>, ValueAndHolder<T>> map = new HashMap<ResourceKey<T>, ValueAndHolder<T>>();
            final Iterator<Map.Entry<ResourceKey<?>, RegisteredValue<?>>> iterator = buildState.registeredValues.entrySet().iterator();
            while (iterator.hasNext()) {
                final Map.Entry<ResourceKey<?>, RegisteredValue<?>> entry = iterator.next();
                final ResourceKey<?> resourceKey = entry.getKey();
                if (resourceKey.isFor(this.key)) {
                    final RegisteredValue<T> registeredValue = (RegisteredValue<T>)entry.getValue();
                    final Holder.Reference<T> reference = (Holder.Reference<T>)buildState.lookup.holders.remove(resourceKey);
                    map.put((ResourceKey<T>)resourceKey, new ValueAndHolder<T>(registeredValue, (Optional<Holder.Reference<T>>)Optional.ofNullable((Holder.Reference<T>)reference)));
                    iterator.remove();
                }
            }
            return new RegistryContents<T>((ResourceKey<? extends Registry<? extends T>>)this.key, this.lifecycle, map);
        }
    }
    
    static class UniversalLookup extends EmptyTagLookup<Object>
    {
        final Map<ResourceKey<Object>, Holder.Reference<Object>> holders;
        
        public UniversalLookup(final HolderOwner<Object> owner) {
            super(owner);
            this.holders = new HashMap<ResourceKey<Object>, Holder.Reference<Object>>();
        }
        
        @Override
        public Optional<Holder.Reference<Object>> get(final ResourceKey<Object> resourceKey) {
            return Optional.of(this.getOrCreate(resourceKey));
        }
        
         <T> Holder.Reference<T> getOrCreate(final ResourceKey<T> key) {
            return (Holder.Reference)this.holders.computeIfAbsent((ResourceKey<Object>)key, resourceKey -> Holder.Reference.createStandAlone(super.owner, (ResourceKey<T>)resourceKey));
        }
    }
    
    static class UniversalOwner implements HolderOwner<Object>
    {
        public <T> HolderOwner<T> cast() {
            return (HolderOwner<T>)this;
        }
    }
    
    record ValueAndHolder<T>(RegisteredValue<T> value, Optional<Holder.Reference<T>> holder) {}
    
    @FunctionalInterface
    public interface RegistryBootstrap<T>
    {
        void run(final BootstrapContext<T> p0);
    }
}
