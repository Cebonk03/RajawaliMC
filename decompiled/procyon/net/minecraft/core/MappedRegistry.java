// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.function.BiConsumer;
import java.util.Collection;
import com.google.common.collect.ImmutableMap;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.FluidTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import java.util.Collections;
import java.util.Set;
import com.google.common.collect.Iterators;
import java.util.Iterator;
import java.util.function.Function;
import java.util.Objects;
import java.util.IdentityHashMap;
import java.util.HashMap;
import net.minecraft.util.Util;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import com.google.common.collect.UnmodifiableIterator;
import ca.spottedleaf.moonrise.patches.fluid.FluidFluidState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.registries.Registries;
import java.util.stream.Stream;
import java.util.Optional;
import net.minecraft.tags.TagKey;
import com.mojang.serialization.Lifecycle;
import net.minecraft.resources.Identifier;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.resources.ResourceKey;

public class MappedRegistry<T> implements WritableRegistry<T>
{
    private final ResourceKey<? extends Registry<T>> key;
    private final ObjectList<Holder.Reference<T>> byId;
    private final Reference2IntMap<T> toId;
    private final Map<Identifier, Holder.Reference<T>> byLocation;
    private final Map<ResourceKey<T>, Holder.Reference<T>> byKey;
    private final Map<T, Holder.Reference<T>> byValue;
    private final Map<ResourceKey<T>, RegistrationInfo> registrationInfos;
    private Lifecycle registryLifecycle;
    private final Map<TagKey<T>, HolderSet.Named<T>> frozenTags;
    TagSet<T> allTags;
    private boolean frozen;
    private Map<T, Holder.Reference<T>> unregisteredIntrusiveHolders;
    private final Map<Identifier, T> temporaryUnfrozenMap;
    
    @Override
    public Optional<T> getValueForCopying(final ResourceKey<T> resourceKey) {
        return this.frozen ? this.getOptional(resourceKey) : Optional.ofNullable(this.temporaryUnfrozenMap.get(resourceKey.identifier()));
    }
    
    @Override
    public Stream<HolderSet.Named<T>> listTags() {
        return this.getTags();
    }
    
    private void injectFluidRegister(final ResourceKey<?> resourceKey, final T object) {
        if (resourceKey.registryKey() == Registries.FLUID) {
            for (final FluidState possibleState : ((Fluid)object).getStateDefinition().getPossibleStates()) {
                possibleState.moonrise$initCaches();
            }
        }
    }
    
    public MappedRegistry(final ResourceKey<? extends Registry<T>> key, final Lifecycle registryLifecycle) {
        this(key, registryLifecycle, false);
    }
    
    public MappedRegistry(final ResourceKey<? extends Registry<T>> key, final Lifecycle registryLifecycle, final boolean hasIntrusiveHolders) {
        this.byId = new ObjectArrayList<Holder.Reference<T>>(256);
        this.toId = Util.make(new Reference2IntOpenHashMap(2048), map -> map.defaultReturnValue(-1));
        this.byLocation = new HashMap<Identifier, Holder.Reference<T>>(2048);
        this.byKey = new HashMap<ResourceKey<T>, Holder.Reference<T>>(2048);
        this.byValue = new IdentityHashMap<T, Holder.Reference<T>>(2048);
        this.registrationInfos = new IdentityHashMap<ResourceKey<T>, RegistrationInfo>(2048);
        this.frozenTags = new IdentityHashMap<TagKey<T>, HolderSet.Named<T>>();
        this.allTags = TagSet.unbound();
        this.temporaryUnfrozenMap = new HashMap<Identifier, T>();
        this.key = key;
        this.registryLifecycle = registryLifecycle;
        if (hasIntrusiveHolders) {
            this.unregisteredIntrusiveHolders = new IdentityHashMap<T, Holder.Reference<T>>();
        }
    }
    
    @Override
    public ResourceKey<? extends Registry<T>> key() {
        return this.key;
    }
    
