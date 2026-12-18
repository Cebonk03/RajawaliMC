// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.codec;

@FunctionalInterface
public interface StreamMemberEncoder<O, T>
{
    void encode(final T p0, final O p1);
}
