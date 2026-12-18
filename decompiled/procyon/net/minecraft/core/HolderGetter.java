// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.util.RandomSource;
import net.minecraft.tags.TagKey;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;

public interface HolderGetter<T>
{
    Optional<Holder.Reference<T>> get(final ResourceKey<T> p0);
    
    default Holder.Reference<T> getOrThrow(final ResourceKey<T> resourceKey) {
        return this.get(resourceKey).orElseThrow(() -> new IllegalStateException("Missing element " + String.valueOf(resourceKey)));
    }
    
    Optional<HolderSet.Named<T>> get(final TagKey<T> p0);
    
    default HolderSet.Named<T> getOrThrow(final TagKey<T> tagKey) {
        return this.get(tagKey).orElseThrow(() -> new IllegalStateException("Missing tag " + String.valueOf(tagKey)));
    }
    
    default Optional<Holder<T>> getRandomElementOf(final TagKey<T> tagKey, final RandomSource random) {
        return this.get(tagKey).flatMap(named -> named.getRandomElement(random));
    }
    
    public interface Provider
    {
         <T> Optional<? extends HolderGetter<T>> lookup(final ResourceKey<? extends Registry<? extends T>> p0);
        
        default <T> HolderGetter<T> lookupOrThrow(final ResourceKey<? extends Registry<? extends T>> registryKey) {
            return (HolderGetter)this.lookup((ResourceKey<? extends Registry<?>>)registryKey).orElseThrow(() -> new IllegalStateException("Registry " + String.valueOf(registryKey.identifier()) + " not found"));
        }
        
        default <T> Optional<Holder.Reference<T>> get(final ResourceKey<T> key) {
            return this.lookup((ResourceKey<? extends Registry<?>>)key.registryKey()).flatMap(holderGetter -> holderGetter.get(key));
        }
        
        default <T> Holder.Reference<T> getOrThrow(final ResourceKey<T> key) {
            return this.lookup((ResourceKey<? extends Registry<?>>)key.registryKey()).flatMap(holderGetter -> holderGetter.get(key)).orElseThrow(() -> new IllegalStateException("Missing element " + String.valueOf(key)));
        }
    }
}