    @Override
    public String toString() {
        return "Registry[" + String.valueOf(this.key) + " (" + String.valueOf(this.registryLifecycle) + ")]";
    }
    
    private void validateWrite() {
        if (this.frozen) {
            throw new IllegalStateException("Registry is already frozen");
        }
    }
    
    public void validateWrite(final ResourceKey<T> key) {
        if (this.frozen) {
            throw new IllegalStateException("Registry is already frozen (trying to add key " + String.valueOf(key));
        }
    }
    
    @Override
    public Holder.Reference<T> register(final ResourceKey<T> key, final T value, final RegistrationInfo registrationInfo) {
        this.validateWrite(key);
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        if (this.byLocation.containsKey(key.identifier())) {
            throw Util.pauseInIde(new IllegalStateException("Adding duplicate key '" + String.valueOf(key) + "' to registry"));
        }
        if (this.byValue.containsKey(value)) {
            throw Util.pauseInIde(new IllegalStateException("Adding duplicate value '" + String.valueOf(value) + "' to registry"));
        }
        Holder.Reference<T> reference;
        if (this.unregisteredIntrusiveHolders != null) {
            reference = this.unregisteredIntrusiveHolders.remove(value);
            if (reference == null) {
                throw new AssertionError("Missing intrusive holder for " + String.valueOf(key) + ":" + String.valueOf(value));
            }
            reference.bindKey(key);
        }
        else {
            reference = this.byKey.computeIfAbsent(key, resourceKey -> Holder.Reference.createStandAlone((HolderOwner<Object>)this, resourceKey));
        }
        this.byKey.put(key, reference);
        this.byLocation.put(key.identifier(), reference);
        this.byValue.put(value, reference);
        final int size = this.byId.size();
        this.byId.add(reference);
        this.toId.put(value, size);
        this.registrationInfos.put(key, registrationInfo);
        this.registryLifecycle = this.registryLifecycle.add(registrationInfo.lifecycle());
        this.temporaryUnfrozenMap.put(key.identifier(), value);
        this.injectFluidRegister(key, value);
        return reference;
    }
    
    @Override
    public Identifier getKey(final T value) {
        final Holder.Reference<T> reference = this.byValue.get(value);
        return (reference != null) ? reference.key().identifier() : null;
    }
    
    @Override
    public Optional<ResourceKey<T>> getResourceKey(final T value) {
        return Optional.ofNullable(this.byValue.get(value)).map((Function<? super Holder.Reference, ? extends ResourceKey<T>>)Holder.Reference::key);
    }
    
    @Override
    public int getId(final T value) {
        return this.toId.getInt(value);
    }
    
    @Override
    public T getValue(final ResourceKey<T> key) {
        return getValueFromNullable(this.byKey.get(key));
    }
    
    @Override
    public T byId(final int id) {
        return (T)((id >= 0 && id < this.byId.size()) ? this.byId.get(id).value() : null);
    }
    
    @Override
    public Optional<Holder.Reference<T>> get(final int index) {
        return (Optional<Holder.Reference<T>>)((index >= 0 && index < this.byId.size()) ? Optional.ofNullable(this.byId.get(index)) : Optional.empty());
    }
    
    @Override
    public Optional<Holder.Reference<T>> get(final Identifier key) {
        return (Optional<Holder.Reference<T>>)Optional.ofNullable(this.byLocation.get(key));
    }
    
    @Override
    public Optional<Holder.Reference<T>> get(final ResourceKey<T> resourceKey) {
        return (Optional<Holder.Reference<T>>)Optional.ofNullable(this.byKey.get(resourceKey));
    }
    
    @Override
    public Optional<Holder.Reference<T>> getAny() {
        return (Optional<Holder.Reference<T>>)(this.byId.isEmpty() ? Optional.empty() : Optional.of(this.byId.getFirst()));
    }
    
    @Override
    public Holder<T> wrapAsHolder(final T value) {
        final Holder.Reference<T> reference = this.byValue.get(value);
        return (reference != null) ? reference : Holder.direct(value);
    }
    
