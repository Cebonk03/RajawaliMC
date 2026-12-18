// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.HashMap;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.Codec;

public class Cloner<T>
{
    private final Codec<T> directCodec;
    
    Cloner(final Codec<T> directCodec) {
        this.directCodec = directCodec;
    }
    
    public T clone(final T object, final HolderLookup.Provider lookupProvider1, final HolderLookup.Provider lookupProvider2) {
        final DynamicOps<Object> dynamicOps = lookupProvider1.createSerializationContext((DynamicOps<Object>)JavaOps.INSTANCE);
        final DynamicOps<Object> dynamicOps2 = lookupProvider2.createSerializationContext((DynamicOps<Object>)JavaOps.INSTANCE);
        final Object orThrow = this.directCodec.encodeStart(dynamicOps, object).getOrThrow(exception -> new IllegalStateException("Failed to encode: " + exception));
        return this.directCodec.parse(dynamicOps2, orThrow).getOrThrow(exception -> new IllegalStateException("Failed to decode: " + exception));
    }
    
    public static class Factory
    {
        private final Map<ResourceKey<? extends Registry<?>>, Cloner<?>> codecs;
        
        public Factory() {
            this.codecs = new HashMap<ResourceKey<? extends Registry<?>>, Cloner<?>>();
        }
        
        public <T> Factory addCodec(final ResourceKey<? extends Registry<? extends T>> registryKey, final Codec<T> codec) {
            this.codecs.put(registryKey, new Cloner<Object>((Codec<Object>)codec));
            return this;
        }
        
        public <T> Cloner<T> cloner(final ResourceKey<? extends Registry<? extends T>> registryKey) {
            return (Cloner)this.codecs.get(registryKey);
        }
    }
}
