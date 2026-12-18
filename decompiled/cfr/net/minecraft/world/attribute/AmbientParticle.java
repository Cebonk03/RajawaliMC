/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.attribute;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

public record AmbientParticle(ParticleOptions particle, float probability) {
    public static final Codec<AmbientParticle> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)ParticleTypes.CODEC.fieldOf("particle")).forGetter(ambientParticle -> ambientParticle.particle), ((MapCodec)Codec.floatRange(0.0f, 1.0f).fieldOf("probability")).forGetter(ambientParticle -> Float.valueOf(ambientParticle.probability))).apply((Applicative<AmbientParticle, ?>)instance, AmbientParticle::new));
    private static transient /* synthetic */ String cnBLQjddJm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public boolean canSpawn(RandomSource random) {
        return random.nextFloat() <= this.probability;
    }

    public static List<AmbientParticle> of(ParticleOptions particle, float probability) {
        return List.of(new AmbientParticle(particle, probability));
    }
}

