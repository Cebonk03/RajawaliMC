// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.function.Predicate;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlagSet;
import com.mojang.serialization.Lifecycle;
import java.util.stream.Collectors;
import java.util.Map;
import net.minecraft.resources.RegistryOps;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import net.minecraft.tags.TagKey;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import java.util.stream.Stream;

public interface HolderLookup<T> extends HolderGetter<T>
{
    Stream<Holder.Reference<T>> listElements();
    
    default Stream<ResourceKey<T>> listElementIds() {
        return this.listElements().map((Function<? super Holder.Reference<T>, ? extends ResourceKey<T>>)Holder.Reference::key);
    }
    
    Stream<HolderSet.Named<T>> listTags();
    
    default Stream<TagKey<T>> listTagIds() {
        return this.listTags().map((Function<? super HolderSet.Named<T>, ? extends TagKey<T>>)HolderSet.Named::key);
    }
    
    public interface Provider extends HolderGetter.Provider
    {
        Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys();
        
        default Stream<RegistryLookup<?>> listRegistries() {
            return this.listRegistryKeys().map((Function<? super ResourceKey<? extends Registry<?>>, ? extends RegistryLookup<?>>)this::lookupOrThrow);
        }
        
         <T> Optional<? extends RegistryLookup<T>> lookup(final ResourceKey<? extends Registry<? extends T>> p0);
        
        default <T> RegistryLookup<T> lookupOrThrow(final ResourceKey<? extends Registry<? extends T>> registryKey) {
            return (RegistryLookup)this.lookup((ResourceKey<? extends Registry<?>>)registryKey).orElseThrow(() -> new IllegalStateException("Registry " + String.valueOf(registryKey.identifier()) + " not found"));
        }
        
        default <V> RegistryOps<V> createSerializationContext(final DynamicOps<V> ops) {
            return RegistryOps.create(ops, this);
        }
        
        default Provider create(final Stream<RegistryLookup<?>> lookupStream) {
            final Map<ResourceKey<? extends Registry<?>>, RegistryLookup<?>> map = lookupStream.collect(Collectors.toUnmodifiableMap((Function<? super RegistryLookup<?>, ? extends ResourceKey<? extends Registry<?>>>)RegistryLookup::key, registryLookup -> registryLookup));
            return new Provider() {
                @Override
                public Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys() {
                    return map.keySet().stream();
                }
                
                @Override
                public <T> Optional<RegistryLookup<T>> lookup(final ResourceKey<? extends Registry<? extends T>> registryKey) {
                    return Optional.ofNullable((RegistryLookup<T>)map.get(registryKey));
                }
            };
        }
        
        default Lifecycle allRegistriesLifecycle() {
            return this.listRegistries().map((Function<? super RegistryLookup<?>, ? extends Lifecycle>)RegistryLookup::registryLifecycle).reduce(Lifecycle.stable(), Lifecycle::add);
        }
    }
    
    public interface RegistryLookup<T> extends HolderLookup<T>, HolderOwner<T>
    {
        Optional<T> getValueForCopying(final ResourceKey<T> p0);
        
        ResourceKey<? extends Registry<? extends T>> key();
        
        Lifecycle registryLifecycle();
        
        default RegistryLookup<T> filterFeatures(final FeatureFlagSet enabledFeatures) {
            return FeatureElement.FILTERED_REGISTRIES.contains(this.key()) ? this.filterElements(featureElement -> ((FeatureElement)featureElement).isEnabled(enabledFeatures)) : this;
        }
        
        default RegistryLookup<T> filterElements(final Predicate<T> predicate) {
            return new Delegate<T>() {
                @Override
                public Optional<T> getValueForCopying(final ResourceKey<T> resourceKey) {
                    return this.parent().getValueForCopying(resourceKey).filter(predicate);
                }
                
                @Override
                public RegistryLookup<T> parent() {
                    return RegistryLookup.this;
                }
                
                @Override
                public Optional<Holder.Reference<T>> get(final ResourceKey<T> resourceKey) {
                    return this.parent().get(resourceKey).filter(reference -> {
                        final Object val$predicate = predicate;
                        return predicate.test(reference.value());
                    });
                }
                
                @Override
                public Stream<Holder.Reference<T>> listElements() {
                    return (Stream<Holder.Reference<T>>)this.parent().listElements().filter(reference -> {
                        final Object val$predicate = predicate;
                        return predicate.test(reference.value());
                    });
                }
            };
        }
        
        public interface Delegate<T> extends RegistryLookup<T>
        {
            RegistryLookup<T> parent();
            
            default Optional<T> getValueForCopying(final ResourceKey<T> resourceKey) {
                return this.parent().getValueForCopying(resourceKey);
            }
            
            default ResourceKey<? extends Registry<? extends T>> key() {
                return this.parent().key();
            }
            
            default Lifecycle registryLifecycle() {
                return this.parent().registryLifecycle();
            }
            
            default Optional<Holder.Reference<T>> get(final ResourceKey<T> resourceKey) {
                return this.parent().get(resourceKey);
            }
            
            default Stream<Holder.Reference<T>> listElements() {
                return this.parent().listElements();
            }
            
            default Optional<HolderSet.Named<T>> get(final TagKey<T> tagKey) {
                return this.parent().get(tagKey);
            }
            
            default Stream<HolderSet.Named<T>> listTags() {
                return this.parent().listTags();
            }
        }
    }
}
