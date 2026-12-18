// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.codec;

@FunctionalInterface
public interface StreamEncoder<O, T>
{
    void encode(final O p0, final T p1);
}
