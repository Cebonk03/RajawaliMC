// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

record SculkChargeParticleOptions(float roll) implements ParticleOptions {
    public static final MapCodec<SculkChargeParticleOptions> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, SculkChargeParticleOptions> STREAM_CODEC;
    
    @Override
    public ParticleType<SculkChargeParticleOptions> getType() {
        return ParticleTypes.SCULK_CHARGE;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("roll").forGetter(sculkOptions -> sculkOptions.roll)).apply(instance, SculkChargeParticleOptions::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, particleOptions -> particleOptions.roll, SculkChargeParticleOptions::new);
    }
}
