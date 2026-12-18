// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.serialization.JavaOps;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;
import net.minecraft.core.HolderOwner;
import com.mojang.serialization.Lifecycle;
import java.util.function.Function;
import net.minecraft.resources.RegistryOps;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import net.minecraft.core.Registry;
import java.util.HashMap;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderGetter;

public class PlaceholderLookupProvider implements HolderGetter.Provider
{
    final HolderLookup.Provider context;
    final UniversalLookup lookup;
    final Map<ResourceKey<Object>, Holder.Reference<Object>> holders;
    final Map<TagKey<Object>, HolderSet.Named<Object>> holderSets;
    
    public PlaceholderLookupProvider(final HolderLookup.Provider context) {
        this.lookup = new UniversalLookup();
        this.holders = new HashMap<ResourceKey<Object>, Holder.Reference<Object>>();
        this.holderSets = new HashMap<TagKey<Object>, HolderSet.Named<Object>>();
        this.context = context;
    }
    
    @Override
    public <T> Optional<? extends HolderGetter<T>> lookup(final ResourceKey<? extends Registry<? extends T>> registryKey) {
        return Optional.of(this.lookup.castAsLookup());
    }
    
    public <V> RegistryOps<V> createSerializationContext(final DynamicOps<V> ops) {
        return RegistryOps.create(ops, new RegistryOps.RegistryInfoLookup() {
            @Override
            public <T> Optional<RegistryOps.RegistryInfo<T>> lookup(final ResourceKey<? extends Registry<? extends T>> registryKey) {
                return PlaceholderLookupProvider.this.context.lookup((ResourceKey<? extends Registry<?>>)registryKey).map((Function<? super HolderLookup.RegistryLookup<Object>, ? extends RegistryOps.RegistryInfo<T>>)RegistryOps.RegistryInfo::fromRegistryLookup).or(() -> Optional.of(new RegistryOps.RegistryInfo(PlaceholderLookupProvider.this.lookup.castAsOwner(), PlaceholderLookupProvider.this.lookup.castAsLookup(), Lifecycle.experimental())));
            }
            
            @Override
            public HolderLookup.Provider lookupForValueCopyViaBuilders() {
                return PlaceholderLookupProvider.this.context;
            }
        });
    }
    
    public RegistryContextSwapper createSwapper() {
        return new RegistryContextSwapper() {
            @Override
            public <T> DataResult<T> swapTo(final Codec<T> codec, final T value, final HolderLookup.Provider provider) {
                return codec.encodeStart(PlaceholderLookupProvider.this.createSerializationContext((DynamicOps<Object>)JavaOps.INSTANCE), value).flatMap(object -> codec.parse(provider.createSerializationContext((DynamicOps<Object>)JavaOps.INSTANCE), object));
            }
        };
    }
    
    public boolean hasRegisteredPlaceholders() {
        return !this.holders.isEmpty() || !this.holderSets.isEmpty();
    }
    
    class UniversalLookup implements HolderGetter<Object>, HolderOwner<Object>
    {
        @Override
        public Optional<Holder.Reference<Object>> get(final ResourceKey<Object> resourceKey) {
            return Optional.of(this.getOrCreate(resourceKey));
        }
        
        @Override
        public Holder.Reference<Object> getOrThrow(final ResourceKey<Object> resourceKey) {
            return this.getOrCreate(resourceKey);
        }
        
        private Holder.Reference<Object> getOrCreate(final ResourceKey<Object> key) {
            return PlaceholderLookupProvider.this.holders.computeIfAbsent(key, resourceKey -> Holder.Reference.createStandAlone(this, (ResourceKey<Object>)resourceKey));
        }
        
        @Override
        public Optional<HolderSet.Named<Object>> get(final TagKey<Object> tagKey) {
            return Optional.of(this.getOrCreate(tagKey));
        }
        
        @Override
        public HolderSet.Named<Object> getOrThrow(final TagKey<Object> tagKey) {
            return this.getOrCreate(tagKey);
        }
        
        private HolderSet.Named<Object> getOrCreate(final TagKey<Object> key) {
            return PlaceholderLookupProvider.this.holderSets.computeIfAbsent(key, tagKey -> HolderSet.emptyNamed(this, (TagKey<Object>)tagKey));
        }
        
        public <T> HolderGetter<T> castAsLookup() {
            return (HolderGetter<T>)this;
        }
        
        public <T> HolderOwner<T> castAsOwner() {
            return (HolderOwner<T>)this;
        }
    }
}