    Holder.Reference<T> getOrCreateHolderOrThrow(final ResourceKey<T> key) {
        return this.byKey.computeIfAbsent(key, key1 -> {
            if (this.unregisteredIntrusiveHolders != null) {
                throw new IllegalStateException("This registry can't create new holders without value");
            }
            else {
                this.validateWrite(key1);
                return Holder.Reference.createStandAlone((HolderOwner<Object>)this, key1);
            }
        });
    }
    
    @Override
    public int size() {
        return this.byKey.size();
    }
    
    @Override
    public Optional<RegistrationInfo> registrationInfo(final ResourceKey<T> key) {
        return Optional.ofNullable(this.registrationInfos.get(key));
    }
    
    @Override
    public Lifecycle registryLifecycle() {
        return this.registryLifecycle;
    }
    
    @Override
    public Iterator<T> iterator() {
        return Iterators.transform((Iterator<Holder.Reference<T>>)this.byId.iterator(), (com.google.common.base.Function<? super Holder.Reference<T>, ? extends T>)Holder::value);
    }
    
    @Override
    public T getValue(final Identifier key) {
        final Holder.Reference<T> reference = this.byLocation.get(key);
        return getValueFromNullable(reference);
    }
    
    private static <T> T getValueFromNullable(final Holder.Reference<T> holder) {
        return (holder != null) ? holder.value() : null;
    }
    
    @Override
    public Set<Identifier> keySet() {
        return Collections.unmodifiableSet((Set<? extends Identifier>)this.byLocation.keySet());
    }
    
    @Override
    public Set<ResourceKey<T>> registryKeySet() {
        return Collections.unmodifiableSet((Set<? extends ResourceKey<T>>)this.byKey.keySet());
    }
    
    @Override
    public Set<Map.Entry<ResourceKey<T>, T>> entrySet() {
        return Collections.unmodifiableSet((Set<? extends Map.Entry<ResourceKey<T>, T>>)Util.mapValuesLazy(this.byKey, Holder::value).entrySet());
    }
    
    @Override
    public Stream<Holder.Reference<T>> listElements() {
        return this.byId.stream();
    }
    
    @Override
    public Stream<HolderSet.Named<T>> getTags() {
        return this.allTags.getTags();
    }
    
    HolderSet.Named<T> getOrCreateTagForRegistration(final TagKey<T> key) {
        return this.frozenTags.computeIfAbsent(key, this::createTag);
    }
    
    private HolderSet.Named<T> createTag(final TagKey<T> key) {
        return new HolderSet.Named<T>(this, key);
    }
    
    @Override
    public boolean isEmpty() {
        return this.byKey.isEmpty();
    }
    
    @Override
    public Optional<Holder.Reference<T>> getRandom(final RandomSource random) {
        return Util.getRandomSafe(this.byId, random);
    }
    
    @Override
    public boolean containsKey(final Identifier key) {
        return this.byLocation.containsKey(key);
    }
    
    @Override
    public boolean containsKey(final ResourceKey<T> key) {
        return this.byKey.containsKey(key);
    }
    
    @Override
    public Registry<T> freeze() {
        if (this.frozen) {
            return this;
        }
        this.frozen = true;
        this.temporaryUnfrozenMap.clear();
        this.byValue.forEach((object, reference) -> reference.bindValue(object));
        final List<Identifier> list = this.byKey.entrySet().stream().filter(entry -> !entry.getValue().isBound()).map(entry -> entry.getKey().identifier()).sorted().toList();
        if (!list.isEmpty()) {
            throw new IllegalStateException("Unbound values in registry " + String.valueOf(this.key()) + ": " + String.valueOf(list));
        }
        if (this.unregisteredIntrusiveHolders != null) {
            if (!this.unregisteredIntrusiveHolders.isEmpty()) {
                throw new IllegalStateException("Some intrusive holders were not registered: " + String.valueOf(this.unregisteredIntrusiveHolders.values()));
            }
            this.unregisteredIntrusiveHolders = null;
        }
        if (this.allTags.isBound()) {
            throw new IllegalStateException("Tags already present before freezing");
        }
        final List<Identifier> list2 = this.frozenTags.entrySet().stream().filter(entry -> !entry.getValue().isBound()).map(entry -> entry.getKey().location()).sorted().toList();
        if (!list2.isEmpty()) {
            throw new IllegalStateException("Unbound tags in registry " + String.valueOf(this.key()) + ": " + String.valueOf(list2));
        }
        this.allTags = TagSet.fromMap(this.frozenTags);
        this.refreshTagsInHolders();
        return this;
    }
    
