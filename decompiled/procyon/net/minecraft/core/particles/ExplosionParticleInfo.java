// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

record ExplosionParticleInfo(ParticleOptions particle, float scaling, float speed) {
    public static final MapCodec<ExplosionParticleInfo> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ExplosionParticleInfo> STREAM_CODEC;
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ParticleTypes.CODEC.fieldOf("particle").forGetter(ExplosionParticleInfo::particle), Codec.FLOAT.optionalFieldOf("scaling", 1.0f).forGetter(ExplosionParticleInfo::scaling), Codec.FLOAT.optionalFieldOf("speed", 1.0f).forGetter(ExplosionParticleInfo::speed)).apply(instance, ExplosionParticleInfo::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, ParticleOptions>)ParticleTypes.STREAM_CODEC, ExplosionParticleInfo::particle, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ExplosionParticleInfo::scaling, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ExplosionParticleInfo::speed, ExplosionParticleInfo::new);
    }
}
