// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;

record Keyframe<T>(int ticks, T value) {
    public static <T> Codec<Keyframe<T>> codec(final Codec<T> valueCodec) {
        return RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_INT.fieldOf("ticks").forGetter(Keyframe::ticks), valueCodec.fieldOf("value").forGetter(Keyframe::value)).apply(instance, Keyframe::new));
    }
}
