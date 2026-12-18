// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.random;

import com.mojang.logging.LogUtils;
import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import net.minecraft.SharedConstants;
import net.minecraft.util.Util;
import org.slf4j.Logger;

record Weighted<T>(T value, int weight) {
    private static final Logger LOGGER;
    
    public Weighted {
        if (weight < 0) {
            throw Util.pauseInIde(new IllegalArgumentException("Weight should be >= 0"));
        }
        if (weight == 0 && SharedConstants.IS_RUNNING_IN_IDE) {
            Weighted.LOGGER.warn("Found 0 weight, make sure this is intentional!");
        }
    }
    
    public static <E> Codec<Weighted<E>> codec(final Codec<E> elementCodec) {
        return codec(elementCodec.fieldOf("data"));
    }
    
    public static <E> Codec<Weighted<E>> codec(final MapCodec<E> elementCodec) {
        return RecordCodecBuilder.create(instance -> instance.group(elementCodec.forGetter(Weighted::value), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("weight").forGetter(Weighted::weight)).apply(instance, Weighted::new));
    }
    
    public static <B extends ByteBuf, T> StreamCodec<B, Weighted<T>> streamCodec(final StreamCodec<B, T> elementCodec) {
        return (StreamCodec<B, Weighted<T>>)StreamCodec.composite((StreamCodec<? super B, T>)elementCodec, Weighted::value, (StreamCodec<? super B, Integer>)ByteBufCodecs.VAR_INT, Weighted::weight, Weighted::new);
    }
    
    public <U> Weighted<U> map(final Function<T, U> mapper) {
        return new Weighted<U>(mapper.apply(this.value()), this.weight);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
