// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.codec;

@FunctionalInterface
public interface StreamDecoder<I, T>
{
    T decode(final I p0);
}
