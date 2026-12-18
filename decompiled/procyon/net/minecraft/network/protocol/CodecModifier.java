// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol;

import net.minecraft.network.codec.StreamCodec;

@FunctionalInterface
public interface CodecModifier<B, V, C>
{
    StreamCodec<? super B, V> apply(final StreamCodec<? super B, V> p0, final C p1);
}