    @Override
    public Holder.Reference<T> createIntrusiveHolder(final T value) {
        if (this.unregisteredIntrusiveHolders == null) {
            throw new IllegalStateException("This registry can't create intrusive holders");
        }
        this.validateWrite();
        return this.unregisteredIntrusiveHolders.computeIfAbsent(value, object -> Holder.Reference.createIntrusive((HolderOwner<Object>)this, object));
    }
    
    @Override
    public Optional<HolderSet.Named<T>> get(final TagKey<T> tagKey) {
        return this.allTags.get(tagKey);
    }
    
    private Holder.Reference<T> validateAndUnwrapTagElement(final TagKey<T> key, final Holder<T> value) {
        if (!value.canSerializeIn(this)) {
            throw new IllegalStateException("Can't create named set " + String.valueOf(key) + " containing value " + String.valueOf(value) + " from outside registry " + String.valueOf(this));
        }
        if (value instanceof final Holder.Reference reference2) {
            final Holder.Reference<T> reference = reference2;
            return reference;
        }
        throw new IllegalStateException("Found direct holder " + String.valueOf(value) + " value in tag " + String.valueOf(key));
    }
    
    @Override
    public void bindTag(final TagKey<T> tag, final List<Holder<T>> values) {
        this.validateWrite();
        this.getOrCreateTagForRegistration(tag).bind(values);
    }
    
