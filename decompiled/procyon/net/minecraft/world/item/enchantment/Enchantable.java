// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

record Enchantable(int value) {
    public static final Codec<Enchantable> CODEC;
    public static final StreamCodec<ByteBuf, Enchantable> STREAM_CODEC;
    
    public Enchantable {
        if (value <= 0) {
            throw new IllegalArgumentException("Enchantment value must be positive, but was " + value);
        }
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.POSITIVE_INT.fieldOf("value").forGetter(Enchantable::value)).apply(instance, Enchantable::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, Enchantable::value, Enchantable::new);
    }
}
