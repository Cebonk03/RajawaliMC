/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import com.mojang.serialization.MapCodec;

public record KeyDispatchDataCodec<A>(MapCodec<A> codec) {
    private static transient /* synthetic */ String TeAXmcvFBb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static <A> KeyDispatchDataCodec<A> of(MapCodec<A> codec) {
        return new KeyDispatchDataCodec<A>(codec);
    }
}

