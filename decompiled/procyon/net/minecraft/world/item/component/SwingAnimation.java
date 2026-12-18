// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.SwingAnimationType;

record SwingAnimation(SwingAnimationType type, int duration) {
    public static final SwingAnimation DEFAULT;
    public static final Codec<SwingAnimation> CODEC;
    public static final StreamCodec<ByteBuf, SwingAnimation> STREAM_CODEC;
    
    static {
        DEFAULT = new SwingAnimation(SwingAnimationType.WHACK, 6);
        CODEC = RecordCodecBuilder.create(instance -> instance.group(SwingAnimationType.CODEC.optionalFieldOf("type", SwingAnimation.DEFAULT.type).forGetter(SwingAnimation::type), ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", SwingAnimation.DEFAULT.duration).forGetter(SwingAnimation::duration)).apply(instance, SwingAnimation::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, SwingAnimationType>)SwingAnimationType.STREAM_CODEC, SwingAnimation::type, (StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, SwingAnimation::duration, SwingAnimation::new);
    }
}
