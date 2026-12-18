// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.wolf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;

record WolfSoundVariant(Holder<SoundEvent> ambientSound, Holder<SoundEvent> deathSound, Holder<SoundEvent> growlSound, Holder<SoundEvent> hurtSound, Holder<SoundEvent> pantSound, Holder<SoundEvent> whineSound) {
    public static final Codec<WolfSoundVariant> DIRECT_CODEC;
    public static final Codec<WolfSoundVariant> NETWORK_CODEC;
    public static final Codec<Holder<WolfSoundVariant>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<WolfSoundVariant>> STREAM_CODEC;
    
    private static Codec<WolfSoundVariant> getWolfSoundVariantCodec() {
        return RecordCodecBuilder.create(instance -> instance.group(SoundEvent.CODEC.fieldOf("ambient_sound").forGetter(WolfSoundVariant::ambientSound), SoundEvent.CODEC.fieldOf("death_sound").forGetter(WolfSoundVariant::deathSound), SoundEvent.CODEC.fieldOf("growl_sound").forGetter(WolfSoundVariant::growlSound), SoundEvent.CODEC.fieldOf("hurt_sound").forGetter(WolfSoundVariant::hurtSound), SoundEvent.CODEC.fieldOf("pant_sound").forGetter(WolfSoundVariant::pantSound), SoundEvent.CODEC.fieldOf("whine_sound").forGetter(WolfSoundVariant::whineSound)).apply(instance, WolfSoundVariant::new));
    }
    
    static {
        DIRECT_CODEC = getWolfSoundVariantCodec();
        NETWORK_CODEC = getWolfSoundVariantCodec();
        CODEC = RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)Registries.WOLF_SOUND_VARIANT);
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<WolfSoundVariant>>)Registries.WOLF_SOUND_VARIANT);
    }
}
