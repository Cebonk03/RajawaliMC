// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.phys.Vec3;

record TrailParticleOption(Vec3 target, int color, int duration) implements ParticleOptions {
    public static final MapCodec<TrailParticleOption> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, TrailParticleOption> STREAM_CODEC;
    
    @Override
    public ParticleType<TrailParticleOption> getType() {
        return ParticleTypes.TRAIL;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Vec3.CODEC.fieldOf("target").forGetter(TrailParticleOption::target), ExtraCodecs.RGB_COLOR_CODEC.fieldOf("color").forGetter(TrailParticleOption::color), ExtraCodecs.POSITIVE_INT.fieldOf("duration").forGetter(TrailParticleOption::duration)).apply(instance, TrailParticleOption::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Vec3>)Vec3.STREAM_CODEC, TrailParticleOption::target, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.INT, TrailParticleOption::color, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, TrailParticleOption::duration, TrailParticleOption::new);
    }
}