    void refreshTagsInHolders() {
        final Map<Holder.Reference<T>, List<TagKey<T>>> map = new IdentityHashMap<Holder.Reference<T>, List<TagKey<T>>>();
        this.byKey.values().forEach(reference -> map.put(reference, new ArrayList()));
        this.allTags.forEach((tagKey, named) -> {
            named.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Holder<T> holder = iterator.next();
                final Holder.Reference<T> reference2 = this.validateAndUnwrapTagElement(tagKey, holder);
                if (tagKey == FluidTags.WATER) {
                    reference2.isWater = true;
                }
                else if (tagKey == FluidTags.LAVA) {
                    reference2.isLava = true;
                }
                map.get(reference2).add(tagKey);
            }
            return;
        });
        map.forEach(Holder.Reference::bindTags);
    }
    
    public void bindAllTagsToEmpty() {
        this.validateWrite();
        this.frozenTags.values().forEach(named -> named.bind(List.of()));
    }
    
    @Override
    public HolderGetter<T> createRegistrationLookup() {
        this.validateWrite();
        return new HolderGetter<T>() {
            @Override
            public Optional<Holder.Reference<T>> get(final ResourceKey<T> resourceKey) {
                return Optional.of(this.getOrThrow(resourceKey));
            }
            
            @Override
            public Holder.Reference<T> getOrThrow(final ResourceKey<T> resourceKey) {
                return MappedRegistry.this.getOrCreateHolderOrThrow(resourceKey);
            }
            
            @Override
            public Optional<HolderSet.Named<T>> get(final TagKey<T> tagKey) {
                return Optional.of(this.getOrThrow(tagKey));
            }
            
            @Override
            public HolderSet.Named<T> getOrThrow(final TagKey<T> tagKey) {
                return MappedRegistry.this.getOrCreateTagForRegistration(tagKey);
            }
        };
    }
    
    @Override
    public Registry.PendingTags<T> prepareTagReload(final TagLoader.LoadResult<T> loadResult) {
        if (!this.frozen) {
            throw new IllegalStateException("Invalid method used for tag loading");
        }
        final ImmutableMap.Builder<TagKey<T>, HolderSet.Named<T>> builder = ImmutableMap.builder();
        final Map<TagKey<T>, List<Holder<T>>> map = new HashMap<TagKey<T>, List<Holder<T>>>();
        loadResult.tags().forEach((tagKey, list) -> {
            HolderSet.Named<T> named = this.frozenTags.get(tagKey);
            if (named == null) {
                named = this.createTag(tagKey);
            }
            builder.put(tagKey, named);
            map.put(tagKey, List.copyOf((Collection<?>)list));
            return;
        });
        final ImmutableMap<TagKey<T>, HolderSet.Named<T>> map2 = builder.build();
        final HolderLookup.RegistryLookup<T> registryLookup = new HolderLookup.RegistryLookup.Delegate<T>() {
            @Override
            public HolderLookup.RegistryLookup<T> parent() {
                return MappedRegistry.this;
            }
            
            @Override
            public Optional<HolderSet.Named<T>> get(final TagKey<T> tagKey) {
                return Optional.ofNullable((HolderSet.Named<T>)map2.get(tagKey));
            }
            
            @Override
            public Stream<HolderSet.Named<T>> listTags() {
                return map2.values().stream();
            }
        };
        return new Registry.PendingTags<T>() {
            @Override
            public ResourceKey<? extends Registry<? extends T>> key() {
                return (ResourceKey<? extends Registry<? extends T>>)MappedRegistry.this.key();
            }
            
            @Override
            public int size() {
                return map.size();
            }
            
            @Override
            public HolderLookup.RegistryLookup<T> lookup() {
                return registryLookup;
            }
            
            @Override
            public void apply() {
                map2.forEach((tagKey, named) -> {
                    final Object val$map = map;
                    final List<Holder<T>> list = map.getOrDefault(tagKey, List.of());
                    named.bind(list);
                    return;
                });
                MappedRegistry.this.allTags = TagSet.fromMap(map2);
                MappedRegistry.this.refreshTagsInHolders();
            }
        };
    }
    
    public void clearIntrusiveHolder(final T instance) {
        if (this.unregisteredIntrusiveHolders != null) {
            this.unregisteredIntrusiveHolders.remove(instance);
        }
    }
    
    interface TagSet<T>
    {
        default <T> TagSet<T> unbound() {
            return new TagSet<T>() {
                @Override
                public boolean isBound() {
                    return false;
                }
                
                @Override
                public Optional<HolderSet.Named<T>> get(final TagKey<T> key) {
                    throw new IllegalStateException("Tags not bound, trying to access " + String.valueOf(key));
                }
                
                @Override
                public void forEach(final BiConsumer<? super TagKey<T>, ? super HolderSet.Named<T>> action) {
                    throw new IllegalStateException("Tags not bound");
                }
                
                @Override
                public Stream<HolderSet.Named<T>> getTags() {
                    throw new IllegalStateException("Tags not bound");
                }
            };
        }
        
        default <T> TagSet<T> fromMap(final Map<TagKey<T>, HolderSet.Named<T>> map) {
            return new TagSet<T>() {
                @Override
                public boolean isBound() {
                    return true;
                }
                
                @Override
                public Optional<HolderSet.Named<T>> get(final TagKey<T> key) {
                    return Optional.ofNullable((HolderSet.Named<T>)map.get(key));
                }
                
                @Override
                public void forEach(final BiConsumer<? super TagKey<T>, ? super HolderSet.Named<T>> action) {
                    map.forEach(action);
                }
                
                @Override
                public Stream<HolderSet.Named<T>> getTags() {
                    return map.values().stream();
                }
            };
        }
        
        boolean isBound();
        
        Optional<HolderSet.Named<T>> get(final TagKey<T> p0);
        
        void forEach(final BiConsumer<? super TagKey<T>, ? super HolderSet.Named<T>> p0);
        
        Stream<HolderSet.Named<T>> getTags();
    }
}
