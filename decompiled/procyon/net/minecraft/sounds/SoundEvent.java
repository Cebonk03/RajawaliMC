// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.sounds;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.resources.Identifier;

record SoundEvent(Identifier location, Optional<Float> fixedRange) {
    public static final Codec<SoundEvent> DIRECT_CODEC;
    public static final Codec<Holder<SoundEvent>> CODEC;
    public static final StreamCodec<ByteBuf, SoundEvent> DIRECT_STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<SoundEvent>> STREAM_CODEC;
    
    private static SoundEvent create(final Identifier location, final Optional<Float> range) {
        return range.map(r -> createFixedRangeEvent(location, r)).orElseGet(() -> createVariableRangeEvent(location));
    }
    
    public static SoundEvent createVariableRangeEvent(final Identifier location) {
        return new SoundEvent(location, Optional.empty());
    }
    
    public static SoundEvent createFixedRangeEvent(final Identifier location, final float range) {
        return new SoundEvent(location, Optional.of(range));
    }
    
    public float getRange(final float volume) {
        return this.fixedRange.orElse((volume > 1.0f) ? (16.0f * volume) : 16.0f);
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(Identifier.CODEC.fieldOf("sound_id").forGetter(SoundEvent::location), Codec.FLOAT.lenientOptionalFieldOf("range").forGetter(SoundEvent::fixedRange)).apply(instance, SoundEvent::create));
        CODEC = RegistryFileCodec.create(Registries.SOUND_EVENT, SoundEvent.DIRECT_CODEC);
        DIRECT_STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Identifier>)Identifier.STREAM_CODEC, SoundEvent::location, (StreamCodec<? super ByteBuf, Optional>)ByteBufCodecs.FLOAT.apply(ByteBufCodecs::optional), SoundEvent::fixedRange, SoundEvent::create);
        STREAM_CODEC = ByteBufCodecs.holder(Registries.SOUND_EVENT, SoundEvent.DIRECT_STREAM_CODEC);
    }
}
