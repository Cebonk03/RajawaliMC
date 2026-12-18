// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.serialization;

import java.util.stream.Stream;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;

public abstract class CompressorHolder implements Compressable
{
    private final Map<DynamicOps<?>, KeyCompressor<?>> compressors;
    
    public CompressorHolder() {
        this.compressors = new Object2ObjectArrayMap<DynamicOps<?>, KeyCompressor<?>>();
    }
    
    @Override
    public <T> KeyCompressor<T> compressor(final DynamicOps<T> ops) {
        return (KeyCompressor<T>)this.compressors.computeIfAbsent((DynamicOps<?>)ops, k -> new KeyCompressor(ops, (Stream)this.keys((DynamicOps<Object>)ops)));
    }
}
