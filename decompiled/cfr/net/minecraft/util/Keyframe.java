/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;

public record Keyframe<T>(int ticks, T value) {
    private static transient /* synthetic */ String SpkUAdoLoU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static <T> Codec<Keyframe<T>> codec(Codec<T> valueCodec) {
        return RecordCodecBuilder.create(instance -> instance.group(((MapCodec)ExtraCodecs.NON_NEGATIVE_INT.fieldOf("ticks")).forGetter(Keyframe::ticks), ((MapCodec)valueCodec.fieldOf("value")).forGetter(Keyframe::value)).apply((Applicative<Keyframe, ?>)instance, Keyframe::new));
    }
}

