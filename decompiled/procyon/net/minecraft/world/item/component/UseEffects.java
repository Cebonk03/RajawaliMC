// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

record UseEffects(boolean canSprint, boolean interactVibrations, float speedMultiplier) {
    public static final UseEffects DEFAULT;
    public static final Codec<UseEffects> CODEC;
    public static final StreamCodec<ByteBuf, UseEffects> STREAM_CODEC;
    
    static {
        DEFAULT = new UseEffects(false, true, 0.2f);
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.optionalFieldOf("can_sprint", UseEffects.DEFAULT.canSprint).forGetter(UseEffects::canSprint), Codec.BOOL.optionalFieldOf("interact_vibrations", UseEffects.DEFAULT.interactVibrations).forGetter(UseEffects::interactVibrations), Codec.floatRange(0.0f, 1.0f).optionalFieldOf("speed_multiplier", UseEffects.DEFAULT.speedMultiplier).forGetter(UseEffects::speedMultiplier)).apply(instance, UseEffects::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Boolean>)ByteBufCodecs.BOOL, UseEffects::canSprint, (StreamCodec<? super ByteBuf, Boolean>)ByteBufCodecs.BOOL, UseEffects::interactVibrations, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, UseEffects::speedMultiplier, UseEffects::new);
    }
}
