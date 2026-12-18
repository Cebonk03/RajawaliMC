// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.serialization.MapCodec;

record KeyDispatchDataCodec<A>(MapCodec<A> codec) {
    public static <A> KeyDispatchDataCodec<A> of(final MapCodec<A> codec) {
        return new KeyDispatchDataCodec<A>(codec);
    }
}
