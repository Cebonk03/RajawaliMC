// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute.modifier;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;

record FloatWithAlpha(float value, float alpha) {
    private static final Codec<FloatWithAlpha> FULL_CODEC;
    public static final Codec<FloatWithAlpha> CODEC;
    
    public FloatWithAlpha(final float value) {
        this(value, 1.0f);
    }
    
    static {
        FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.FLOAT.fieldOf("value").forGetter(FloatWithAlpha::value), Codec.floatRange(0.0f, 1.0f).optionalFieldOf("alpha", 1.0f).forGetter(FloatWithAlpha::alpha)).apply(instance, FloatWithAlpha::new));
        CODEC = Codec.either(Codec.FLOAT, FloatWithAlpha.FULL_CODEC).xmap(either -> either.map(FloatWithAlpha::new, floatWithAlpha -> floatWithAlpha), floatWithAlpha -> (floatWithAlpha.alpha() == 1.0f) ? Either.left(floatWithAlpha.value()) : Either.right(floatWithAlpha));
    }
}
